@echo off
echo Setting up MySQL database for Banking Application...

REM Create database and tables
echo Creating database and tables...
mysql -u root < src/main/resources/db/init.sql

IF %ERRORLEVEL% NEQ 0 (
    echo Failed to create database. Please check:
    echo 1. MySQL is installed and running
    echo 2. You have access to MySQL with root user
    echo 3. Run the following commands in MySQL:
    echo    CREATE DATABASE banking_system;
    echo    USE banking_system;
    echo    GRANT ALL PRIVILEGES ON banking_system.* TO 'root'@'localhost';
    echo    FLUSH PRIVILEGES;
    exit /b 1
)

echo Database setup completed successfully!
echo.
echo You can now run the application using:
echo java -cp "target/classes;lib/mysql-connector-j-8.0.33.jar" com.banking.BankingApplication