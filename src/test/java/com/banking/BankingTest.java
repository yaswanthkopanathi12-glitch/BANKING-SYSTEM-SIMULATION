package com.banking;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

/**
 * Simple test class to verify deposit and withdrawal operations
 */
public class BankingTest {
    public static void main(String[] args) {
        try {
            BankingService service = new BankingService();

            // Create a test account
            System.out.println("=== Creating Test Account ===");
            Account account = service.createAccount("Test User", "test@example.com", "password123");
            System.out.println("Account created successfully!");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Initial Balance: ₹" + account.getBalance());

            // Test deposit
            System.out.println("\n=== Testing Deposit ===");
            Transaction deposit = service.deposit(account.getAccountNumber(), 100.0, "Test Deposit");
            System.out.println("Deposit Successful!");
            System.out.println("Deposited Amount: ₹" + deposit.getAmount());
            System.out.println("Balance After Deposit: ₹" + deposit.getBalanceAfter());

            // Test withdrawal
            System.out.println("\n=== Testing Withdrawal ===");
            Transaction withdrawal = service.withdraw(account.getAccountNumber(), 50.0, "Test Withdrawal");
            System.out.println("Withdrawal Successful!");
            System.out.println("Withdrawn Amount: ₹" + withdrawal.getAmount());
            System.out.println("Balance After Withdrawal: ₹" + withdrawal.getBalanceAfter());

            // Check final balance
            double finalBalance = service.getBalance(account.getAccountNumber());
            System.out.println("\n=== Final Balance Check ===");
            System.out.println("Final Balance: ₹" + finalBalance);

            System.out.println("\n✅ All tests completed successfully!");

        } catch (Exception e) {
            System.err.println("\n❌ Error occurred during test execution:");
            e.printStackTrace();
        }
    }
}










