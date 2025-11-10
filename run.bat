@echo off
echo Banking System - Starting Application...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or higher and try again
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher and try again
    pause
    exit /b 1
)

echo Building the project...
call mvn clean compile
if %errorlevel% neq 0 (
    echo Error: Failed to compile the project
    pause
    exit /b 1
)

echo.
echo Starting Banking System...
echo.
call mvn exec:java -Dexec.mainClass="com.banking.BankingApplication"

pause




