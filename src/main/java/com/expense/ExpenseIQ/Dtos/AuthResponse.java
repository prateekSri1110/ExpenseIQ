package com.expense.ExpenseIQ.Dtos;

public record AuthResponse(String accessToken, String tokenType, long expiresIn) {
}
