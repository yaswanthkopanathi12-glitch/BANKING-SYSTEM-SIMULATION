package com.banking.gui;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

/**
 * Fast Cash window for quick withdrawal amounts
 */
public class FastCash extends JFrame {
    private BankingService bankingService;
    private Account currentAccount;
    private JLabel balanceLabel;
    private JButton backButton;

    // Predefined fast cash amounts
    private final double[] FAST_CASH_AMOUNTS = {500, 1000, 2000, 5000, 10000, 20000};

    public FastCash(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;
        initializeComponents();
        setupLayout();
        loadBalanceData();
    }

    private void initializeComponents() {
        setTitle("Fast Cash - Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        // Balance label
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(Color.BLUE);
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Back button
        backButton = new JButton("Back to Dashboard");
        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(150, 40));
        backButton.addActionListener(e -> backToDashboard());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with balance
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        topPanel.add(balanceLabel);

        // Center panel with fast cash buttons
        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Create fast cash buttons
        for (double amount : FAST_CASH_AMOUNTS) {
            JButton cashButton = createFastCashButton(amount);
            centerPanel.add(cashButton);
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(backButton);

        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createFastCashButton(double amount) {
        DecimalFormat df = new DecimalFormat("#,##0");
        JButton button = new JButton("₹" + df.format(amount));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(150, 60));
        
        // Color coding based on amount
        if (amount <= 1000) {
            button.setBackground(Color.GREEN);
        } else if (amount <= 5000) {
            button.setBackground(Color.YELLOW);
        } else {
            button.setBackground(Color.ORANGE);
        }
        
        button.setForeground(Color.BLACK);
        
        button.addActionListener(new FastCashActionListener(amount));
        return button;
    }

    private void loadBalanceData() {
        try {
            // Refresh account data
            currentAccount = bankingService.getAccount(currentAccount.getAccountNumber()).orElse(currentAccount);
            
            // Update balance display
            DecimalFormat df = new DecimalFormat("#,##0.00");
            balanceLabel.setText("Available Balance: ₹" + df.format(currentAccount.getBalance()));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading balance data: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class FastCashActionListener implements ActionListener {
        private final double amount;

        public FastCashActionListener(double amount) {
            this.amount = amount;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            // Verify password first
            if (!PasswordVerificationDialog.verifyPassword(FastCash.this, bankingService, currentAccount, "Fast Cash Withdrawal")) {
                return;
            }

            int result = JOptionPane.showConfirmDialog(FastCash.this, 
                "Are you sure you want to withdraw ₹" + amount + "?", 
                "Confirm Fast Cash Withdrawal", 
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                try {
                    Transaction transaction = bankingService.withdraw(
                        currentAccount.getAccountNumber(), 
                        amount, 
                        "Fast Cash Withdrawal"
                    );
                    
                    JOptionPane.showMessageDialog(FastCash.this, 
                        "Fast Cash withdrawal successful!\nAmount: ₹" + amount + 
                        "\nNew Balance: ₹" + transaction.getBalanceAfter(), 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    
                    loadBalanceData();
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(FastCash.this, ex.getMessage(), 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void backToDashboard() {
        dispose();
        new DashboardWindow(bankingService, currentAccount).setVisible(true);
    }
}
