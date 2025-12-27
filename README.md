# Digital Banking Microservices System

A modern, scalable, and secure banking system built with Java, Spring Boot, and microservices architecture. This system demonstrates real-world banking functionalities while incorporating innovative features such as fraud detection and dynamic credit scoring.

## 🏗️ Architecture Overview

### Core Services
- **Customer Service** (Port: 8081) - Manages customer registration and profile details
- **Account Service** (Port: 8082) - Handles account creation and balance operations
- **Transaction Service** (Port: 8083) - Manages all transaction-related activities
- **Loan Service** (Port: 8084) - Handles loan applications and management
- **Fraud Detection Service** (Port: 8085) - Real-time fraud detection using ML
- **Credit Scoring Service** (Port: 8086) - Dynamic credit scoring for customers
- **Notification Service** (Port: 8087) - Sends notifications (email, SMS, push)

### Infrastructure Services
- **Service Registry (Eureka)** (Port: 8761) - Service discovery
- **Config Server** (Port: 8888) - Centralized configuration
- **API Gateway** (Port: 8080) - Centralized routing and security

### Supporting Infrastructure
- **PostgreSQL** (Port: 5432) - Relational database for core services
- **MongoDB** (Port: 27017) - NoSQL database for logs and analytics
- **Kafka** (Port: 9092) - Event-driven messaging
- **Zookeeper** (Port: 2181) - Kafka coordination
- **Prometheus** (Port: 9090) - Monitoring and metrics
- **Grafana** (Port: 3000) - Visualization dashboard
- **Elasticsearch** (Port: 9200) - Log storage and search
- **Logstash** (Port: 5044) - Log processing
- **Kibana** (Port: 5601) - Log visualization

## 🚀 Quick Start

### Prerequisites
- Docker and Docker Compose
- Java 21
- Maven 3.8+

### Running the System

1. **Clone and Navigate**
   ```bash
   cd microservices
   ```

2. **Build All Services**
   ```bash
   # Build all services
   ./build-all.sh
   ```

3. **Start the System**
   ```bash
   docker-compose up --build
   ```

4. **Access Services**
   - API Gateway: http://localhost:8080
   - Service Registry: http://localhost:8761
   - Customer Service: http://localhost:8081
   - Account Service: http://localhost:8082
   - Transaction Service: http://localhost:8083
   - Loan Service: http://localhost:8084
   - Fraud Detection: http://localhost:8085
   - Credit Scoring: http://localhost:8086
   - Notification Service: http://localhost:8087

### Monitoring & Logging
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin)
- **Kibana**: http://localhost:5601

## 📋 API Documentation

Each service provides Swagger UI documentation:
- Customer Service: http://localhost:8081/swagger-ui.html
- Account Service: http://localhost:8082/swagger-ui.html
- Transaction Service: http://localhost:8083/swagger-ui.html
- Loan Service: http://localhost:8084/swagger-ui.html
- Fraud Detection: http://localhost:8085/swagger-ui.html
- Credit Scoring: http://localhost:8086/swagger-ui.html
- Notification Service: http://localhost:8087/swagger-ui.html

## 🔧 Configuration

### Environment Variables
- Database credentials are set in docker-compose.yml
- Kafka configuration is handled automatically
- Email settings for notifications can be configured in notification-service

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
- Real-time transaction processing
- Multiple transaction types
- Transaction history and reporting
- Event-driven architecture with Kafka

### Fraud Detection
- Real-time transaction monitoring
- Machine learning-based fraud detection
- Suspicious activity alerts

### Credit Scoring
- Dynamic credit score calculation
- Transaction pattern analysis
- Creditworthiness assessment

### Notifications
- Email notifications
- Transaction alerts
- Fraud alerts
- System notifications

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
- Centralized logging with ELK Stack
- Structured logging
- Log correlation across services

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

### Local Development
```bash
# Run individual service
cd customer-service
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring.profiles.active=local
```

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