package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Service.TransactionUploadService;
import com.expense.ExpenseIQ.Dtos.TransactionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
public class TransactionUploadController {

    private final TransactionUploadService transactionUploadService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadCsv(@RequestParam("file") MultipartFile file) throws Exception {
        int count = transactionUploadService.uploadCsv(file);
        return ResponseEntity.ok(Map.of(
                "message", "CSV transactions uploaded successfully.",
                "count", count
        ));
    }

    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(transactionUploadService.getTransactionsByDateRange(startDate, endDate));
    }
}
