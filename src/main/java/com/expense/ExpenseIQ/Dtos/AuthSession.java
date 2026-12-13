package com.expense.ExpenseIQ.Dtos;

public record AuthSession(String accessToken, String csrfToken, long expiresIn) {
}
