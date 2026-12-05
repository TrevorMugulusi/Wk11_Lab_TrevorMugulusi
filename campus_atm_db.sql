
CREATE DATABASE IF NOT EXISTS campus_atm_db;

USE campus_atm_db;

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);



INSERT IGNORE INTO accounts
(account_number, customer_name, pin_hash, balance)
VALUES
('100001', 'John Smith', SHA2('1234', 256), 1000.00),
('100002', 'Mary Johnson', SHA2('5678', 256), 500.00);

SELECT account_id, account_number, customer_name, balance
FROM campus_atm_db.accounts;

SHOW TABLES FROM campus_atm_db;

SELECT account_number, balance
FROM campus_atm_db.accounts
WHERE account_number = '100001';

SELECT *
FROM campus_atm_db.transactions
ORDER BY transaction_time DESC, transaction_id DESC;

SELECT account_number, balance
FROM campus_atm_db.accounts
WHERE account_number = '100001';


SELECT account_number, balance
FROM campus_atm_db.accounts
WHERE account_number = '100001';

SELECT transaction_id, transaction_type, amount, balance_after
FROM campus_atm_db.transactions
WHERE account_id = 1
ORDER BY transaction_id DESC;