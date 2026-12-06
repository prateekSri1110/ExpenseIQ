CREATE TABLE IF NOT EXISTS uploaded_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date DATE,
    time TIME,
    received VARCHAR(255),
    paid VARCHAR(255),
    to_party VARCHAR(255),
    from_party VARCHAR(255),
    transaction_id VARCHAR(255),
    amount DECIMAL(19, 4)
);
