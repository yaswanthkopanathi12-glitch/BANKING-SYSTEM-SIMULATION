package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

/**
 * Balance Enquiry window for checking account balance
 */
public class BalanceEnquiry extends JFrame {
    private final BankingService bankingService;
    private Account currentAccount;
    private JLabel balanceLabel;
    private JLabel accountNumberLabel;
    private JLabel accountHolderLabel;
    private JButton backButton;
    private JButton refreshButton;

    public BalanceEnquiry(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;

        initializeComponents();
        setupLayout();
        loadBalanceData();
    }

    /** Initialize UI components */
    private void initializeComponents() {
        setTitle("Balance Enquiry - Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        // Account info labels
        accountNumberLabel = new JLabel();
        accountNumberLabel.setFont(new Font("Arial", Font.BOLD, 16));
        accountNumberLabel.setHorizontalAlignment(SwingConstants.CENTER);

        accountHolderLabel = new JLabel();
        accountHolderLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        accountHolderLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Balance label
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        balanceLabel.setForeground(Color.BLUE);
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Buttons
        refreshButton = new JButton("Refresh Balance");
        refreshButton.setBackground(new Color(46, 204, 113)); // Green shade
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setPreferredSize(new Dimension(160, 40));

        backButton = new JButton("Back to Dashboard");
        backButton.setBackground(new Color(52, 152, 219)); // Blue shade
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(160, 40));

        // Add actions
        refreshButton.addActionListener(e -> loadBalanceData());
        backButton.addActionListener(e -> backToDashboard());
    }

    /** Set up window layout */
    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top: account info
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        topPanel.add(accountNumberLabel);
        topPanel.add(accountHolderLabel);

        // Center: balance info
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

        JLabel balanceTitleLabel = new JLabel("Current Balance", JLabel.CENTER);
        balanceTitleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        centerPanel.add(balanceTitleLabel, BorderLayout.NORTH);
        centerPanel.add(balanceLabel, BorderLayout.CENTER);

        // Bottom: buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        // Add everything
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /** Load or refresh balance info from DB */
    private void loadBalanceData() {
        try {
            // Fetch updated account details
            Account updatedAccount = bankingService.getAccount(currentAccount.getAccountNumber())
                    .orElse(currentAccount); // If Optional<Account>

            currentAccount = updatedAccount;

            // Update UI labels
            accountNumberLabel.setText("Account Number: " + currentAccount.getAccountNumber());
            accountHolderLabel.setText("Account Holder: " + currentAccount.getAccountHolderName());

            DecimalFormat df = new DecimalFormat("#,##0.00");
            balanceLabel.setText("₹" + df.format(currentAccount.getBalance()));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading balance data:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Return to dashboard window */
    private void backToDashboard() {
        dispose();

        try {
            // ⚠️ Make sure DashboardWindow exists in your project
            new DashboardWindow(bankingService, currentAccount).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to open Dashboard: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}










