package com.banking.service;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BankingService
 */
public class BankingServiceTest {
    private BankingService bankingService;

    @BeforeEach
    void setUp() {
        bankingService = new BankingService();
    }

    @Test
    void testCreateAccount() {
        String name = "John Doe";
        String email = "john@example.com";
        String password = "password123";

        Account account = bankingService.createAccount(name, email, password);

        assertNotNull(account);
        assertEquals(name, account.getAccountHolderName());
        assertEquals(email, account.getEmail());
        assertEquals(password, account.getPassword());
        assertEquals(0.0, account.getBalance());
        assertNotNull(account.getAccountNumber());
    }

    @Test
    void testCreateAccountWithDuplicateEmail() {
        String email = "test@example.com";
        bankingService.createAccount("User1", email, "password1");

        assertThrows(IllegalArgumentException.class, () -> {
            bankingService.createAccount("User2", email, "password2");
        });
    }

    @Test
    void testAuthenticate() {
        String email = "auth@example.com";
        String password = "password123";
        Account account = bankingService.createAccount("Test User", email, password);

        var result = bankingService.authenticate(email, password);
        assertTrue(result.isPresent());
        assertEquals(account.getAccountNumber(), result.get().getAccountNumber());
    }

    @Test
    void testAuthenticateWithWrongPassword() {
        String email = "wrong@example.com";
        String password = "password123";
        bankingService.createAccount("Test User", email, password);

        var result = bankingService.authenticate(email, "wrongpassword");
        assertFalse(result.isPresent());
    }

    @Test
    void testDeposit() {
        Account account = bankingService.createAccount("Test User", "deposit@example.com", "password");
        double amount = 100.0;
        String description = "Test deposit";

        Transaction transaction = bankingService.deposit(account.getAccountNumber(), amount, description);

        assertNotNull(transaction);
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals(amount, transaction.getAmount());
        assertEquals(description, transaction.getDescription());
        assertEquals(amount, transaction.getBalanceAfter());

        double balance = bankingService.getBalance(account.getAccountNumber());
        assertEquals(amount, balance);
    }

    @Test
    void testWithdraw() {
        Account account = bankingService.createAccount("Test User", "withdraw@example.com", "password");
        double depositAmount = 200.0;
        double withdrawAmount = 50.0;

        bankingService.deposit(account.getAccountNumber(), depositAmount, "Initial deposit");
        Transaction transaction = bankingService.withdraw(account.getAccountNumber(), withdrawAmount, "Test withdrawal");

        assertNotNull(transaction);
        assertEquals(TransactionType.WITHDRAWAL, transaction.getType());
        assertEquals(withdrawAmount, transaction.getAmount());
        assertEquals(depositAmount - withdrawAmount, transaction.getBalanceAfter());

        double balance = bankingService.getBalance(account.getAccountNumber());
        assertEquals(depositAmount - withdrawAmount, balance);
    }

    @Test
    void testWithdrawInsufficientFunds() {
        Account account = bankingService.createAccount("Test User", "insufficient@example.com", "password");

        assertThrows(IllegalArgumentException.class, () -> {
            bankingService.withdraw(account.getAccountNumber(), 100.0, "Test withdrawal");
        });
    }

    @Test
    void testGetTransactionHistory() {
        Account account = bankingService.createAccount("Test User", "history@example.com", "password");
        String accountNumber = account.getAccountNumber();

        bankingService.deposit(accountNumber, 100.0, "Deposit 1");
        bankingService.deposit(accountNumber, 50.0, "Deposit 2");
        bankingService.withdraw(accountNumber, 25.0, "Withdrawal 1");

        List<Transaction> history = bankingService.getTransactionHistory(accountNumber);
        assertEquals(3, history.size());
    }

    @Test
    void testEmailValidation() {
        assertTrue(bankingService.isValidEmail("test@example.com"));
        assertTrue(bankingService.isValidEmail("user.name@domain.co.uk"));
        assertFalse(bankingService.isValidEmail("invalid-email"));
        assertFalse(bankingService.isValidEmail("@domain.com"));
        assertFalse(bankingService.isValidEmail("user@"));
    }

    @Test
    void testPasswordValidation() {
        assertTrue(bankingService.isValidPassword("password123"));
        assertTrue(bankingService.isValidPassword("123456"));
        assertFalse(bankingService.isValidPassword("12345"));
        assertFalse(bankingService.isValidPassword(""));
        assertFalse(bankingService.isValidPassword(null));
    }
}






