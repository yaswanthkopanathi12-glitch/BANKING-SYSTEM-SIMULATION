package com.banking.gui;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.BankingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Mini Statement window showing recent transactions
 */
public class MiniStatement extends JFrame {
    private final BankingService bankingService;
    private Account currentAccount;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JButton backButton;
    private JButton refreshButton;

    public MiniStatement(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;

        initializeComponents();
        setupLayout();
        loadMiniStatement();
    }

    private void initializeComponents() {
        setTitle("Mini Statement - Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // ✅ Define column headers
        String[] columnNames = {"Date", "Type", "Amount", "Description", "Balance After"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // prevent cell editing
            }
        };

        // ✅ Create table
        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(25);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // ✅ Buttons
        refreshButton = new JButton("Refresh");
        backButton = new JButton("Back to Dashboard");

        // ✅ Button styling
        refreshButton.setBackground(new Color(0, 153, 76));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setPreferredSize(new Dimension(130, 40));

        backButton.setBackground(new Color(0, 102, 204));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setPreferredSize(new Dimension(160, 40));

        // ✅ Add action listeners
        refreshButton.addActionListener(e -> loadMiniStatement());
        backButton.addActionListener(e -> backToDashboard());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // ✅ Top panel (Title + Account Info)
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel titleLabel = new JLabel("Mini Statement", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel accountLabel = new JLabel(
                "Account: " + currentAccount.getAccountNumber() +
                "   |   Holder: " + currentAccount.getAccountHolderName(),
                JLabel.CENTER
        );
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        topPanel.add(titleLabel);
        topPanel.add(accountLabel);

        // ✅ Center panel (Transaction Table)
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // ✅ Bottom panel (Buttons)
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        // ✅ Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadMiniStatement() {
        tableModel.setRowCount(0); // Clear old data
        try {
            List<Transaction> transactions =
                    bankingService.getTransactionHistory(currentAccount.getAccountNumber());

            if (transactions == null || transactions.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No transactions found for this account.",
                        "Mini Statement", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            DecimalFormat df = new DecimalFormat("#,##0.00");

            // ✅ Show last 10 transactions only
            int startIndex = Math.max(0, transactions.size() - 10);
            List<Transaction> miniTransactions = transactions.subList(startIndex, transactions.size());

            for (Transaction transaction : miniTransactions) {
                Object[] row = {
                        transaction.getTimestamp().format(formatter),
                        transaction.getType().getDisplayName(),
                        "₹" + df.format(transaction.getAmount()),
                        transaction.getDescription(),
                        "₹" + df.format(transaction.getBalanceAfter())
                };
                tableModel.addRow(row);
            }

            // ✅ Success message
            Transaction lastTransaction = transactions.get(transactions.size() - 1);
            JOptionPane.showMessageDialog(this,
                    "Mini Statement loaded successfully!\n" +
                    "Total Transactions: " + transactions.size() + "\n" +
                    "Current Balance: ₹" + df.format(lastTransaction.getBalanceAfter()),
                    "Mini Statement", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading mini statement: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backToDashboard() {
        dispose();
        new DashboardWindow(bankingService, currentAccount).setVisible(true);
    }

    // ✅ Optional main method for standalone testing
    public static void main(String[] args) {
        // Dummy data for testing (only if needed)
        BankingService dummyService = new BankingService();
        Account dummyAccount = new Account("12345", "John Doe", "john@example.com", "password123");
        dummyAccount.setBalance(50000.00);

        SwingUtilities.invokeLater(() -> new MiniStatement(dummyService, dummyAccount).setVisible(true));
    }
}

