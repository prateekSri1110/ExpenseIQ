package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Service.TransactionUploadService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;


@RestController
@AllArgsConstructor
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
public class TransactionUploadController {
    private final TransactionUploadService transactionUploadService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadCsv(@RequestParam("file") MultipartFile file) {
        int count = transactionUploadService.uploadCsv(file);
        return ResponseEntity.ok(Map.of(
                "message", "CSV transactions uploaded successfully.",
                "count", count
        ));
    }
}
