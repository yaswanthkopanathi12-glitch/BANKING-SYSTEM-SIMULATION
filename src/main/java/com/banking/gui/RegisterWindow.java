package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Registration window for creating new accounts
 */
public class RegisterWindow extends JFrame {
    private BankingService bankingService;
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;

    public RegisterWindow(BankingService bankingService) {
        this.bankingService = bankingService;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setTitle("Banking System - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);

        // Create components
        JLabel titleLabel = new JLabel("Create New Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        passwordField.setEchoChar('*'); // Explicitly set to show stars
        passwordField.setToolTipText("Enter your password (minimum 6 characters)");
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setEchoChar('*'); // Explicitly set to show stars
        confirmPasswordField.setToolTipText("Confirm your password");

        registerButton = new JButton("Create Account");
        backButton = new JButton("Back to Login");

        // Button styling
        registerButton.setBackground(Color.GREEN);
        registerButton.setForeground(Color.WHITE);
        registerButton.setPreferredSize(new Dimension(140, 30));

        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(140, 30));

        // Add action listeners
        registerButton.addActionListener(new RegisterActionListener());
        backButton.addActionListener(e -> backToLogin());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Create New Account", JLabel.CENTER));
        topPanel.getComponent(0).setFont(new Font("Arial", Font.BOLD, 18));

        // Center panel with form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);

        // Name row
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(nameField, gbc);

        // Email row
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(emailField, gbc);

        // Password row
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(passwordField, gbc);

        // Confirm Password row
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        centerPanel.add(new JLabel("Confirm Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerPanel.add(confirmPasswordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private class RegisterActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Please fill in all fields", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Passwords do not match", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
                passwordField.setText("");
                confirmPasswordField.setText("");
                return;
            }

            if (!bankingService.isValidEmail(email)) {
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Please enter a valid email address", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!bankingService.isValidPassword(password)) {
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Password must be at least 6 characters long", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Account newAccount = bankingService.createAccount(name, email, password);
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Account created successfully!\nAccount Number: " + newAccount.getAccountNumber() + 
                    "\nName: " + newAccount.getAccountHolderName(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                nameField.setText("");
                emailField.setText("");
                passwordField.setText("");
                confirmPasswordField.setText("");
                
                // Go back to login
                backToLogin();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(RegisterWindow.this, 
                    "Registration failed: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void backToLogin() {
        dispose();
        new LoginWindow(bankingService).setVisible(true);
    }
}
