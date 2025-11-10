-- Initialize banking system database
CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

-- Drop existing tables if they exist
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

-- Create accounts table
CREATE TABLE accounts (
    account_number VARCHAR(50) PRIMARY KEY,
    account_holder_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create transactions table
CREATE TABLE transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    balance_after DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

-- Create indexes
CREATE INDEX idx_account_email ON accounts(email);
CREATE INDEX idx_transaction_account ON transactions(account_number);
CREATE INDEX idx_transaction_timestamp ON transactions(timestamp);