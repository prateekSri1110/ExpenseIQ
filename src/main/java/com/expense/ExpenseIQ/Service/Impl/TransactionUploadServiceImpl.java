package com.expense.ExpenseIQ.Service.Impl;

import com.expense.ExpenseIQ.Config.ExcelConverter;
import com.expense.ExpenseIQ.Dtos.TransactionDTO;
import com.expense.ExpenseIQ.Entity.AppUser;
import com.expense.ExpenseIQ.Entity.UploadedTransaction;
import com.expense.ExpenseIQ.Repository.AppUserRepository;
import com.expense.ExpenseIQ.Repository.UploadedTransactionRepository;
import com.expense.ExpenseIQ.Service.DuplicateTransactionIdException;
import com.expense.ExpenseIQ.Service.InvalidTransactionCsvException;
import com.expense.ExpenseIQ.Service.TransactionUploadService;
import org.springframework.dao.DataIntegrityViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TransactionUploadServiceImpl implements TransactionUploadService {

    private final UploadedTransactionRepository repository;
    private final AppUserRepository appUserRepository;
    private final ExcelConverter excelConverter;

    private static final List<DateTimeFormatter> DATE_TIME_FORMATS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu H:mm:ss", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu H:mm", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu h:mm:ss a", Locale.US),
            DateTimeFormatter.ofPattern("M/d/uuuu h:mm a", Locale.US)
    );

    @Override
    @Transactional
    public int uploadCsv(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new InvalidTransactionCsvException("Upload a non-empty CSV file.");
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        List<TransactionDTO> transactionDtos = excelConverter.convert(file, TransactionDTO.class);
        if (transactionDtos.isEmpty()) {
            throw new InvalidTransactionCsvException("The CSV file contains no transaction rows.");
        }

        List<UploadedTransaction> transactions = new ArrayList<>(transactionDtos.size());
        Set<String> transactionIds = new HashSet<>();
        for (int index = 0; index < transactionDtos.size(); index++) {
            TransactionDTO dto = transactionDtos.get(index);
            long rowNumber = index + 2;
            String transactionId = dto.getTransactionId() == null ? null : dto.getTransactionId().trim();
            if (transactionId == null || transactionId.isEmpty()) {
                throw new InvalidTransactionCsvException(
                        "CSV row " + rowNumber + " is missing a transaction ID.");
            }
            if (transactionId.length() > 255) {
                throw new InvalidTransactionCsvException(
                        "CSV row " + rowNumber + " has a transaction ID longer than 255 characters.");
            }
            if (!transactionIds.add(transactionId)) {
                throw new DuplicateTransactionIdException(transactionId);
            }
            LocalDateTime dateTime = parseDateTime(dto.getDate(), dto.getTime(), rowNumber);
            BigDecimal amount = parseAmount(dto.getAmount(), rowNumber);
            transactions.add(new UploadedTransaction(
                    dateTime.toLocalDate(),
                    dateTime.toLocalTime(),
                    dto.getReceived(),
                    dto.getPaid(),
                    dto.getTo(),
                    dto.getFrom(),
                    transactionId,
                    amount,
                    user.getId(),
                    user.getName()
            ));
        }

        repository.findByTransactionIdIn(new ArrayList<>(transactionIds)).stream()
                .findFirst()
                .ifPresent(existing -> {
                    throw new DuplicateTransactionIdException(existing.getTransactionId());
                });
        try {
            repository.saveAllAndFlush(transactions);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTransactionIdException();
        }
        return transactions.size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be on or before end date.");
        }

        return repository.findByDateBetweenOrderByDateAscTimeAsc(startDate, endDate).stream()
                .map(transaction -> new TransactionDTO(
                        transaction.getDate() == null ? null : transaction.getDate().toString(),
                        transaction.getTime() == null ? null : transaction.getTime().toString(),
                        transaction.getReceived(),
                        transaction.getPaid(),
                        transaction.getTo(),
                        transaction.getFrom(),
                        transaction.getTransactionId(),
                        transaction.getAmount() == null ? null : transaction.getAmount().toPlainString()
                ))
                .toList();
    }

    private LocalDateTime parseDateTime(String date, String time, long rowNumber) {
        if (date == null || date.isBlank()) {
            throw new InvalidTransactionCsvException("CSV row " + rowNumber + " is missing a date.");
        }
        String value = time == null || time.isBlank()
                ? date.trim()
                : date.trim() + " " + time.trim();

        for (DateTimeFormatter formatter : DATE_TIME_FORMATS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // Try the next supported date/time format.
            }
        }
        throw new InvalidTransactionCsvException(
                "CSV row " + rowNumber + " contains an unsupported date/time format: " + value + ".");
    }

    private BigDecimal parseAmount(String amount, long rowNumber) {
        if (amount == null || amount.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(amount.trim().replace(",", ""));
        } catch (NumberFormatException exception) {
            throw new InvalidTransactionCsvException(
                    "CSV row " + rowNumber + " contains an invalid amount.", exception);
        }
    }
}
