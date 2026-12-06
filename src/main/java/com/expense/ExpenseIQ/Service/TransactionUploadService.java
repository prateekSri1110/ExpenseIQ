package com.expense.ExpenseIQ.Service;

import com.expense.ExpenseIQ.Dtos.TransactionDTO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface TransactionUploadService {
    int uploadCsv(MultipartFile file) throws Exception;

    List<TransactionDTO> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate);
}
