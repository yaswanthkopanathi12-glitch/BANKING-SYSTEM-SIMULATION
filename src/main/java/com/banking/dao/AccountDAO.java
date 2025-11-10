package com.banking.dao;

import com.banking.model.Account;
import com.banking.model.Transaction;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simplified Data Access Object for managing account persistence without external dependencies
 */
public class AccountDAO {
    private static final String ACCOUNTS_FILE = "data/accounts.txt";
    private static final String TRANSACTIONS_FILE = "data/transactions.txt";

    public AccountDAO() {
        createDataDirectory();
    }

    private void createDataDirectory() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    /**
     * Save account to file
     */
    public void saveAccount(Account account) {
        try {
            List<Account> accounts = getAllAccounts();
            
            // Update existing account or add new one
            Optional<Account> existingAccount = accounts.stream()
                    .filter(acc -> acc.getAccountNumber().equals(account.getAccountNumber()))
                    .findFirst();
            
            if (existingAccount.isPresent()) {
                // Update existing account
                int index = accounts.indexOf(existingAccount.get());
                accounts.set(index, account);
            } else {
                // Add new account
                accounts.add(account);
            }
            
            saveAccountsToFile(accounts);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save account: " + e.getMessage(), e);
        }
    }

    /**
     * Get all accounts
     */
    public List<Account> getAllAccounts() {
        try {
            File file = new File(ACCOUNTS_FILE);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            return loadAccountsFromFile();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load accounts: " + e.getMessage(), e);
        }
    }

    /**
     * Find account by account number
     */
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return getAllAccounts().stream()
                .filter(account -> account.getAccountNumber().equals(accountNumber))
                .findFirst();
    }

    /**
     * Find account by email
     */
    public Optional<Account> findByEmail(String email) {
        return getAllAccounts().stream()
                .filter(account -> account.getEmail().equals(email))
                .findFirst();
    }

    /**
     * Save transaction to file
     */
    public void saveTransaction(Transaction transaction) {
        try {
            List<Transaction> transactions = getAllTransactions();
            transactions.add(transaction);
            saveTransactionsToFile(transactions);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save transaction: " + e.getMessage(), e);
        }
    }

    /**
     * Get all transactions
     */
    public List<Transaction> getAllTransactions() {
        try {
            File file = new File(TRANSACTIONS_FILE);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            return loadTransactionsFromFile();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load transactions: " + e.getMessage(), e);
        }
    }

    /**
     * Get transactions for a specific account
     */
    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        return getAllTransactions().stream()
                .filter(transaction -> transaction.getAccountNumber().equals(accountNumber))
                .toList();
    }

    /**
     * Delete account
     */
    public void deleteAccount(String accountNumber) {
        try {
            List<Account> accounts = getAllAccounts();
            accounts.removeIf(account -> account.getAccountNumber().equals(accountNumber));
            saveAccountsToFile(accounts);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete account: " + e.getMessage(), e);
        }
    }

    private void saveAccountsToFile(List<Account> accounts) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ACCOUNTS_FILE))) {
            for (Account account : accounts) {
                writer.println(account.getAccountNumber() + "|" + 
                             account.getAccountHolderName() + "|" + 
                             account.getEmail() + "|" + 
                             account.getPassword() + "|" + 
                             account.getBalance() + "|" + 
                             account.getCreatedAt());
            }
        }
    }

    private List<Account> loadAccountsFromFile() throws IOException {
        List<Account> accounts = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    Account account = new Account();
                    account.setAccountNumber(parts[0]);
                    account.setAccountHolderName(parts[1]);
                    account.setEmail(parts[2]);
                    account.setPassword(parts[3]);
                    account.setBalance(Double.parseDouble(parts[4]));
                    account.setCreatedAt(java.time.LocalDateTime.parse(parts[5]));
                    accounts.add(account);
                }
            }
        }
        return accounts;
    }

    private void saveTransactionsToFile(List<Transaction> transactions) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction transaction : transactions) {
                writer.println(transaction.getTransactionId() + "|" + 
                             transaction.getAccountNumber() + "|" + 
                             transaction.getType().name() + "|" + 
                             transaction.getAmount() + "|" + 
                             transaction.getDescription() + "|" + 
                             transaction.getTimestamp() + "|" + 
                             transaction.getBalanceAfter());
            }
        }
    }

    private List<Transaction> loadTransactionsFromFile() throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(TRANSACTIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(parts[0]);
                    transaction.setAccountNumber(parts[1]);
                    transaction.setType(com.banking.model.TransactionType.valueOf(parts[2]));
                    transaction.setAmount(Double.parseDouble(parts[3]));
                    transaction.setDescription(parts[4]);
                    transaction.setTimestamp(java.time.LocalDateTime.parse(parts[5]));
                    transaction.setBalanceAfter(Double.parseDouble(parts[6]));
                    transactions.add(transaction);
                }
            }
        }
        return transactions;
    }
}