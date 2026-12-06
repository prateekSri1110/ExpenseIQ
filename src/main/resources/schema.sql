CREATE TABLE IF NOT EXISTS uploaded_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date DATE,
    time TIME,
    received VARCHAR(255),
    paid VARCHAR(255),
    to_party VARCHAR(255),
    from_party VARCHAR(255),
    transaction_id VARCHAR(255) UNIQUE,
    amount DECIMAL(19, 4)
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    password_hash VARCHAR(60) NOT NULL
);

CREATE TABLE IF NOT EXISTS revoked_jwt_tokens (
    token_id VARCHAR(36) NOT NULL PRIMARY KEY,
    expires_at TIMESTAMP NOT NULL
);
