package com.expense.ExpenseIQ.Service;

import org.springframework.web.multipart.MultipartFile;

public interface TransactionUploadService {
    int uploadCsv(MultipartFile file);
}
