@echo off
echo Building all microservices...

REM Build Service Registry
echo Building Service Registry...
cd service-registry
call mvn clean package -DskipTests
cd ..

REM Build Config Server
echo Building Config Server...
cd config-server
call mvn clean package -DskipTests
cd ..

REM Build API Gateway
echo Building API Gateway...
cd api-gateway
call mvn clean package -DskipTests
cd ..

REM Build Customer Service
echo Building Customer Service...
cd customer-service
call mvn clean package -DskipTests
cd ..

REM Build Account Service
echo Building Account Service...
cd account-service
call mvn clean package -DskipTests
cd ..

REM Build Transaction Service
echo Building Transaction Service...
cd transaction-service
call mvn clean package -DskipTests
cd ..

echo All services built successfully!
echo You can now run: docker-compose up --build
pause 