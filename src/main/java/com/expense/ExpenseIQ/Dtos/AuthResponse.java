package com.expense.ExpenseIQ.Dtos;

public record AuthResponse(String tokenType, long expiresIn, String csrfToken) {
}
