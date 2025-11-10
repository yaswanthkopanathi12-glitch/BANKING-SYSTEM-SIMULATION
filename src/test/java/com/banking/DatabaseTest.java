package com.banking;

import com.banking.dao.Conn;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Database integration tests for Banking System
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DatabaseTest {
    private static final Logger LOGGER = Logger.getLogger(DatabaseTest.class.getName());
    private static BankingService service;
    private static Account testAccount;

    @BeforeAll
    static void setUp() {
        LOGGER.info("Setting up database tests...");
        try {
            // Initialize database
            Conn.createDatabaseIfNotExists();
            Conn.initializeDatabase();
            
            // Create service instance
            service = new BankingService();
            LOGGER.info("Test setup completed successfully");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Test setup failed", e);
            fail("Test setup failed: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    void testDatabaseConnection() {
        LOGGER.info("Testing database connection...");
        assertTrue(Conn.testConnection(), "Database connection should be successful");
    }

    @Test
    @Order(2)
    void testCreateAccount() {
        LOGGER.info("Testing account creation...");
        testAccount = service.createAccount("Test User", "test@example.com", "password123");
        assertNotNull(testAccount, "Created account should not be null");
        assertNotNull(testAccount.getAccountNumber(), "Account number should not be null");
        assertEquals("Test User", testAccount.getAccountHolderName(), "Account holder name should match");
        assertEquals(0.0, testAccount.getBalance(), "Initial balance should be zero");
    }

    @Test
    @Order(3)
    void testDeposit() {
        LOGGER.info("Testing deposit operation...");
        assertNotNull(testAccount, "Test account should exist");
        
        Transaction deposit = service.deposit(testAccount.getAccountNumber(), 1000.0, "Test deposit");
        assertNotNull(deposit, "Deposit transaction should not be null");
        assertEquals(1000.0, deposit.getAmount(), "Deposit amount should match");
        assertEquals(1000.0, deposit.getBalanceAfter(), "Balance after deposit should be correct");
    }

    @Test
    @Order(4)
    void testWithdrawal() {
        LOGGER.info("Testing withdrawal operation...");
        assertNotNull(testAccount, "Test account should exist");
        
        Transaction withdrawal = service.withdraw(testAccount.getAccountNumber(), 250.0, "Test withdrawal");
        assertNotNull(withdrawal, "Withdrawal transaction should not be null");
        assertEquals(250.0, withdrawal.getAmount(), "Withdrawal amount should match");
        assertEquals(750.0, withdrawal.getBalanceAfter(), "Balance after withdrawal should be correct");
    }

    @Test
    @Order(5)
    void testBalance() {
        LOGGER.info("Testing balance inquiry...");
        assertNotNull(testAccount, "Test account should exist");
        
        double balance = service.getBalance(testAccount.getAccountNumber());
        assertEquals(750.0, balance, "Balance should match expected amount");
    }

    @Test
    @Order(6)
    void testTransactionHistory() {
        LOGGER.info("Testing transaction history...");
        assertNotNull(testAccount, "Test account should exist");
        
        List<Transaction> transactions = service.getTransactionHistory(testAccount.getAccountNumber());
        assertNotNull(transactions, "Transaction list should not be null");
        assertEquals(2, transactions.size(), "Should have 2 transactions (deposit and withdrawal)");
    }

    @AfterAll
    static void tearDown() {
        LOGGER.info("Cleaning up test data...");
        try {
            // Clean up test account if it exists
            if (testAccount != null) {
                service.deleteAccount(testAccount.getAccountNumber());
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during cleanup", e);
        } finally {
            // Close database connection
            Conn.closeConnection();
            LOGGER.info("Database cleanup completed");
        }
    }
}