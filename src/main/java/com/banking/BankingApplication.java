package com.banking;

import com.banking.gui.LoginWindow;
import com.banking.service.BankingService;

import javax.swing.*;

/**
 * Main application entry point
 */
public class BankingApplication {
    public static void main(String[] args) {
        // Create banking service
        BankingService bankingService = new BankingService();

        // Create and show login window
        SwingUtilities.invokeLater(() -> {
            LoginWindow loginWindow = new LoginWindow(bankingService);
            loginWindow.setVisible(true);
        });
    }
}
