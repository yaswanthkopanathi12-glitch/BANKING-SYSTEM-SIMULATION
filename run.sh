#!/bin/bash

echo "Starting Banking Application..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Java is not installed. Please install Java and try again."
    exit 1
fi

# Check if MySQL is running
if ! nc -z localhost 3306; then
    echo "MySQL is not running. Please start MySQL server and try again."
    exit 1
fi

# Build the project
echo "Building project..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed. Please check the errors above."
    exit 1
fi

# Run the application
echo "Starting application..."
java -jar target/banking-system-1.0.0.jar
