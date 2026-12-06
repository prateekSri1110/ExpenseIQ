package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Dtos.ApiResponse;
import com.expense.ExpenseIQ.Dtos.TransactionDTO;
import com.expense.ExpenseIQ.Service.TransactionUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadCsv(
            @RequestParam("file") MultipartFile file) throws Exception {
        int count = transactionUploadService.uploadCsv(file);
        return ResponseEntity.ok(ApiResponse.of(
                HttpStatus.OK,
                "CSV transactions uploaded successfully.",
                Map.of("count", count)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.of(
                HttpStatus.OK,
                "Transactions retrieved successfully.",
                transactionUploadService.getTransactionsByDateRange(startDate, endDate)));
    }
}
