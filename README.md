# Digital Banking Microservices System

A modern, scalable, and secure banking system built with Java, Spring Boot, and microservices architecture. Conversational banking backend with LLM intent extraction, idempotent transaction workflows, and Kafka-based async processing.

## 🏗️ Architecture Overview

### Core Services
- **Customer Service** (Port: 8081) - Manages customer registration and profile details
- **Account Service** (Port: 8082) - Handles account creation and idempotent debit/credit operations
- **Transaction Service** (Port: 8083) - Manages transactions, intent API, and Kafka event processing

### Infrastructure Services
- **Service Registry (Eureka)** (Port: 8761) - Service discovery
- **Config Server** (Port: 8888) - Centralized configuration
- **API Gateway** (Port: 8080) - Centralized routing and security

### Supporting Infrastructure
- **PostgreSQL** (Port: 5433 host / 5432 container) - Relational database for core services
- **Kafka** (Port: 9092) - Event-driven messaging
- **Zookeeper** (Port: 2181) - Kafka coordination
- **Prometheus** (Port: 9090) - Monitoring and metrics
- **Grafana** (Port: 3000) - Visualization dashboard

## 🚀 How to Run This Application

The code is ready to run. Use either **Option A (full Docker)** or **Option B (local services)**.

### Prerequisites
- **Docker and Docker Compose** (for infrastructure and/or full stack)
- **Java 21** and **Maven 3.8+** (for Option B: running services on your machine)

---

### Option A: Run Everything in Docker (easiest)

All services and infrastructure run in containers. No Java/Maven on host except for building.

1. **Open a terminal in the project root**
   ```bash
   cd Banking-System-microservices
   ```

2. **Build the Java services** (one-time; creates JARs for Docker)
   - **Windows (PowerShell):**
     ```powershell
     .\build-all.bat
     ```
   - **Linux / macOS:**
     ```bash
     chmod +x build-all.sh
     ./build-all.sh
     ```

3. **Start the stack**
   ```bash
   docker-compose up --build
   ```
   Wait until all containers are up (Postgres, Zookeeper, Kafka, then services). First run may take a few minutes.

4. **Verify**
   - **Customer Service:** http://localhost:8081/actuator/health  
   - **Account Service:** http://localhost:8082/actuator/health  
   - **Transaction Service:** http://localhost:8083/actuator/health  
   - **Swagger (Intent API):** http://localhost:8083/swagger-ui.html  

5. **Optional: run in background**
   ```bash
   docker-compose up -d --build
   ```

---

### Option B: Run Only Infrastructure in Docker, Services Locally

Use Docker for Postgres and Kafka; run the three Spring Boot apps from your IDE or terminal. Good for development.

1. **Start only Postgres, Zookeeper, and Kafka**
   ```bash
   cd Banking-System-microservices
   docker-compose up -d postgres zookeeper kafka
   ```
   Postgres is on **host port 5433** (container 5432). Kafka on **localhost:9092**.

2. **Run the three services** (each in its own terminal, from project root)
   - **Customer Service**
     ```bash
     cd customer-service
     mvn spring-boot:run
     ```
   - **Account Service**
     ```bash
     cd account-service
     mvn spring-boot:run
     ```
   - **Transaction Service**
     ```bash
     cd transaction-service
     mvn spring-boot:run
     ```

3. **Verify**
   - Customer: http://localhost:8081/actuator/health  
   - Account: http://localhost:8082/actuator/health  
   - Transaction: http://localhost:8083/actuator/health  
   - Intent API docs: http://localhost:8083/swagger-ui.html  

**Note:** Local `application.yml` already points to `localhost:5433` and `localhost:9092`, so no extra config is needed for Option B.

---

### Access Points (both options)

| What              | URL |
|-------------------|-----|
| Customer Service  | http://localhost:8081 |
| Account Service   | http://localhost:8082 |
| Transaction Service | http://localhost:8083 |
| Intent API (Swagger) | http://localhost:8083/swagger-ui.html |
| API Gateway (Option A only) | http://localhost:8080 |
| Service Registry (Option A only) | http://localhost:8761 |
| Prometheus       | http://localhost:9090 |
| Grafana          | http://localhost:3000 (admin/admin) |

## 📋 API Documentation

Each service provides Swagger UI documentation:
- Customer Service: http://localhost:8081/swagger-ui.html
- Account Service: http://localhost:8082/swagger-ui.html
- Transaction Service: http://localhost:8083/swagger-ui.html (includes Intent API)

## 🔧 Configuration

### Environment Variables
- Database credentials are set in docker-compose.yml
- Kafka configuration is handled automatically

