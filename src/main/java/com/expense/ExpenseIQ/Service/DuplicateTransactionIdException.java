package com.expense.ExpenseIQ.Service;

public class DuplicateTransactionIdException extends RuntimeException {
    public DuplicateTransactionIdException(String transactionId) {
        super("Transaction ID already exists: " + transactionId);
    }

    public DuplicateTransactionIdException() {
        super("One or more transaction IDs already exist.");
    }
}
