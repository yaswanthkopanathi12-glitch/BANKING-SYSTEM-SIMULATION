package com.banking.dao;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * MySQL-based Data Access Object for managing account persistence
 */
public class MySQLAccountDAO {
    private static final Logger LOGGER = Logger.getLogger(MySQLAccountDAO.class.getName());

    public MySQLAccountDAO() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            Conn.createDatabaseIfNotExists();
            Conn.initializeDatabase();
            LOGGER.info("Database initialized successfully");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    /**
     * Save account to MySQL database
     */
    public void saveAccount(Account account) {
        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot save account: " + account.getAccountNumber());
        }

        String sql = """
            INSERT INTO accounts (account_number, account_holder_name, email, password, balance, created_at)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
            account_holder_name = VALUES(account_holder_name),
            email = VALUES(email),
            password = VALUES(password),
            balance = VALUES(balance)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, account.getAccountHolderName());
            stmt.setString(3, account.getEmail());
            stmt.setString(4, account.getPassword());
            stmt.setDouble(5, account.getBalance());
            stmt.setTimestamp(6, Timestamp.valueOf(account.getCreatedAt()));

            stmt.executeUpdate();
            System.out.println("✅ Account saved: " + account.getAccountNumber());

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to save account: " + e.getMessage(), e);
        }
    }

    /**
     * Get all accounts from MySQL database
     */
    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY created_at DESC";

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot retrieve accounts.");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Account account = new Account();
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountHolderName(rs.getString("account_holder_name"));
                account.setEmail(rs.getString("email"));
                account.setPassword(rs.getString("password"));
                account.setBalance(rs.getDouble("balance"));
                account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                accounts.add(account);
            }

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to load accounts: " + e.getMessage(), e);
        }

        return accounts;
    }

    /**
     * Find account by account number
     */
    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot find account: " + accountNumber);
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account();
                    account.setAccountNumber(rs.getString("account_number"));
                    account.setAccountHolderName(rs.getString("account_holder_name"));
                    account.setEmail(rs.getString("email"));
                    account.setPassword(rs.getString("password"));
                    account.setBalance(rs.getDouble("balance"));
                    account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return Optional.of(account);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to find account: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    /**
     * Find account by email
     */
    public Optional<Account> findByEmail(String email) {
        String sql = "SELECT * FROM accounts WHERE email = ?";

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot find account by email: " + email);
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account();
                    account.setAccountNumber(rs.getString("account_number"));
                    account.setAccountHolderName(rs.getString("account_holder_name"));
                    account.setEmail(rs.getString("email"));
                    account.setPassword(rs.getString("password"));
                    account.setBalance(rs.getDouble("balance"));
                    account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return Optional.of(account);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to find account by email: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    /**
     * Save transaction to MySQL database
     */
    public void saveTransaction(Transaction transaction) {
        String sql = """
            INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, description, timestamp, balance_after)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot save transaction: " + transaction.getTransactionId());
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, transaction.getAccountNumber());
            stmt.setString(3, transaction.getType().name());
            stmt.setDouble(4, transaction.getAmount());
            stmt.setString(5, transaction.getDescription());
            stmt.setTimestamp(6, Timestamp.valueOf(transaction.getTimestamp()));
            stmt.setDouble(7, transaction.getBalanceAfter());

            stmt.executeUpdate();
            System.out.println("✅ Transaction saved: " + transaction.getTransactionId());

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to save transaction: " + e.getMessage(), e);
        }
    }

    /**
     * Get all transactions
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY timestamp DESC";

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot retrieve transactions.");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Transaction transaction = new Transaction();
                transaction.setTransactionId(rs.getString("transaction_id"));
                transaction.setAccountNumber(rs.getString("account_number"));
                transaction.setType(TransactionType.valueOf(rs.getString("transaction_type").toUpperCase()));
                transaction.setAmount(rs.getDouble("amount"));
                transaction.setDescription(rs.getString("description"));
                transaction.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                transaction.setBalanceAfter(rs.getDouble("balance_after"));
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to load transactions: " + e.getMessage(), e);
        }

        return transactions;
    }

    /**
     * Get transactions for a specific account
     */
    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY timestamp DESC";

        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("❌ Database connection failed. Cannot retrieve transactions for account: " + accountNumber);
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getString("transaction_id"));
                    transaction.setAccountNumber(rs.getString("account_number"));
                    transaction.setType(TransactionType.valueOf(rs.getString("transaction_type").toUpperCase()));
                    transaction.setAmount(rs.getDouble("amount"));
                    transaction.setDescription(rs.getString("description"));
                    transaction.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    transaction.setBalanceAfter(rs.getDouble("balance_after"));
                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("❌ Failed to load account transactions: " + e.getMessage(), e);
        }

        return transactions;
    }

    /**
     * Delete account
     */
    public void deleteAccount(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?";
        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("Database connection failed");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Account deleted from MySQL database: " + accountNumber);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete account from database: " + e.getMessage(), e);
        } finally {
            Conn.closeConnection();
        }
    }

    /**
     * Update account balance
     */
    public void updateAccountBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        Connection conn = Conn.getConnection();
        if (conn == null) {
            throw new RuntimeException("Database connection failed");
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newBalance);
            stmt.setString(2, accountNumber);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Account not found: " + accountNumber);
            }

            System.out.println("Account balance updated in MySQL database: " + accountNumber);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update account balance: " + e.getMessage(), e);
        } finally {
            Conn.closeConnection();
        }
    }

    /**
     * Test connection
     */
    public boolean testConnection() {
        return Conn.testConnection();
    }
}
