package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

/**
 * Login window for user authentication
 */
public class LoginWindow extends JFrame {
    private final BankingService bankingService;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginWindow(BankingService bankingService) {
        this.bankingService = bankingService;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setTitle("Banking System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create components
        JLabel titleLabel = new JLabel("Banking System Login", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        passwordField.setEchoChar('*');
        passwordField.setToolTipText("Enter your password");

        loginButton = new JButton("Login");
        registerButton = new JButton("Create New Account");

        // Button styling
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(120, 30));

        registerButton.setBackground(new Color(0, 153, 76));
        registerButton.setForeground(Color.WHITE);
        registerButton.setPreferredSize(new Dimension(150, 30));

        // Add action listeners
        loginButton.addActionListener(new LoginActionListener());
        registerButton.addActionListener(e -> openRegisterWindow());

        // Enter key triggers login
        passwordField.addActionListener(new LoginActionListener());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel (Title)
        JLabel header = new JLabel("Banking System Login", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 22));
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(header, BorderLayout.CENTER);

        // Center panel (Form)
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Email
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(emailField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(passwordField, gbc);

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        // Add to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // ✅ Fixed Login Action Listener
    private class LoginActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginWindow.this,
                        "Please enter both email and password",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Optional<Account> accountOpt = bankingService.authenticate(email, password);
                if (accountOpt.isPresent()) {
                    Account account = accountOpt.get();
                    JOptionPane.showMessageDialog(LoginWindow.this,
                            "Login successful! Welcome, " + account.getAccountHolderName(),
                            "Success", JOptionPane.INFORMATION_MESSAGE);

                    dispose();
                    new DashboardWindow(bankingService, account).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(LoginWindow.this,
                            "Invalid email or password",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(LoginWindow.this,
                        "Login error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openRegisterWindow() {
        dispose();
        new SignupOne(bankingService).setVisible(true);
    }

    // For testing the login window independently
    public static void main(String[] args) {
        BankingService dummyService = new BankingService();
        SwingUtilities.invokeLater(() -> new LoginWindow(dummyService).setVisible(true));
    }
}
