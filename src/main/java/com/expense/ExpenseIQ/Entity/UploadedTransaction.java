package com.expense.ExpenseIQ.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "uploaded_transactions")
public class UploadedTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "to_party", length = 255)
    private String to;

    @Column(name = "from_party", length = 255)
    private String from;

    @Column(name = "credit_amount", precision = 19, scale = 4)
    private BigDecimal creditAmount;

    @Column(name = "debit_amount", precision = 19, scale = 4)
    private BigDecimal debitAmount;

    protected UploadedTransaction() {
    }

    public UploadedTransaction(LocalDateTime dateTime, String to, String from,
                               BigDecimal creditAmount, BigDecimal debitAmount) {
        this.dateTime = dateTime;
        this.to = to;
        this.from = from;
        this.creditAmount = creditAmount;
        this.debitAmount = debitAmount;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getTo() {
        return to;
    }

    public String getFrom() {
        return from;
    }

    public BigDecimal getCreditAmount() {
        return creditAmount;
    }

    public BigDecimal getDebitAmount() {
        return debitAmount;
    }
}
