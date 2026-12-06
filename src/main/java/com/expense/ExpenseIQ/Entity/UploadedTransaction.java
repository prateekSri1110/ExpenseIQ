package com.expense.ExpenseIQ.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "uploaded_transactions")
@Getter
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

    protected UploadedTransaction() {
    }

    public UploadedTransaction(LocalDate date, LocalTime time, String received, String paid,
                               String to, String from, String transactionId, BigDecimal amount) {
        this.date = date;
        this.time = time;
        this.received = received;
        this.paid = paid;
        this.to = to;
        this.from = from;
        this.transactionId = transactionId;
        this.amount = amount;
    }
}
