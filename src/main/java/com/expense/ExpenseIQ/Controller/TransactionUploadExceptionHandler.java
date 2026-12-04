package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Service.InvalidTransactionCsvException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TransactionUploadExceptionHandler {
    @ExceptionHandler(InvalidTransactionCsvException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCsv(InvalidTransactionCsvException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }
}
