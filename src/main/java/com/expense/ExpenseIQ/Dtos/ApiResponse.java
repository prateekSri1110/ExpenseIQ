package com.expense.ExpenseIQ.Dtos;

import org.springframework.http.HttpStatus;

public record ApiResponse<T>(int status, String message, T body) {

    public static <T> ApiResponse<T> of(HttpStatus status, String message, T body) {
        return new ApiResponse<>(status.value(), message, body);
    }
}
