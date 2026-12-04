package com.expense.ExpenseIQ.Service.Impl;

import com.expense.ExpenseIQ.Entity.UploadedTransaction;
import com.expense.ExpenseIQ.Repository.UploadedTransactionRepository;
import com.expense.ExpenseIQ.Service.InvalidTransactionCsvException;
import com.expense.ExpenseIQ.Service.TransactionUploadService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class TransactionUploadServiceImpl implements TransactionUploadService {
    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setTrim(true)
            .get();

    private static final List<DateTimeFormatter> DATE_TIME_FORMATS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu H:mm:ss", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu H:mm", Locale.ROOT),
            DateTimeFormatter.ofPattern("M/d/uuuu h:mm:ss a", Locale.US)
    );

    private final UploadedTransactionRepository repository;

    public TransactionUploadServiceImpl(UploadedTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public int uploadCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidTransactionCsvException("Upload a non-empty CSV file.");
        }

        try (CSVParser parser = CSVParser.parse(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8), CSV_FORMAT)) {
            Map<String, Integer> columns = getColumns(parser.getHeaderMap());
            List<UploadedTransaction> transactions = new ArrayList<>();

            for (CSVRecord record : parser) {
                if (record.size() != columns.size()) {
                    throw new InvalidTransactionCsvException("CSV row " + record.getRecordNumber() + " has an unexpected number of columns.");
                }
                try {
                    transactions.add(new UploadedTransaction(
                            parseDateTime(value(record, columns, "datetime")),
                            value(record, columns, "to"),
                            value(record, columns, "from"),
                            parseAmount(value(record, columns, "creditamt")),
                            parseAmount(value(record, columns, "debitamt"))
                    ));
                } catch (DateTimeParseException | NumberFormatException exception) {
                    throw new InvalidTransactionCsvException(
                            "CSV row " + record.getRecordNumber() + " contains an invalid date/time or amount.", exception);
                }
            }
            if (transactions.isEmpty()) {
                throw new InvalidTransactionCsvException("The CSV file contains no transaction rows.");
            }
            repository.saveAll(transactions);
            return transactions.size();
        } catch (IOException exception) {
            throw new InvalidTransactionCsvException("Unable to read the uploaded CSV file.", exception);
        }
    }

    private Map<String, Integer> getColumns(Map<String, Integer> headers) {
        if (headers == null || headers.isEmpty()) {
            throw new InvalidTransactionCsvException("The CSV file must include a header row.");
        }
        Map<String, Integer> columns = new HashMap<>();
        headers.forEach((header, index) -> {
            String normalized = normalizeHeader(header);
            if (columns.put(normalized, index) != null) {
                throw new InvalidTransactionCsvException("The CSV contains duplicate column headers.");
            }
        });
        for (String required : List.of("datetime", "to", "from", "creditamt", "debitamt")) {
            if (!columns.containsKey(required)) {
                throw new InvalidTransactionCsvException(
                        "Missing required CSV column: " + required);
            }
        }
        return columns;
    }

    private String normalizeHeader(String header) {
        String withoutBom = header.replace("\uFEFF", "");
        return withoutBom.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private String value(CSVRecord record, Map<String, Integer> columns, String column) {
        return record.get(columns.get(column)).trim();
    }

    private LocalDateTime parseDateTime(String value) {
        for (DateTimeFormatter formatter : DATE_TIME_FORMATS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // Try the next supported timestamp format.
            }
        }
        throw new DateTimeParseException("Unsupported date/time format", value, 0);
    }

    private BigDecimal parseAmount(String value) {
        if (value.isBlank()) {
            return null;
        }
        return new BigDecimal(value.replace(",", ""));
    }
}
