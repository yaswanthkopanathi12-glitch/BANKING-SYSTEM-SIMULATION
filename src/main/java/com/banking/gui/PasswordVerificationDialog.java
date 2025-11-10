package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Password verification dialog for sensitive banking operations
 */
public class PasswordVerificationDialog extends JDialog {
    private Account currentAccount;
    private JPasswordField passwordField;
    private JButton verifyButton;
    private JButton cancelButton;
    private boolean isVerified = false;
    private String operationName;

    public PasswordVerificationDialog(JFrame parent, BankingService bankingService, Account account, String operationName) {
        super(parent, "Password Verification", true);
        this.currentAccount = account;
        this.operationName = operationName;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setSize(400, 200);
        setLocationRelativeTo(getParent());
        setResizable(false);

        // Password field
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setEchoChar('*'); // Explicitly set to show stars
        passwordField.setToolTipText("Enter your password");

        // Buttons
        verifyButton = new JButton("Verify");
        cancelButton = new JButton("Cancel");

        // Button styling
        verifyButton.setBackground(Color.GREEN);
        verifyButton.setForeground(Color.WHITE);
        verifyButton.setPreferredSize(new Dimension(100, 35));

        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(100, 35));

        // Add action listeners
        verifyButton.addActionListener(new VerifyActionListener());
        cancelButton.addActionListener(e -> {
            isVerified = false;
            dispose();
        });

        // Enter key listener
        passwordField.addActionListener(new VerifyActionListener());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with message
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel messageLabel = new JLabel("<html><center>Please enter your password to access<br><b>" + operationName + "</b></center></html>", JLabel.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        topPanel.add(messageLabel);

        // Center panel with password field
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(passwordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(verifyButton);
        buttonPanel.add(cancelButton);

        // Add panels to dialog
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private class VerifyActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String password = new String(passwordField.getPassword());
            
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(PasswordVerificationDialog.this, 
                    "Please enter your password", 
                    "Password Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.equals(currentAccount.getPassword())) {
                isVerified = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(PasswordVerificationDialog.this, 
                    "Incorrect password. Please try again.", 
                    "Invalid Password", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocus();
            }
        }
    }

    public boolean isVerified() {
        return isVerified;
    }

    public static boolean verifyPassword(JFrame parent, BankingService bankingService, Account account, String operationName) {
        PasswordVerificationDialog dialog = new PasswordVerificationDialog(parent, bankingService, account, operationName);
        dialog.setVisible(true);
        return dialog.isVerified();
    }
}
