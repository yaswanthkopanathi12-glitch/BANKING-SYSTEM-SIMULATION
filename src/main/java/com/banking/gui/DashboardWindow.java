package com.banking.gui;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main dashboard window for banking operations
 */
public class DashboardWindow extends JFrame {
    private BankingService bankingService;
    private Account currentAccount;
    private JLabel welcomeLabel;
    private JLabel balanceLabel;
    private JTextField amountField;
    private JTextField descriptionField;
    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public DashboardWindow(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;
        initializeComponents();
        setupLayout();
        loadAccountData();
    }

    private void initializeComponents() {
        setTitle("Banking System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Welcome label
        welcomeLabel = new JLabel("Welcome, " + currentAccount.getAccountHolderName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));

        // Balance label
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(Color.BLUE);

        // Amount field
        amountField = new JTextField(10);
        amountField.setToolTipText("Enter amount");

        // Description field
        descriptionField = new JTextField(20);
        descriptionField.setToolTipText("Enter description (optional)");

        // Transaction table
        String[] columnNames = {"Date", "Type", "Amount", "Description", "Balance After"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(tableModel);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(transactionTable);

        // Buttons
        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        JButton balanceEnquiryButton = new JButton("Balance Enquiry");
        JButton fastCashButton = new JButton("Fast Cash");
        JButton miniStatementButton = new JButton("Mini Statement");
        JButton transactionsButton = new JButton("Transactions");
        JButton pinChangeButton = new JButton("Change PIN");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");

        // Button styling
        depositButton.setBackground(Color.GREEN);
        depositButton.setForeground(Color.WHITE);
        withdrawButton.setBackground(Color.RED);
        withdrawButton.setForeground(Color.WHITE);
        balanceEnquiryButton.setBackground(Color.BLUE);
        balanceEnquiryButton.setForeground(Color.WHITE);
        fastCashButton.setBackground(Color.ORANGE);
        fastCashButton.setForeground(Color.WHITE);
        miniStatementButton.setBackground(Color.CYAN);
        miniStatementButton.setForeground(Color.BLACK);
        transactionsButton.setBackground(Color.MAGENTA);
        transactionsButton.setForeground(Color.WHITE);
        pinChangeButton.setBackground(Color.PINK);
        pinChangeButton.setForeground(Color.BLACK);
        refreshButton.setBackground(Color.BLUE);
        refreshButton.setForeground(Color.WHITE);
        logoutButton.setBackground(Color.GRAY);
        logoutButton.setForeground(Color.WHITE);

        // Add action listeners
        depositButton.addActionListener(new DepositActionListener());
        withdrawButton.addActionListener(new WithdrawActionListener());
        balanceEnquiryButton.addActionListener(e -> openBalanceEnquiry());
        fastCashButton.addActionListener(e -> openFastCash());
        miniStatementButton.addActionListener(e -> openMiniStatement());
        transactionsButton.addActionListener(e -> openTransactions());
        pinChangeButton.addActionListener(e -> openPinChange());
        refreshButton.addActionListener(e -> loadAccountData());
        logoutButton.addActionListener(e -> logout());

        // Layout components
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(welcomeLabel);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(balanceLabel);

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descriptionField);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(balanceEnquiryButton);
        buttonPanel.add(fastCashButton);
        buttonPanel.add(miniStatementButton);
        buttonPanel.add(transactionsButton);
        buttonPanel.add(pinChangeButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(mainPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(contentPanel);
    }

    private void setupLayout() {
        // Layout is handled in initializeComponents
    }

    private void loadAccountData() {
        try {
            // Refresh account data
            currentAccount = bankingService.getAccount(currentAccount.getAccountNumber()).orElse(currentAccount);
            
            // Update balance display
            DecimalFormat df = new DecimalFormat("#,##0.00");
            balanceLabel.setText("Balance: ₹" + df.format(currentAccount.getBalance()));

            // Load transaction history
            loadTransactionHistory();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading account data: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTransactionHistory() {
        tableModel.setRowCount(0);
        try {
            List<Transaction> transactions = bankingService.getTransactionHistory(currentAccount.getAccountNumber());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            DecimalFormat df = new DecimalFormat("#,##0.00");

            for (Transaction transaction : transactions) {
                Object[] row = {
                    transaction.getTimestamp().format(formatter),
                    transaction.getType().getDisplayName(),
                    "₹" + df.format(transaction.getAmount()),
                    transaction.getDescription(),
                    "₹" + df.format(transaction.getBalanceAfter())
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading transaction history: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private class DepositActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Verify password first
            if (!PasswordVerificationDialog.verifyPassword(DashboardWindow.this, bankingService, currentAccount, "Deposit Money")) {
                return;
            }
            try {
                double amount = Double.parseDouble(amountField.getText());
                String description = descriptionField.getText().trim();               
                if (description.isEmpty()) {
                    description = "Deposit";
                }
                Transaction transaction = bankingService.deposit(currentAccount.getAccountNumber(), amount, description);               
                JOptionPane.showMessageDialog(DashboardWindow.this, 
                    "Deposit successful!\nAmount: ₹" + amount + "\nNew Balance: ₹" + transaction.getBalanceAfter(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);               
                amountField.setText("");
                descriptionField.setText("");
                loadAccountData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(DashboardWindow.this, "Please enter a valid amount", 
                                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(DashboardWindow.this, ex.getMessage(), 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private class WithdrawActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Verify password first
            if (!PasswordVerificationDialog.verifyPassword(DashboardWindow.this, bankingService, currentAccount, "Withdraw Money")) {
                return;
            }
            try {
                double amount = Double.parseDouble(amountField.getText());
                String description = descriptionField.getText().trim();               
                if (description.isEmpty()) {
                    description = "Withdrawal";
                }
                Transaction transaction = bankingService.withdraw(currentAccount.getAccountNumber(), amount, description);     
                JOptionPane.showMessageDialog(DashboardWindow.this, 
                    "Withdrawal successful!\nAmount: ₹" + amount + "\nNew Balance: ₹" + transaction.getBalanceAfter(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                amountField.setText("");
                descriptionField.setText("");
                loadAccountData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(DashboardWindow.this, "Please enter a valid amount", 
                                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(DashboardWindow.this, ex.getMessage(), 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void openBalanceEnquiry() {
        if (PasswordVerificationDialog.verifyPassword(this, bankingService, currentAccount, "Balance Enquiry")) {
            dispose();
            new BalanceEnquiry(bankingService, currentAccount).setVisible(true);
        }
    }
    private void openFastCash() {
        if (PasswordVerificationDialog.verifyPassword(this, bankingService, currentAccount, "Fast Cash")) {
            dispose();
            new FastCash(bankingService, currentAccount).setVisible(true);
        }
    }
    private void openMiniStatement() {
        if (PasswordVerificationDialog.verifyPassword(this, bankingService, currentAccount, "Mini Statement")) {
            dispose();
            new MiniStatement(bankingService, currentAccount).setVisible(true);
        }
    }
    private void openTransactions() {
        if (PasswordVerificationDialog.verifyPassword(this, bankingService, currentAccount, "Transaction History")) {
            dispose();
            new Transactions(bankingService, currentAccount).setVisible(true);
        }
    }
    private void openPinChange() {
        if (PasswordVerificationDialog.verifyPassword(this, bankingService, currentAccount, "Change PIN")) {
            dispose();
            new PinChange(bankingService, currentAccount).setVisible(true);
        }
    }
    private void logout() {
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                                                 "Logout", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            dispose();
            new LoginWindow(bankingService).setVisible(true);
        }
    }
}
