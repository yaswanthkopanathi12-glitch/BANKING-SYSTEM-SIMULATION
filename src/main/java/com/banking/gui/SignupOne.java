package com.banking.gui;

import com.banking.service.BankingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * First step of multi-step signup process - Personal Information
 */
public class SignupOne extends JFrame {
    private BankingService bankingService;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField fatherNameField;
    private JTextField dobField;
    private JTextField emailField;
    private JTextField mobileField;
    private JComboBox<String> genderComboBox;
    private JComboBox<String> maritalStatusComboBox;
    private JTextField addressField;
    private JTextField cityField;
    private JTextField stateField;
    private JTextField pincodeField;
    private JButton nextButton;
    private JButton backButton;

    public SignupOne(BankingService bankingService) {
        this.bankingService = bankingService;
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        setTitle("Signup - Step 1: Personal Information");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLocationRelativeTo(null);

        // Text fields
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        fatherNameField = new JTextField(20);
        dobField = new JTextField(20);
        emailField = new JTextField(20);
        mobileField = new JTextField(20);
        addressField = new JTextField(20);
        cityField = new JTextField(20);
        stateField = new JTextField(20);
        pincodeField = new JTextField(20);

        // Combo boxes
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        maritalStatusComboBox = new JComboBox<>(new String[]{"Single", "Married", "Divorced", "Widowed"});

        // Buttons
        nextButton = new JButton("Next");
        backButton = new JButton("Back to Login");

        // Button styling
        nextButton.setBackground(Color.GREEN);
        nextButton.setForeground(Color.WHITE);
        nextButton.setPreferredSize(new Dimension(100, 40));

        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(120, 40));

        // Add action listeners
        nextButton.addActionListener(new NextActionListener());
        backButton.addActionListener(e -> backToLogin());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Personal Information", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(titleLabel);

        // Center panel with form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        int row = 0;

        // Personal Information Section
        addFormRow(centerPanel, gbc, row++, "First Name:", firstNameField);
        addFormRow(centerPanel, gbc, row++, "Last Name:", lastNameField);
        addFormRow(centerPanel, gbc, row++, "Father's Name:", fatherNameField);
        addFormRow(centerPanel, gbc, row++, "Date of Birth (DD/MM/YYYY):", dobField);
        addFormRow(centerPanel, gbc, row++, "Email:", emailField);
        addFormRow(centerPanel, gbc, row++, "Mobile Number:", mobileField);
        addFormRow(centerPanel, gbc, row++, "Gender:", genderComboBox);
        addFormRow(centerPanel, gbc, row++, "Marital Status:", maritalStatusComboBox);

        // Address Information Section
        addFormRow(centerPanel, gbc, row++, "Address:", addressField);
        addFormRow(centerPanel, gbc, row++, "City:", cityField);
        addFormRow(centerPanel, gbc, row++, "State:", stateField);
        addFormRow(centerPanel, gbc, row++, "PIN Code:", pincodeField);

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
            // Validate required fields
            if (firstNameField.getText().trim().isEmpty() ||
                lastNameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                mobileField.getText().trim().isEmpty()) {
                
                JOptionPane.showMessageDialog(SignupOne.this, 
                    "Please fill in all required fields", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!bankingService.isValidEmail(emailField.getText().trim())) {
                JOptionPane.showMessageDialog(SignupOne.this, 
                    "Please enter a valid email address", 
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Store data and move to next step
            dispose();
            new SignupTwo(bankingService, getFormData()).setVisible(true);
        }
    }

    private java.util.Map<String, String> getFormData() {
        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("firstName", firstNameField.getText().trim());
        data.put("lastName", lastNameField.getText().trim());
        data.put("fatherName", fatherNameField.getText().trim());
        data.put("dob", dobField.getText().trim());
        data.put("email", emailField.getText().trim());
        data.put("mobile", mobileField.getText().trim());
        data.put("gender", (String) genderComboBox.getSelectedItem());
        data.put("maritalStatus", (String) maritalStatusComboBox.getSelectedItem());
        data.put("address", addressField.getText().trim());
        data.put("city", cityField.getText().trim());
        data.put("state", stateField.getText().trim());
        data.put("pincode", pincodeField.getText().trim());
        return data;
    }

    private void backToLogin() {
        dispose();
        new LoginWindow(bankingService).setVisible(true);
    }
}












