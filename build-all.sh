#!/bin/bash

echo "Building all microservices..."

# Build Service Registry
echo "Building Service Registry..."
cd service-registry
mvn clean package -DskipTests
cd ..

# Build Config Server
echo "Building Config Server..."
cd config-server
mvn clean package -DskipTests
cd ..

# Build API Gateway
echo "Building API Gateway..."
cd api-gateway
mvn clean package -DskipTests
cd ..

# Build Customer Service
echo "Building Customer Service..."
cd customer-service
mvn clean package -DskipTests
cd ..

# Build Account Service
echo "Building Account Service..."
cd account-service
mvn clean package -DskipTests
cd ..

# Build Transaction Service
echo "Building Transaction Service..."
cd transaction-service
mvn clean package -DskipTests
cd ..

echo "All services built successfully!"
echo "You can now run: docker-compose up --build" 