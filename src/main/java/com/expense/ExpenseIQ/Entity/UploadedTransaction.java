package com.expense.ExpenseIQ.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Table(name = "uploaded_transactions")
public class UploadedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "time")
    private LocalTime time;

    @Column(name = "received")
    private String received;

    @Column(name = "paid")
    private String paid;

    @Column(name = "to_party")
    private String to;

    @Column(name = "from_party")
    private String from;

    @Column(name = "transaction_id", unique = true, length = 255)
    private String transactionId;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name", length = 100)
    private String userName;

    public UploadedTransaction(LocalDate date, LocalTime time, String received, String paid,
                               String to, String from, String transactionId, BigDecimal amount,
                               Long userId, String userName) {
        this.date = date;
        this.time = time;
        this.received = received;
        this.paid = paid;
        this.to = to;
        this.from = from;
        this.transactionId = transactionId;
        this.amount = amount;
        this.userId = userId;
        this.userName = userName;
    }
}
