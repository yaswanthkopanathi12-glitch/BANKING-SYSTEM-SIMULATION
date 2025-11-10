# Banking System Project Structure

This document provides a detailed overview of the Banking System project structure and architecture.

## Project Overview

The Banking System is a desktop application built with:
- **70% Java Backend**: Core business logic, data persistence, and service layer
- **30% Java Swing Frontend**: User interface and interaction handling

## Directory Structure

```
banking-system/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── banking/
│   │               ├── BankingApplication.java    # Main entry point
│   │               ├── dao/
│   │               │   └── AccountDAO.java       # Data Access Layer
│   │               ├── gui/
│   │               │   ├── DashboardWindow.java  # Main dashboard
│   │               │   ├── LoginWindow.java      # Authentication
│   │               │   └── RegisterWindow.java  # Account creation
│   │               ├── model/
│   │               │   ├── Account.java          # Account entity
│   │               │   ├── Transaction.java      # Transaction entity
│   │               │   └── TransactionType.java  # Transaction enum
│   │               └── service/
│   │                   └── BankingService.java   # Business logic
│   └── test/
│       └── java/
│           └── com/
│               └── banking/
│                   └── service/
│                       └── BankingServiceTest.java # Unit tests
├── data/                                          # Runtime data directory
│   ├── accounts.json                             # Account storage
│   └── transactions.json                         # Transaction storage
├── pom.xml                                       # Maven configuration
├── README.md                                     # Project documentation
├── run.bat                                       # Windows run script
├── run.sh                                        # Unix/Linux run script
└── PROJECT_STRUCTURE.md                         # This file
```

## Architecture Layers

### 1. Model Layer (Backend - ~15%)
**Location**: `src/main/java/com/banking/model/`

- **Account.java**: Core account entity with user information and balance
- **Transaction.java**: Transaction records with type, amount, and timestamp
- **TransactionType.java**: Enumeration for transaction types (DEPOSIT, WITHDRAWAL, TRANSFER)

### 2. Data Access Layer (Backend - ~20%)
**Location**: `src/main/java/com/banking/dao/`

- **AccountDAO.java**: Handles all data persistence operations
  - JSON file-based storage
  - CRUD operations for accounts and transactions
  - Data serialization/deserialization

### 3. Service Layer (Backend - ~35%)
**Location**: `src/main/java/com/banking/service/`

- **BankingService.java**: Core business logic
  - Account creation and authentication
  - Deposit and withdrawal operations
  - Balance inquiry and transaction history
  - Input validation and error handling

### 4. GUI Layer (Frontend - ~30%)
**Location**: `src/main/java/com/banking/gui/`

- **LoginWindow.java**: User authentication interface
- **RegisterWindow.java**: Account creation interface
- **DashboardWindow.java**: Main banking operations interface

### 5. Application Layer
**Location**: `src/main/java/com/banking/`

- **BankingApplication.java**: Main application entry point and initialization

## Key Features Implementation

### Account Management
- **Create Account**: Full name, email, password validation
- **Login**: Email/password authentication
- **Account Information**: Real-time balance display

### Banking Operations
- **Deposit**: Add funds with transaction tracking
- **Withdraw**: Remove funds with balance validation
- **Balance Inquiry**: Current account balance
- **Transaction History**: Complete transaction log

### Data Persistence
- **File-based Storage**: JSON format for accounts and transactions
- **Automatic Saving**: Data persisted after each operation
- **Data Integrity**: Validation and error handling

### User Interface
- **Modern Swing GUI**: Professional desktop interface
- **Intuitive Navigation**: Easy window transitions
- **Real-time Updates**: Balance and history refresh
- **Error Handling**: User-friendly error messages

## Technology Stack Details

### Backend Technologies (70%)
- **Java 11**: Core language features and APIs
- **Jackson**: JSON serialization for data persistence
- **Maven**: Dependency management and build automation
- **JUnit 5**: Unit testing framework

### Frontend Technologies (30%)
- **Java Swing**: Desktop GUI framework
- **GridBagLayout**: Advanced layout management
- **JTable**: Transaction history display
- **Event Handling**: User interaction management

## Build and Run Instructions

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

### Build Commands
```bash
# Compile the project
mvn clean compile

# Run tests
mvn test

# Create executable JAR
mvn clean package

# Run application
mvn exec:java -Dexec.mainClass="com.banking.BankingApplication"
```

### Quick Start Scripts
- **Windows**: `run.bat`
- **Unix/Linux**: `run.sh`

## Data Flow

1. **User Input** → GUI Layer
2. **Validation** → Service Layer
3. **Business Logic** → Service Layer
4. **Data Persistence** → DAO Layer
5. **Response** → GUI Layer
6. **Display Update** → User Interface

## Security Considerations

- Password validation (minimum 6 characters)
- Email format validation
- Insufficient funds protection
- Input sanitization
- Error message security (no sensitive data exposure)

## Future Enhancement Areas

- Database integration (MySQL/PostgreSQL)
- Enhanced security (encryption, hashing)
- Multi-currency support
- Account-to-account transfers
- Interest calculations
- Statement generation
- Web-based interface
- Mobile application

## Testing Strategy

- **Unit Tests**: Service layer business logic
- **Integration Tests**: DAO layer data operations
- **GUI Tests**: User interface functionality
- **Validation Tests**: Input validation and error handling

This architecture provides a solid foundation for a banking system with clear separation of concerns, maintainable code structure, and extensible design patterns.

