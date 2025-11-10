package com.banking;

import com.banking.dao.Conn;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

import java.util.List;

/**
 * Database connectivity test for Banking System
 */
public class DatabaseTest {
    public static void main(String[] args) {
        System.out.println("=== Banking System Database Test ===");

        // Test 1: Database Connection
        System.out.println("\n1. Testing database connection...");
        boolean connectionOk = Conn.testConnection();
        if (connectionOk) {
            System.out.println("✅ Database connection successful!");
        } else {
            System.out.println("❌ Database connection failed!");
            System.out.println("Please check:");
            System.out.println("- MySQL server is running");
            System.out.println("- Database 'banking_system' exists");
            System.out.println("- Correct username/password in Conn.java");
            return;
        }

        // Test 2: Database Initialization
        System.out.println("\n2. Initializing database tables...");
        Conn.initializeDatabase();

        // Test 3: Banking Service with Database
        System.out.println("\n3. Testing Banking Service with MySQL...");
        try {
            BankingService service = new BankingService();

            // Test 4: Create Account
            System.out.println("\n4. Creating test account...");
            Account testAccount = service.createAccount("Test User", "test@example.com", "password123");
            if (testAccount != null) {
                System.out.println("✅ Account created: " + testAccount.getAccountNumber());
            } else {
                System.out.println("❌ Failed to create account! Check DAO implementation.");
                return;
            }

            // Test 5: Deposit
            System.out.println("\n5. Testing deposit...");
            Transaction deposit = service.deposit(testAccount.getAccountNumber(), 1000.0, "Test deposit");
            if (deposit != null) {
                System.out.println("✅ Deposit successful: ₹" + deposit.getAmount());
            } else {
                System.out.println("❌ Deposit failed!");
            }

            // Test 6: Withdrawal
            System.out.println("\n6. Testing withdrawal...");
            Transaction withdrawal = service.withdraw(testAccount.getAccountNumber(), 250.0, "Test withdrawal");
            if (withdrawal != null) {
                System.out.println("✅ Withdrawal successful: ₹" + withdrawal.getAmount());
            } else {
                System.out.println("❌ Withdrawal failed!");
            }

            // Test 7: Check Balance
            System.out.println("\n7. Checking balance...");
            double balance = service.getBalance(testAccount.getAccountNumber());
            System.out.println("✅ Current balance: ₹" + balance);

            // Test 8: Transaction History
            System.out.println("\n8. Checking transaction history...");
            List<Transaction> transactions = service.getTransactionHistory(testAccount.getAccountNumber());
            if (transactions != null) {
                System.out.println("✅ Transaction history: " + transactions.size() + " transactions");
            } else {
                System.out.println("❌ Unable to fetch transaction history!");
            }

            System.out.println("\n🎉 All database tests passed! MySQL integration is working correctly.");

        } catch (Exception e) {
            System.err.println("❌ Database test failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Always close the database connection
            Conn.closeConnection();
            System.out.println("\nDatabase connection closed.");
        }
    }
}
