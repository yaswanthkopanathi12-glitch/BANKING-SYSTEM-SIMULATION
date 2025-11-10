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
 * Transactions window showing complete transaction history
 */
public class Transactions extends JFrame {
    private final BankingService bankingService;
    private final Account currentAccount;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JButton backButton;
    private JButton refreshButton;
    private JButton exportButton;

    public Transactions(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;
        initializeComponents();
        setupLayout();
        loadTransactionHistory();
    }

    private void initializeComponents() {
        setTitle("Transaction History - Banking System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // ✅ Prevents closing the whole app
        setSize(900, 700);
        setLocationRelativeTo(null);

        // Transaction table setup
        String[] columnNames = {"Transaction ID", "Date", "Type", "Amount", "Description", "Balance After"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(tableModel);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.setRowHeight(25);

        // Style table
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 11));

        // Set column widths safely (check count to avoid runtime error)
        if (transactionTable.getColumnModel().getColumnCount() >= 6) {
            transactionTable.getColumnModel().getColumn(0).setPreferredWidth(120);
            transactionTable.getColumnModel().getColumn(1).setPreferredWidth(150);
            transactionTable.getColumnModel().getColumn(2).setPreferredWidth(100);
            transactionTable.getColumnModel().getColumn(3).setPreferredWidth(120);
            transactionTable.getColumnModel().getColumn(4).setPreferredWidth(200);
            transactionTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        }

        // Buttons
        refreshButton = new JButton("Refresh");
        exportButton = new JButton("Export");
        backButton = new JButton("Back to Dashboard");

        // Button styling
        refreshButton.setBackground(new Color(34, 139, 34));
        refreshButton.setForeground(Color.WHITE);

        exportButton.setBackground(new Color(255, 140, 0));
        exportButton.setForeground(Color.WHITE);

        backButton.setBackground(new Color(30, 144, 255));
        backButton.setForeground(Color.WHITE);

        refreshButton.setPreferredSize(new Dimension(100, 40));
        exportButton.setPreferredSize(new Dimension(100, 40));
        backButton.setPreferredSize(new Dimension(150, 40));

        // Add action listeners
        refreshButton.addActionListener(e -> loadTransactionHistory());
        exportButton.addActionListener(new ExportActionListener());
        backButton.addActionListener(e -> backToDashboard());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title and account info
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Transaction History", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel accountLabel = new JLabel(
                "Account: " + currentAccount.getAccountNumber() +
                " | Holder: " + currentAccount.getAccountHolderName(),
                JLabel.CENTER
        );
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(accountLabel, BorderLayout.SOUTH);

        // Center panel with transaction table
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centerPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(backButton);

        // Add all panels
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadTransactionHistory() {
        tableModel.setRowCount(0);
        try {
            List<Transaction> transactions =
                    bankingService.getTransactionHistory(currentAccount.getAccountNumber());

            if (transactions == null || transactions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transactions found for this account.",
                        "Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            DecimalFormat df = new DecimalFormat("#,##0.00");

            for (Transaction transaction : transactions) {
                Object[] row = {
                        transaction.getTransactionId(),
                        transaction.getTimestamp().format(formatter),
                        transaction.getType().getDisplayName(),
                        "₹" + df.format(transaction.getAmount()),
                        transaction.getDescription(),
                        "₹" + df.format(transaction.getBalanceAfter())
                };
                tableModel.addRow(row);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading transaction history: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ExportActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Export Transaction History");
                fileChooser.setSelectedFile(new java.io.File("transaction_history.txt"));

                int result = fileChooser.showSaveDialog(Transactions.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = fileChooser.getSelectedFile();
                    exportToFile(file);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(Transactions.this,
                        "Error exporting transactions: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void exportToFile(java.io.File file) throws java.io.IOException {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {
                writer.println("Transaction History for Account: " + currentAccount.getAccountNumber());
                writer.println("Account Holder: " + currentAccount.getAccountHolderName());
                writer.println("Export Date: " + java.time.LocalDateTime.now());
                writer.println("=".repeat(80));

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    writer.printf("%-15s %-20s %-12s %-15s %-25s %-15s%n",
                            tableModel.getValueAt(i, 0),
                            tableModel.getValueAt(i, 1),
                            tableModel.getValueAt(i, 2),
                            tableModel.getValueAt(i, 3),
                            tableModel.getValueAt(i, 4),
                            tableModel.getValueAt(i, 5)
                    );
                }

                JOptionPane.showMessageDialog(Transactions.this,
                        "Transaction history exported successfully to: " + file.getAbsolutePath(),
                        "Export Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void backToDashboard() {
        dispose();
        // ✅ Ensure DashboardWindow exists in your project
        new DashboardWindow(bankingService, currentAccount).setVisible(true);
    }
}












