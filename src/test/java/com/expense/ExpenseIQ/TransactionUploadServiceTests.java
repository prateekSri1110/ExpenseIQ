package com.expense.ExpenseIQ;

import com.expense.ExpenseIQ.Entity.UploadedTransaction;
import com.expense.ExpenseIQ.Repository.UploadedTransactionRepository;
import com.expense.ExpenseIQ.Service.TransactionUploadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:transaction-upload-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=none"
})
@Transactional
class TransactionUploadServiceTests {
    @Autowired
    private TransactionUploadService transactionUploadService;

    @Autowired
    private UploadedTransactionRepository repository;

    @Test
    void convertsCsvRowsAndPersistsTransactions() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "transactions.csv",
                "text/csv",
                ("date time,to,from,credit amt,debit amt\n"
                        + "2025-01-02 14:30:00,Shop,Me,\"1,250.50\",\n")
                        .getBytes()
        );

        int uploadedCount = transactionUploadService.uploadCsv(file);
        List<UploadedTransaction> saved = repository.findAll();

        assertEquals(1, uploadedCount);
        assertEquals(1, saved.size());
        assertEquals(LocalDateTime.of(2025, 1, 2, 14, 30), saved.get(0).getDateTime());
        assertEquals("Shop", saved.get(0).getTo());
        assertEquals("Me", saved.get(0).getFrom());
        assertEquals(new BigDecimal("1250.50"), saved.get(0).getCreditAmount());
        assertNull(saved.get(0).getDebitAmount());
    }
}
