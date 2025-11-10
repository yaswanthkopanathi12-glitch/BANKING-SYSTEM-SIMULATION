package com.banking.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database connection class for banking system
 * Provides MySQL database connectivity
 */
public class Conn {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/banking_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    private static Connection connection = null;
    
    /**
     * Get database connection
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("MySQL database connected successfully!");
            }
        } catch (Exception e) {
            System.err.println("Database connection error: " + e.getMessage());
            System.err.println("Make sure MySQL server is running and database 'banking_system' exists");
            return null;
        }
        return connection;
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        Connection conn = getConnection();
        return conn != null;
    }
    
    /**
     * Initialize database tables
     */
    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
            if (conn == null) {
                System.err.println("Cannot initialize database - no connection");
                return;
            }
            
            Statement stmt = conn.createStatement();
            
            // Create accounts table
            String createAccountsTable = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number VARCHAR(50) PRIMARY KEY,
                    account_holder_name VARCHAR(100) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    balance DECIMAL(15,2) DEFAULT 0.00,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;
            
            // Create transactions table
            String createTransactionsTable = """
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id VARCHAR(50) PRIMARY KEY,
                    account_number VARCHAR(50) NOT NULL,
                    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
                    amount DECIMAL(15,2) NOT NULL,
                    description TEXT,
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    balance_after DECIMAL(15,2) NOT NULL,
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
                )
                """;
            
            stmt.executeUpdate(createAccountsTable);
            stmt.executeUpdate(createTransactionsTable);
            
            System.out.println("Database tables initialized successfully!");
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    /**
     * Check if database exists, create if not
     */
    public static void createDatabaseIfNotExists() {
        try {
            // Connect to MySQL server (without specific database)
            String serverUrl = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            Connection serverConn = DriverManager.getConnection(serverUrl, DB_USER, DB_PASSWORD);
            
            Statement stmt = serverConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS banking_system");
            System.out.println("Database 'banking_system' created/verified successfully!");
            
            stmt.close();
            serverConn.close();
            
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
        }
    }
}
