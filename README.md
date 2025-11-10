# Banking Application

A comprehensive banking system with Java Swing GUI and MySQL database backend.

## Features

- User account creation and management
- Secure login system
- Balance enquiry
- Deposit and withdrawal operations
- Transaction history
- Mini statement generation
- Fast cash options
- PIN change functionality

## Prerequisites

- Java 21 or higher
- MySQL 8.0 or higher
- Maven 3.8 or higher

## Quick Start

1. **Setup MySQL Database:**
   ```bash
   mysql -u root -p < src/main/resources/db/init.sql
   ```

2. **Configure Database Connection:**
   - Edit `src/main/java/com/banking/dao/Conn.java`
   - Update DB_USER and DB_PASSWORD

3. **Build the Project:**
   ```bash
   mvn clean package
   ```

4. **Run the Application:**
   ```bash
   java -jar target/banking-system-1.0.0.jar
   ```

   Or use the provided scripts:
   - Windows: `run.bat`
   - Linux/Mac: `./run.sh`

## Project Structure

```
com.banking
├── BankingApplication.java    # Main application entry point
├── dao                       # Data Access Objects
│   ├── AccountDAO.java       # Account data operations interface
│   ├── Conn.java            # Database connection management
│   └── MySQLAccountDAO.java  # MySQL implementation of AccountDAO
├── gui                      # Swing GUI components
│   ├── BalanceEnquiry.java
│   ├── DashboardWindow.java
│   ├── FastCash.java
│   ├── LoginWindow.java
│   ├── MiniStatement.java
│   ├── PinChange.java
│   └── Transactions.java
├── model                    # Data models
│   ├── Account.java
│   ├── Transaction.java
│   └── TransactionType.java
└── service                  # Business logic
    └── BankingService.java
```

## Configuration

### Database
- Default URL: `jdbc:mysql://localhost:3306/banking_system`
- Default User: `root`
- Default Password: `password`

To change these settings, edit `src/main/java/com/banking/dao/Conn.java`

### Logging
- Configuration: `src/main/resources/logging.properties`
- Log files are created in the application directory

## Testing

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=DatabaseTest
```

## Security Features

- Password hashing for secure storage
- Prepared statements to prevent SQL injection
- Input validation and sanitization
- Session management
- Connection pooling for database security

## Known Issues

1. Session timeout not implemented
2. No password complexity requirements
3. No multi-factor authentication

## Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contact

For support or queries, please contact: your.email@example.com
