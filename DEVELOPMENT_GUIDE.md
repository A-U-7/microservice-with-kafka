# Development Guide

This guide provides information for developers working with the microservices project.

## Project Setup

### Prerequisites

- Java 21 (or higher)
- Maven 3.9+
- Docker & Docker Compose
- Git
- IDE: IntelliJ IDEA, Eclipse, or VS Code

### Initial Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/A-U-7/microservice-with-kafka.git
   cd microservice-with-kafka
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Start Kafka and related services:**
   ```bash
   docker-compose up -d kafka zookeeper kafka-ui
   ```

4. **Run services locally:**
   ```bash
   # Terminal 1 - Order Service
   cd order-service
   mvn spring-boot:run
   
   # Terminal 2 - Payment Service
   cd payment-service
   mvn spring-boot:run
   ```

## Project Structure Overview

### Parent Module (pom.xml)
- Contains dependency management
- Defines Spring Boot and Spring Cloud versions
- Configures Maven plugins

### Order Service
```
order-service/
├── src/main/java/com/microservice/orderservice/
│   ├── OrderServiceApplication.java (Main class)
│   ├── entity/ (JPA entities)
│   ├── repository/ (Data access layer)
│   ├── dto/ (Data Transfer Objects)
│   ├── controller/ (REST API endpoints)
│   ├── service/ (Business logic)
│   ├── exception/ (Exception handling)
│   ├── utils/ (Utility classes)
│   └── config/ (Spring configuration)
├── src/main/resources/
│   └── application.yml (Properties)
└── pom.xml
```

### Payment Service
Same structure as Order Service

## Development Workflow

### Adding a New Feature

1. **Create a feature branch:**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make changes following the layered architecture:**
   - Entity (if database schema changes)
   - Repository (if new queries needed)
   - DTO (if new API contract)
   - Service (business logic)
   - Controller (REST endpoint)
   - Exception (error handling)

3. **Test your changes:**
   ```bash
   mvn clean test -pl order-service
   ```

4. **Commit and push:**
   ```bash
   git add .
   git commit -m "feat: description of feature"
   git push origin feature/your-feature-name
   ```

5. **Create a Pull Request**

### Code Conventions

#### Naming Conventions
- **Classes**: PascalCase (e.g., `OrderService`)
- **Methods**: camelCase (e.g., `createOrder()`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `MAX_RETRIES`)
- **Variables**: camelCase (e.g., `orderNumber`)

#### File Structure
- One public class per file
- Classes organized by layer (entity, repository, etc.)
- Imports organized and optimized

#### Code Style
- Use Lombok to reduce boilerplate
- Add logging with `@Slf4j` annotation
- Use meaningful variable names
- Keep methods focused and small

### Adding Business Logic

Example: Adding a new feature to Order Service

```java
// 1. Extend Entity if needed
@Entity
public class Order {
    // New field
    @Column(name = "discount_amount")
    private BigDecimal discountAmount;
}

// 2. Add Repository method if needed
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByDiscountAmountGreaterThan(BigDecimal amount);
}

// 3. Create DTO
@Data
@Builder
public class OrderWithDiscountDTO {
    private Long id;
    private BigDecimal discountAmount;
}

// 4. Add Service method
@Service
@Transactional
public class OrderService {
    public List<OrderWithDiscountDTO> findDiscountedOrders(BigDecimal minDiscount) {
        // Business logic
    }
}

// 5. Add Controller endpoint
@RestController
public class OrderController {
    @GetMapping("/discounted")
    public ResponseEntity<List<OrderWithDiscountDTO>> getDiscountedOrders() {
        // API endpoint
    }
}
```

## Kafka Integration

### Publishing Events

```java
// In Service class
@Service
public class OrderService {
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    public void createOrder(CreateOrderRequest request) {
        Order order = // create order
        
        // Publish Kafka event
        OrderEvent event = OrderMapper.toOrderEvent(order, "ORDER_CREATED");
        kafkaProducerService.sendOrderCreatedEvent(event);
    }
}
```

### Consuming Events

```java
// In Consumer Service
@Service
public class KafkaConsumerService {
    @KafkaListener(topics = "order-created", groupId = "payment-service-group")
    public void handleOrderCreated(String message) {
        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
        // Handle event
    }
}
```

### Creating New Kafka Topics

Topics are auto-created, but you can also create them manually:

```bash
docker-compose exec kafka kafka-topics --create \
  --topic new-topic \
  --bootstrap-server kafka:9092 \
  --partitions 1 \
  --replication-factor 1
```

## Database Management

### H2 Console

Access:
- Order Service: http://localhost:8080/h2-console
- Payment Service: http://localhost:8081/h2-console

Credentials: `sa` / (empty password)

### Writing Database Queries

