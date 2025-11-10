package com.banking.gui;

import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

/**
 * Second step of multi-step signup process - Account Details
 */
public class SignupTwo extends JFrame {
    private BankingService bankingService;
    private Map<String, String> personalData;
    private JComboBox<String> accountTypeComboBox;
    private JComboBox<String> cardTypeComboBox;
    private JComboBox<String> serviceRequiredComboBox;
    private JTextField initialDepositField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton nextButton;
    private JButton backButton;

    public SignupTwo(BankingService bankingService, Map<String, String> personalData) {
        this.bankingService = bankingService;
        this.personalData = personalData;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setTitle("Signup - Step 2: Account Details");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);

        // Combo boxes
        accountTypeComboBox = new JComboBox<>(new String[]{"Savings Account", "Current Account", "Fixed Deposit"});
        cardTypeComboBox = new JComboBox<>(new String[]{"Debit Card", "Credit Card", "Both", "None"});
        serviceRequiredComboBox = new JComboBox<>(new String[]{"Net Banking", "Mobile Banking", "Both", "None"});

        // Text fields
        initialDepositField = new JTextField(20);
        passwordField = new JPasswordField(20);
        passwordField.setEchoChar('*'); // Explicitly set to show stars
        passwordField.setToolTipText("Enter your password (minimum 6 characters)");
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setEchoChar('*'); // Explicitly set to show stars
        confirmPasswordField.setToolTipText("Confirm your password");

        // Buttons
        nextButton = new JButton("Next");
        backButton = new JButton("Back");

        // Button styling
        nextButton.setBackground(Color.GREEN);
        nextButton.setForeground(Color.WHITE);
        nextButton.setPreferredSize(new Dimension(100, 40));

        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(100, 40));

        // Add action listeners
        nextButton.addActionListener(new NextActionListener());
        backButton.addActionListener(e -> backToPrevious());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Account Details", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(titleLabel);

        // Center panel with form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);

        int row = 0;

        // Account Information Section
        addFormRow(centerPanel, gbc, row++, "Account Type:", accountTypeComboBox);
        addFormRow(centerPanel, gbc, row++, "Card Type:", cardTypeComboBox);
        addFormRow(centerPanel, gbc, row++, "Service Required:", serviceRequiredComboBox);
        addFormRow(centerPanel, gbc, row++, "Initial Deposit (₹):", initialDepositField);
        addFormRow(centerPanel, gbc, row++, "Password:", passwordField);
        addFormRow(centerPanel, gbc, row++, "Confirm Password:", confirmPasswordField);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(nextButton);
        buttonPanel.add(backButton);

        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent component) {
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(component, gbc);
        
        gbc.fill = GridBagConstraints.NONE;
    }

    private class NextActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(SignupTwo.this, 
                    "Please enter password and confirm password", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(SignupTwo.this, 
                    "Passwords do not match", 
                    "Password Mismatch", JOptionPane.WARNING_MESSAGE);
                passwordField.setText("");
                confirmPasswordField.setText("");
                return;
            }

            if (!bankingService.isValidPassword(password)) {
                JOptionPane.showMessageDialog(SignupTwo.this, 
                    "Password must be at least 6 characters long", 
                    "Invalid Password", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validate initial deposit
            try {
                double initialDeposit = Double.parseDouble(initialDepositField.getText().trim());
                if (initialDeposit < 0) {
                    JOptionPane.showMessageDialog(SignupTwo.this, 
                        "Initial deposit cannot be negative", 
                        "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SignupTwo.this, 
                    "Please enter a valid initial deposit amount", 
                    "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Store data and move to next step
            Map<String, String> accountData = getFormData();
            dispose();
            new SignupThree(bankingService, personalData, accountData).setVisible(true);
        }
    }

    private Map<String, String> getFormData() {
        Map<String, String> data = new java.util.HashMap<>();
        data.put("accountType", (String) accountTypeComboBox.getSelectedItem());
        data.put("cardType", (String) cardTypeComboBox.getSelectedItem());
        data.put("serviceRequired", (String) serviceRequiredComboBox.getSelectedItem());
        data.put("initialDeposit", initialDepositField.getText().trim());
        data.put("password", new String(passwordField.getPassword()));
        return data;
    }

    private void backToPrevious() {
        dispose();
        new SignupOne(bankingService).setVisible(true);
    }
}
