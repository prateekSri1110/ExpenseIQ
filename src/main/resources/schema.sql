CREATE TABLE IF NOT EXISTS uploaded_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date_time TIMESTAMP(6) NOT NULL,
    to_party VARCHAR(255),
    from_party VARCHAR(255),
    credit_amount DECIMAL(19, 4),
    debit_amount DECIMAL(19, 4)
);
