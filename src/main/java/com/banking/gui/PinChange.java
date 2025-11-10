package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * PIN Change window for changing account password
 */
public class PinChange extends JFrame {
    private BankingService bankingService;
    private Account currentAccount;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton changeButton;
    private JButton backButton;

    public PinChange(BankingService bankingService, Account account) {
        this.bankingService = bankingService;
        this.currentAccount = account;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setTitle("Change PIN/Password - Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        // Password fields
        currentPasswordField = new JPasswordField(20);
        currentPasswordField.setEchoChar('*'); // Explicitly set to show stars
        currentPasswordField.setToolTipText("Enter your current password");
        newPasswordField = new JPasswordField(20);
        newPasswordField.setEchoChar('*'); // Explicitly set to show stars
        newPasswordField.setToolTipText("Enter your new password (minimum 6 characters)");
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setEchoChar('*'); // Explicitly set to show stars
        confirmPasswordField.setToolTipText("Confirm your new password");

        // Buttons
        changeButton = new JButton("Change Password");
        backButton = new JButton("Back to Dashboard");

        // Button styling
        changeButton.setBackground(Color.GREEN);
        changeButton.setForeground(Color.WHITE);
        changeButton.setPreferredSize(new Dimension(150, 40));

        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(150, 40));

        // Add action listeners
        changeButton.addActionListener(new ChangePasswordActionListener());
        backButton.addActionListener(e -> backToDashboard());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Change Password", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel);

        // Center panel with form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);

        // Current password row
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(new JLabel("Current Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(currentPasswordField, gbc);

        // New password row
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("New Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(newPasswordField, gbc);

        // Confirm password row
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("Confirm Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(confirmPasswordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(changeButton);
        buttonPanel.add(backButton);

        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private class ChangePasswordActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(PinChange.this, 
                    "Please fill in all fields", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!currentPassword.equals(currentAccount.getPassword())) {
                JOptionPane.showMessageDialog(PinChange.this, 
                    "Current password is incorrect", 
                    "Invalid Password", JOptionPane.ERROR_MESSAGE);
                currentPasswordField.setText("");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(PinChange.this, 
                    "New passwords do not match", 
                    "Password Mismatch", JOptionPane.WARNING_MESSAGE);
                newPasswordField.setText("");
                confirmPasswordField.setText("");
                return;
            }

            if (!bankingService.isValidPassword(newPassword)) {
                JOptionPane.showMessageDialog(PinChange.this, 
                    "New password must be at least 6 characters long", 
                    "Invalid Password", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // Update password
                currentAccount.setPassword(newPassword);
                bankingService.updateAccount(currentAccount);
                
                JOptionPane.showMessageDialog(PinChange.this, 
                    "Password changed successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(PinChange.this, 
                    "Error changing password: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void backToDashboard() {
        dispose();
        new DashboardWindow(bankingService, currentAccount).setVisible(true);
    }
}
