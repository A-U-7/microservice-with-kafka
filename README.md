# Microservices with Kafka Integration

A professional, industry-standard microservices architecture built with Spring Boot 3, Java 21, and Apache Kafka. This project demonstrates two microservices (Order Service and Payment Service) that interact with each other through Kafka event streaming.

## Project Overview

### Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Microservices Architecture                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌──────────────────────┐         ┌──────────────────────────┐  │
│  │   Order Service      │         │   Payment Service        │  │
│  ├──────────────────────┤         ├──────────────────────────┤  │
│  │ - Create Orders      │         │ - Process Payments       │  │
│  │ - Update Status      │         │ - Track Transactions     │  │
│  │ - H2 Database        │◄─────────│ - H2 Database            │  │
│  │ Port: 8080           │         │ Port: 8081               │  │
│  └──────────────────────┘         └──────────────────────────┘  │
│           │                                 │                    │
│           │        Kafka Topics             │                    │
│           ├─────────────────────────────────┤                    │
│           │                                 │                    │
│    • order-created                  • payment-initiated         │
│    • order-updated                  • payment-completed         │
│    • payment-initiated              • payment-failed            │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              Apache Kafka (Port: 9092)                    │  │
│  │              Zookeeper (Port: 2181)                       │  │
│  │              Kafka UI (Port: 8888)                        │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

## Technologies Used

- **Java 21**: Latest LTS version for modern Java features
- **Spring Boot 3.2.0**: Latest Spring Boot with virtual threads support
- **Spring Data JPA**: Object-relational mapping
- **Spring Kafka**: Event streaming integration
- **H2 Database**: In-memory database for demo (can be replaced with PostgreSQL)
- **Apache Kafka**: Distributed event streaming platform
- **Lombok**: Reduce boilerplate code
- **Maven**: Build automation tool
- **Docker & Docker Compose**: Containerization
- **Zookeeper**: Kafka cluster coordination
- **Kafka UI**: Web-based Kafka management tool

## Prerequisites

- **Java 21** or higher
- **Maven 3.9+**
- **Docker & Docker Compose** (for running with containers)
- **Git**

## Project Structure

### Order Service (Port: 8080)
- Entity, Repository, DTO, Controller, Service layers
- Kafka Producer integration
- Exception handling

### Payment Service (Port: 8081)
- Entity, Repository, DTO, Controller, Service layers
- Kafka Consumer & Producer integration
- Transaction processing

## Getting Started

### Build the Project

```bash
mvn clean install
```

### Run with Docker Compose

```bash
docker-compose up -d
```

Services will be running on:
- Order Service: http://localhost:8080
- Payment Service: http://localhost:8081
- Kafka UI: http://localhost:8888

### Run Individual Services (Local Development)

```bash
# Terminal 1 - Kafka and Zookeeper
docker-compose up -d kafka zookeeper

# Terminal 2 - Order Service
cd order-service
mvn spring-boot:run

# Terminal 3 - Payment Service
cd payment-service
mvn spring-boot:run
```

## API Endpoints

### Order Service (Port: 8080)

```http
# Create Order
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "totalAmount": 500.00,
  "orderNumber": "ORD-12345"
}

# Get Order by ID
GET /api/v1/orders/{id}

# Get Orders by Customer
GET /api/v1/orders/customer/{customerId}

# Update Order Status
PUT /api/v1/orders/{id}/status?status=CONFIRMED

# Initiate Payment
POST /api/v1/orders/{id}/initiate-payment

# Delete Order
DELETE /api/v1/orders/{id}
```

### Payment Service (Port: 8081)

```http
# Process Payment
POST /api/v1/payments
Content-Type: application/json

{
  "orderId": 1,
  "orderNumber": "ORD-12345",
  "amount": 500.00,
  "paymentMethod": "CREDIT_CARD"
}

# Get Payment by ID
GET /api/v1/payments/{id}

# Get Payment by Order ID
GET /api/v1/payments/order/{orderId}

# Update Payment Status
PUT /api/v1/payments/{id}/status?status=SUCCESS

# Delete Payment
DELETE /api/v1/payments/{id}
```

## Kafka Topics

1. **order-created**: Published when a new order is created
2. **order-updated**: Published when an order status is updated
3. **payment-initiated**: Published to initiate payment processing
4. **payment-completed**: Published when payment succeeds
5. **payment-failed**: Published when payment fails

## Database

### Use H2 Console

- Order Service: http://localhost:8080/h2-console
- Payment Service: http://localhost:8081/h2-console
- Credentials: Username: `sa`, Password: empty

## Monitoring

### Kafka UI
Access at: http://localhost:8888

Features:
- View all topics and partitions
- Monitor consumer groups
- View messages in real-time

## Package Structure

Both microservices follow the same professional structure:

```
src/main/java/com/microservice/{service}/
├── entity/
├── repository/
├── dto/
├── controller/
├── service/
├── exception/
├── utils/
└── config/
```

## Key Features

✅ Two interacting microservices
✅ Kafka event streaming
✅ RESTful APIs
✅ JPA with H2 Database
✅ Spring Data repositories
✅ Global exception handling
✅ Lombok for clean code
✅ Comprehensive logging
✅ Docker & Docker Compose setup
✅ Professional project structure
✅ Java 21

## Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

## Future Enhancements

- [ ] API Gateway (Spring Cloud Gateway)
- [ ] Service Discovery (Eureka)
- [ ] Distributed Tracing (Sleuth + Zipkin)
- [ ] Metrics Collection (Micrometer)
- [ ] Spring Security & OAuth2
- [ ] Circuit Breaker (Resilience4j)
- [ ] Contract Testing (Pact)



## Author

A-U-7

---

**Happy Coding! 🚀**