package com.expense.ExpenseIQ.Repository;

import com.expense.ExpenseIQ.Entity.UploadedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface UploadedTransactionRepository extends JpaRepository<UploadedTransaction, Long> {
    List<UploadedTransaction> findByDateBetweenOrderByDateAscTimeAsc(LocalDate startDate, LocalDate endDate);
    List<UploadedTransaction> findByTransactionIdIn(List<String> transactionIds);
}
