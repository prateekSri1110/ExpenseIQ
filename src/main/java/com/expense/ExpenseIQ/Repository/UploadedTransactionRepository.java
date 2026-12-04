package com.expense.ExpenseIQ.Repository;

import com.expense.ExpenseIQ.Entity.UploadedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedTransactionRepository extends JpaRepository<UploadedTransaction, Long> {
}
