package com.banking.gui;

import com.banking.model.Account;
import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.Map;

/**
 * Third step of multi-step signup process - Review and Create Account
 */
public class SignupThree extends JFrame {
    private BankingService bankingService;
    private Map<String, String> personalData;
    private Map<String, String> accountData;
    private JTextArea reviewArea;
    private JButton createAccountButton;
    private JButton backButton;

    public SignupThree(BankingService bankingService, Map<String, String> personalData, Map<String, String> accountData) {
        this.bankingService = bankingService;
        this.personalData = personalData;
        this.accountData = accountData;
        initializeComponents();
        setupLayout();
        loadReviewData();
    }

    private void initializeComponents() {
        setTitle("Signup - Step 3: Review and Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);

        // Review text area
        reviewArea = new JTextArea(20, 50);
        reviewArea.setEditable(false);
        reviewArea.setFont(new Font("Arial", Font.PLAIN, 12));
        reviewArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Buttons
        createAccountButton = new JButton("Create Account");
        backButton = new JButton("Back");

        // Button styling
        createAccountButton.setBackground(Color.GREEN);
        createAccountButton.setForeground(Color.WHITE);
        createAccountButton.setPreferredSize(new Dimension(150, 40));

        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(100, 40));

        // Add action listeners
        createAccountButton.addActionListener(new CreateAccountActionListener());
        backButton.addActionListener(e -> backToPrevious());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Review Your Information", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(titleLabel);

        // Center panel with review area
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centerPanel.add(new JScrollPane(reviewArea), BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(createAccountButton);
        buttonPanel.add(backButton);

        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadReviewData() {
        StringBuilder review = new StringBuilder();
        
        review.append("PERSONAL INFORMATION\n");
        review.append("===================\n");
        review.append("Name: ").append(personalData.get("firstName")).append(" ").append(personalData.get("lastName")).append("\n");
        review.append("Father's Name: ").append(personalData.get("fatherName")).append("\n");
        review.append("Date of Birth: ").append(personalData.get("dob")).append("\n");
        review.append("Email: ").append(personalData.get("email")).append("\n");
        review.append("Mobile: ").append(personalData.get("mobile")).append("\n");
        review.append("Gender: ").append(personalData.get("gender")).append("\n");
        review.append("Marital Status: ").append(personalData.get("maritalStatus")).append("\n");
        review.append("Address: ").append(personalData.get("address")).append("\n");
        review.append("City: ").append(personalData.get("city")).append("\n");
        review.append("State: ").append(personalData.get("state")).append("\n");
        review.append("PIN Code: ").append(personalData.get("pincode")).append("\n\n");
        
        review.append("ACCOUNT DETAILS\n");
        review.append("===============\n");
        review.append("Account Type: ").append(accountData.get("accountType")).append("\n");
        review.append("Card Type: ").append(accountData.get("cardType")).append("\n");
        review.append("Service Required: ").append(accountData.get("serviceRequired")).append("\n");
        
        try {
            double initialDeposit = Double.parseDouble(accountData.get("initialDeposit"));
            DecimalFormat df = new DecimalFormat("#,##0.00");
            review.append("Initial Deposit: ₹").append(df.format(initialDeposit)).append("\n");
        } catch (NumberFormatException e) {
            review.append("Initial Deposit: ₹0.00\n");
        }
        
        review.append("\nPlease review all information carefully before creating your account.\n");
        review.append("Once created, you can login using your email and password.");
        
        reviewArea.setText(review.toString());
    }

    private class CreateAccountActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int result = JOptionPane.showConfirmDialog(SignupThree.this, 
                "Are you sure you want to create this account with the above information?", 
                "Confirm Account Creation", 
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                try {
                    // Create account
                    String fullName = personalData.get("firstName") + " " + personalData.get("lastName");
                    String email = personalData.get("email");
                    String password = accountData.get("password");
                    
                    Account newAccount = bankingService.createAccount(fullName, email, password);
                    
                    // Add initial deposit if specified
                    try {
                        double initialDeposit = Double.parseDouble(accountData.get("initialDeposit"));
                        if (initialDeposit > 0) {
                            bankingService.deposit(newAccount.getAccountNumber(), initialDeposit, "Initial Deposit");
                        }
                    } catch (NumberFormatException ex) {
                        // Initial deposit was 0 or invalid, continue
                    }
                    
                    // Show success message
                    DecimalFormat df = new DecimalFormat("#,##0.00");
                    JOptionPane.showMessageDialog(SignupThree.this, 
                        "Account created successfully!\n\n" +
                        "Account Number: " + newAccount.getAccountNumber() + "\n" +
                        "Account Holder: " + newAccount.getAccountHolderName() + "\n" +
                        "Email: " + newAccount.getEmail() + "\n" +
                        "Initial Balance: ₹" + df.format(newAccount.getBalance()) + "\n\n" +
                        "You can now login using your email and password.", 
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Go to login
                    dispose();
                    new LoginWindow(bankingService).setVisible(true);
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SignupThree.this, 
                        "Error creating account: " + ex.getMessage(), 
                        "Account Creation Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void backToPrevious() {
        dispose();
        new SignupTwo(bankingService, personalData).setVisible(true);
    }
}
