# MySQL Database Setup for Banking System

## Prerequisites

1. **Install MySQL Server**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Install MySQL Server 8.0 or higher
   - Remember your root password during installation

2. **Verify MySQL Installation**
   ```bash
   mysql --version
   ```

## Database Setup Instructions

### Step 1: Start MySQL Service
```bash
# Windows (if installed as service)
net start mysql

# Or start MySQL Workbench and connect to localhost:3306
```

### Step 2: Create Database and User (Optional)
```sql
-- Connect to MySQL as root
mysql -u root -p

-- Create database
CREATE DATABASE banking_system;

-- Create user (optional, you can use root)
CREATE USER 'banking_user'@'localhost' IDENTIFIED BY 'banking_password';
GRANT ALL PRIVILEGES ON banking_system.* TO 'banking_user'@'localhost';
FLUSH PRIVILEGES;

-- Exit MySQL
EXIT;
```

### Step 3: Update Database Credentials (if needed)
Edit `src/main/java/com/banking/dao/Conn.java`:
```java
private static final String DB_USER = "root";        // or "banking_user"
private static final String DB_PASSWORD = "your_password_here";
```

### Step 4: Test Database Connection
```bash
# Compile and run the application
javac -d . -cp . src/main/java/com/banking/model/*.java src/main/java/com/banking/dao/*.java src/main/java/com/banking/service/*.java src/main/java/com/banking/gui/*.java src/main/java/com/banking/*.java

java com.banking.BankingApplication
```

## Database Schema

The application will automatically create these tables:

### Accounts Table
```sql
CREATE TABLE accounts (
    account_number VARCHAR(50) PRIMARY KEY,
    account_holder_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Transactions Table
```sql
CREATE TABLE transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    balance_after DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);
```

## Troubleshooting

### Common Issues:

1. **"Access denied for user 'root'@'localhost'"**
   - Check your MySQL root password
   - Update password in Conn.java

2. **"Unknown database 'banking_system'"**
   - Create the database manually:
   ```sql
   CREATE DATABASE banking_system;
   ```

3. **"Connection refused"**
   - Make sure MySQL server is running
   - Check if port 3306 is open

4. **"ClassNotFoundException: com.mysql.cj.jdbc.Driver"**
   - Download MySQL Connector JAR
   - Add to classpath: `java -cp ".:mysql-connector-java-8.0.33.jar" com.banking.BankingApplication`

## Manual Database Creation (Alternative)

If automatic creation fails, run these SQL commands:

```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE banking_system;
USE banking_system;

-- Create accounts table
CREATE TABLE accounts (
    account_number VARCHAR(50) PRIMARY KEY,
    account_holder_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create transactions table
CREATE TABLE transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    balance_after DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

-- Exit MySQL
EXIT;
```

## Verification

After setup, you should see:
- "MySQL database connected successfully!" in console
- "Database tables initialized successfully!" in console
- Application runs without database errors

## Fallback to File Storage

If MySQL setup fails, the application will show warnings but continue to work with file-based storage in the `data/` directory.
