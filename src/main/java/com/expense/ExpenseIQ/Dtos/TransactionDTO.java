package com.expense.ExpenseIQ.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {
    private String date;

    private String time;

    private String received;

    private String paid;

    private String to;

    private String from;

    private String transactionId;

    private String amount;
}