### Service Discovery
All services register with Eureka automatically. The API Gateway routes requests based on service names.

## 🏦 Key Features

### Customer Management
- Customer registration and profile management
- KYC (Know Your Customer) compliance
- Customer status tracking

### Account Operations
- Multiple account types (Savings, Checking, Business)
- Balance management
- Account status tracking

### Transaction Processing
- Real-time transaction processing with Kafka
- Idempotent transaction creation and balance operations
- Intent API for LLM/conversational banking (BALANCE_INQUIRY, TRANSFER, DEPOSIT, WITHDRAWAL)
- Event-driven processing with retry handling

## 🔒 Security

- JWT-based authentication via API Gateway
- Role-based access control
- Secure communication between services
- Input validation and sanitization

## 📊 Monitoring & Observability

### Metrics
- Prometheus metrics for all services
- Custom business metrics
- Performance monitoring

### Logging
- Structured logging with correlation IDs (X-Correlation-ID)
- Log correlation across services and async flows

### Health Checks
- Actuator health endpoints
- Service health monitoring
- Database connectivity checks

## 🧪 Testing

### Unit Tests
Each service includes comprehensive unit tests.

### Integration Tests
Test the interaction between services.

### Load Testing
Use tools like Apache JMeter for load testing.

## 🚀 Deployment

### Docker Deployment
The system is containerized and ready for deployment.

### Kubernetes Deployment
Kubernetes manifests can be generated for production deployment.

### Cloud Deployment
Ready for deployment on AWS, Azure, or Google Cloud.

## 📈 Scaling

### Horizontal Scaling
- Services can be scaled independently
- Load balancing via API Gateway
- Database read replicas

### Performance Optimization
- Connection pooling
- Caching strategies
- Async processing

## 🔧 Development

### Adding New Services
1. Create service directory
2. Add pom.xml with dependencies
3. Create main application class
4. Add models, repositories, services, controllers
5. Add application.yml configuration
6. Add Dockerfile
7. Update docker-compose.yml

### Local Development (no Docker for services)

1. **Start infrastructure only** (PostgreSQL, Kafka):
   ```bash
   docker-compose up -d postgres zookeeper kafka
   ```
   - PostgreSQL: `localhost:5433` (host) → use in `application.yml` as `jdbc:postgresql://localhost:5433/<db>`
   - Kafka: `localhost:9092`

2. **Run services locally** (Eureka and Config Server disabled in default config):
   ```bash
   cd account-service && mvn spring-boot:run
   cd customer-service && mvn spring-boot:run
   cd transaction-service && mvn spring-boot:run
   ```
   - Account Service: http://localhost:8082  
   - Customer Service: http://localhost:8081  
   - Transaction Service: http://localhost:8083  

3. **Dependency vulnerability check** (optional):
   ```bash
   cd account-service
   mvn dependency-check:check -DskipDependencyCheck=false
   ```

---

### Conversational Banking & LLM Integration

- **Intent API** – LLM performs intent extraction only; all business rules, validation, and execution are enforced by backend services.
- **Structured, schema-validated APIs** for LLM integration: natural language requests are converted into deterministic banking actions.
- **POST /api/v1/intents/execute** (Transaction Service) – Supported intents: `BALANCE_INQUIRY`, `TRANSFER`, `DEPOSIT`, `WITHDRAWAL`. Request body is validated (e.g. `intent`, `idempotencyKey`, `payload` with account numbers, amount, customerId).

### Secure Transaction Workflows

- **Idempotent APIs** – Transaction create and balance operations accept `idempotencyKey` to prevent duplicate or inconsistent balance updates.
- **Server-side validation** – All amounts and account references validated; balance updates only via **debit/credit** (no raw balance PUT).
- **Account Service**: `POST /accounts/{accountNumber}/debit` and `POST /accounts/{accountNumber}/credit` with `idempotencyKey` in body.

### Asynchronous Processing & Reliability

- **Kafka** – Transaction creation publishes to `transaction-events`; consumer processes and applies debit/credit via Account Service with retry handling.
- **Producer**: idempotence and retries enabled; consumer processes events and updates transaction status (COMPLETED/FAILED).
- **Idempotent consumer** – Skips transactions already COMPLETED or FAILED.

### Observability

- **Correlation IDs** – `X-Correlation-ID` header propagated (or generated) and logged in MDC for end-to-end tracing across services and async flows.
- **Structured logging** – Logback pattern includes `[correlationId]`; same header returned in response.

## 📝 License

This project is for educational and demonstration purposes.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📞 Support

For questions and support, please create an issue in the repository. 