```java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Simple query
    Optional<Order> findByOrderNumber(String orderNumber);
    
    // Complex query using @Query
    @Query("SELECT o FROM Order o WHERE o.status = ?1 AND o.totalAmount > ?2")
    List<Order> findOrdersByStatusAndAmount(OrderStatus status, BigDecimal amount);
}
```

### Hibernate DDL Auto

Set in `application.yml`:
- `update`: Auto-update schema (development)
- `create-drop`: Drop and recreate (testing)
- `validate`: Validate only (production)

## Testing

### Unit Testing

```java
@Test
public void testCreateOrder() {
    // Arrange
    CreateOrderRequest request = CreateOrderRequest.builder()
        .customerId(1L)
        .totalAmount(new BigDecimal("100.00"))
        .build();
    
    // Act
    OrderResponse response = orderService.createOrder(request);
    
    // Assert
    assertNotNull(response.getId());
    assertEquals("PENDING", response.getStatus());
}
```

### Integration Testing

```java
@SpringBootTest
@AutoConfigureMockMvc
public class OrderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testCreateOrderEndpoint() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{...}"))
            .andExpect(status().isCreated());
    }
}
```

### Running Tests

```bash
# All tests
mvn clean test

# Specific module
mvn clean test -pl order-service

# Specific class
mvn clean test -pl order-service -Dtest=OrderServiceTest

# Skip tests
mvn clean package -DskipTests
```

## Debugging

### Enable Debug Mode

```bash
# Terminal - Order Service
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar target/order-service-1.0.0.jar
```

Then in IDE, set up remote debugging on port 5005.

### Logging Levels

In `application.yml`:
```yaml
logging:
  level:
    com.microservice: DEBUG
    org.springframework.kafka: INFO
```

### View Logs

```bash
# Order Service logs
docker-compose logs -f order-service

# Payment Service logs
docker-compose logs -f payment-service

# All services
docker-compose logs -f
```

## Performance Tips

1. **Connection Pooling**
   ```yaml
   spring.datasource.hikari.maximum-pool-size: 10
   ```

2. **Kafka Batching**
   ```yaml
   spring.kafka.producer.batch-size: 16384
   spring.kafka.producer.linger-ms: 10
   ```

3. **Database Indexing**
   ```java
   @Column(name = "order_number")
   @Index(name = "idx_order_number")
   private String orderNumber;
   ```

## Common Issues & Solutions

### Issue: Kafka Connection Refused

**Solution:**
```bash
# Check Kafka is running
docker-compose ps

# Restart Kafka
docker-compose restart kafka
```

### Issue: H2 Database Lock

**Solution:**
```bash
# Restart the service
docker-compose restart order-service
```

### Issue: Port Already in Use

**Solution:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>
```

### Issue: Maven Build Fails

**Solution:**
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests temporarily
mvn clean install -DskipTests
```

## IDE Setup

### IntelliJ IDEA

1. File → Open → Select project root
2. Configure SDK: Java 21
3. Mark directories:
   - `order-service/src/main/java` → Sources
   - `payment-service/src/main/java` → Sources
4. Install Plugins:
   - Lombok
   - Spring Boot Assistant
   - Kafka

### VS Code

1. Install Extensions:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - Lombok Annotations Support

2. Create `.vscode/launch.json`:
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "name": "Order Service",
      "type": "java",
      "name": "Spring Boot App",
      "request": "launch",
      "cwd": "${workspaceFolder}/order-service",
      "mainClass": "com.microservice.orderservice.OrderServiceApplication"
    }
  ]
}
```

## Useful Maven Commands

```bash
# Build
mvn clean install

# Build specific module
mvn clean install -pl order-service

# Skip tests
mvn clean install -DskipTests

# Run specific goal
mvn spring-boot:run -pl order-service

# Check dependencies
mvn dependency:tree

# Find unused dependencies
mvn dependency:analyze
```

## Git Workflow

### Branch Naming
- `feature/feature-name`
- `bugfix/bug-name`
- `hotfix/hotfix-name`
- `docs/documentation-name`

### Commit Messages
```
feat: add new feature
fix: resolve issue
docs: update documentation
test: add unit tests
refactor: improve code structure
```

## Environment Files

Create `.env` for local development (not committed):
```
KAFKA_BROKER=kafka:9092
ORDER_SERVICE_PORT=8080
PAYMENT_SERVICE_PORT=8081
DB_URL=jdbc:h2:mem:orderdb
```

## Support & Resources

- **Spring Boot Documentation**: https://spring.io/projects/spring-boot
- **Spring Kafka**: https://spring.io/projects/spring-kafka
- **Kafka Documentation**: https://kafka.apache.org/documentation/
- **Maven Documentation**: https://maven.apache.org/

---

Happy Coding! 🚀
