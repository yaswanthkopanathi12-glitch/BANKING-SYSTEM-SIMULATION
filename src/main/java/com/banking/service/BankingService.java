package com.banking.service;

import com.banking.dao.MySQLAccountDAO;
import com.banking.dao.AccountDAO;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for banking operations with fallback to file-based storage
 */
public class BankingService {
    private final MySQLAccountDAO mysqlDAO;
    private final AccountDAO fileDAO;
    private final boolean useMySQL;

    public BankingService() {
        this.mysqlDAO = new MySQLAccountDAO();
        this.fileDAO = new AccountDAO();
        
        // Test database connection
        this.useMySQL = mysqlDAO.testConnection();
        
        if (!useMySQL) {
            System.err.println("⚠️  WARNING: MySQL database connection failed.");
            System.err.println("⚠️  Falling back to file-based storage.");
            System.err.println("⚠️  To use MySQL database, please ensure:");
            System.err.println("   1. MySQL server is running on localhost:3306");
            System.err.println("   2. Database 'banking_system' exists");
            System.err.println("   3. User 'root' has access with password 'password'");
        } else {
            System.out.println("✅ Using MySQL database for data storage");
        }
    }


    /**
     * Create a new account
     */
    public Account createAccount(String accountHolderName, String email, String password) {
        // Check if email already exists
        if (useMySQL) {
            if (mysqlDAO.findByEmail(email).isPresent()) {
                throw new IllegalArgumentException("Account with this email already exists");
            }
        } else {
            if (fileDAO.findByEmail(email).isPresent()) {
                throw new IllegalArgumentException("Account with this email already exists");
            }
        }

        // Generate unique account number
        String accountNumber = generateAccountNumber();
        
        Account account = new Account(accountNumber, accountHolderName, email, password);
        
        if (useMySQL) {
            mysqlDAO.saveAccount(account);
        } else {
            fileDAO.saveAccount(account);
        }
        
        return account;
    }

    /**
     * Authenticate user login
     */
    public Optional<Account> authenticate(String email, String password) {
        Optional<Account> account = useMySQL ? 
            mysqlDAO.findByEmail(email) : 
            fileDAO.findByEmail(email);
        
        if (account.isPresent() && account.get().getPassword().equals(password)) {
            return account;
        }
        return Optional.empty();
    }

    /**
     * Deposit money to account
     */
    public Transaction deposit(String accountNumber, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Optional<Account> accountOpt = useMySQL ? 
            mysqlDAO.findByAccountNumber(accountNumber) : 
            fileDAO.findByAccountNumber(accountNumber);
            
        if (accountOpt.isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }

        Account account = accountOpt.get();
        double newBalance = account.getBalance() + amount;
        account.setBalance(newBalance);

        // Create transaction record
        Transaction transaction = new Transaction(
                generateTransactionId(),
                accountNumber,
                TransactionType.DEPOSIT,
                amount,
                description != null ? description : "Deposit",
                newBalance
        );

        account.addTransaction(transaction);
        
        if (useMySQL) {
            mysqlDAO.saveAccount(account);
            mysqlDAO.saveTransaction(transaction);
        } else {
            fileDAO.saveAccount(account);
            fileDAO.saveTransaction(transaction);
        }

        return transaction;
    }

    /**
     * Withdraw money from account
     */
    public Transaction withdraw(String accountNumber, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        Optional<Account> accountOpt = useMySQL ? 
            mysqlDAO.findByAccountNumber(accountNumber) : 
            fileDAO.findByAccountNumber(accountNumber);
            
        if (accountOpt.isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }

        Account account = accountOpt.get();
        if (account.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        double newBalance = account.getBalance() - amount;
        account.setBalance(newBalance);

        // Create transaction record
        Transaction transaction = new Transaction(
                generateTransactionId(),
                accountNumber,
                TransactionType.WITHDRAWAL,
                amount,
                description != null ? description : "Withdrawal",
                newBalance
        );

        account.addTransaction(transaction);
        
        if (useMySQL) {
            mysqlDAO.saveAccount(account);
            mysqlDAO.saveTransaction(transaction);
        } else {
            fileDAO.saveAccount(account);
            fileDAO.saveTransaction(transaction);
        }

        return transaction;
    }

    /**
     * Get account balance
     */
    public double getBalance(String accountNumber) {
        Optional<Account> account = useMySQL ? 
            mysqlDAO.findByAccountNumber(accountNumber) : 
            fileDAO.findByAccountNumber(accountNumber);
            
        if (account.isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }
        return account.get().getBalance();
    }

    /**
     * Get transaction history for account
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        Optional<Account> account = useMySQL ? 
            mysqlDAO.findByAccountNumber(accountNumber) : 
            fileDAO.findByAccountNumber(accountNumber);
            
        if (account.isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }
        
        return useMySQL ? 
            mysqlDAO.getTransactionsByAccountNumber(accountNumber) : 
            fileDAO.getTransactionsByAccountNumber(accountNumber);
    }

    /**
     * Get account details
     */
    public Optional<Account> getAccount(String accountNumber) {
        return useMySQL ? 
            mysqlDAO.findByAccountNumber(accountNumber) : 
            fileDAO.findByAccountNumber(accountNumber);
    }

    /**
     * Update account information
     */
    public void updateAccount(Account account) {
        if (useMySQL) {
            mysqlDAO.saveAccount(account);
        } else {
            fileDAO.saveAccount(account);
        }
    }

    /**
     * Generate unique account number
     */
    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }

    /**
     * Generate unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}
