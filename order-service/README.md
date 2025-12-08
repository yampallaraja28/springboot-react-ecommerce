# Order Service

Spring Boot microservice for order and cart management with Kafka event publishing and comprehensive testing.

## Spring Boot Features Implemented

### 1. **Spring Boot Core**

#### Application Configuration
- **Spring Boot 3.1.5** with Java 17
- **Auto-configuration** for rapid development
- **Externalized Configuration** via `application.yml`
- **Profile-based Configuration** (default, docker profiles)
- **Environment-specific Properties**

#### Dependency Injection
- **Constructor Injection** for immutability
- **Component Scanning** with `@Service`, `@Repository`
- **Bean Lifecycle Management**
- **Qualifier Annotations** for multiple implementations

### 2. **Spring Data JPA**

#### Repository Pattern
- **JpaRepository** for CRUD operations
- **Custom Query Methods** with derived queries
- **@Query Annotations** for complex queries
- **Pagination & Sorting** support
- **Entity Relationships** (One-to-Many)

#### Entity Management
- **JPA Entities** with proper annotations
- **Cascade Operations** for cart items and order items
- **Orphan Removal** for child entities
- **Auditing** with timestamps
- **UUID Generation** for IDs

### 3. **Spring Kafka**

#### Event-Driven Architecture
- **KafkaTemplate** for message publishing
- **@KafkaListener** for message consumption
- **Topic Configuration** with auto-creation
- **Message Serialization** (JSON)
- **Error Handling** for failed messages

#### Event Publishing
- **Order Created Events** - Published when order is placed
- **Order Updated Events** - Published on status changes
- **Asynchronous Processing** for non-blocking operations

#### Event Consumption
- **Payment Success Events** - Update order status to PAID
- **Payment Failure Events** - Update order status to FAILED
- **Idempotent Processing** to handle duplicates

### 4. **Spring Web MVC**

#### REST API Design
- **@RestController** for RESTful endpoints
- **Request Mapping** with proper HTTP methods
- **Path Variables** and **Request Parameters**
- **Request Body Validation** with `@Valid`
- **Response Entity** for flexible responses

#### Exception Handling
- **@ControllerAdvice** for global error handling
- **Custom Exceptions** for business logic
- **Standardized Error Responses**
- **HTTP Status Code Mapping**

### 5. **Transaction Management**

#### Declarative Transactions
- **@Transactional** on service methods
- **Transaction Propagation** for nested calls
- **Rollback Rules** for exception handling
- **Read-Only Transactions** for queries

### 6. **Testing Framework**

#### Unit Testing
- **JUnit 5** with **Mockito**
- **@MockBean** for Spring context
- **Service Layer Testing**
- **Repository Testing**

#### Property-Based Testing
- **jqwik** for property-based tests
- **Custom Arbitraries** for domain objects
- **100+ iterations** per property
- **Correctness Properties** validation

#### Integration Testing
- **@SpringBootTest** for full context
- **TestContainers** for PostgreSQL and Kafka
- **Embedded Kafka** for messaging tests
- **REST API Testing** with MockMvc

## Architecture & Design Patterns

### Layered Architecture
```
Controller Layer (REST API)
    ↓
Service Layer (Business Logic + Kafka Publishing)
    ↓
Repository Layer (Data Access)
    ↓
Database (PostgreSQL)

Event Consumer (Kafka Listener)
    ↓
Service Layer (Order Status Updates)
```

### Design Patterns
- **Repository Pattern** - Data access abstraction
- **DTO Pattern** - Data transfer objects
- **Mapper Pattern** - Entity-DTO conversion
- **Event-Driven Pattern** - Kafka messaging
- **Saga Pattern** - Distributed transaction coordination

## API Endpoints

### Cart Management
```
GET    /api/cart/{customerId}              # Get customer cart
POST   /api/cart/{customerId}/items        # Add item to cart
PUT    /api/cart/{customerId}/items/{id}   # Update cart item quantity
DELETE /api/cart/{customerId}/items/{id}   # Remove item from cart
```

### Order Management
```
POST   /api/orders                         # Create order from cart
GET    /api/orders/{customerId}            # Get customer order history
GET    /api/orders/{orderId}               # Get order details
```

## Data Model

### Order Entity
```java
@Entity
@Table(name = "orders")
public class Order {
    @Id
    private String id;
    
    @NotBlank
    private String customerId;
    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;
    
    @Positive
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    private OrderStatus status;  // PENDING, PAID, FAILED, CANCELLED
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### Cart Entity
```java
@Entity
@Table(name = "carts")
public class Cart {
    @Id
    private String id;
    
    @NotBlank
    private String customerId;
    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

## Kafka Events

### Published Events

#### Order Created Event
```json
{
  "eventType": "ORDER_CREATED",
  "orderId": "uuid",
  "customerId": "customer-123",
  "items": [
    {
      "productId": "product-uuid",
      "quantity": 2,
      "unitPrice": 29.99
    }
  ],
  "totalAmount": 59.98,
  "timestamp": "2024-12-08T10:30:00Z"
}
```

#### Order Updated Event
```json
{
  "eventType": "ORDER_UPDATED",
  "orderId": "uuid",
  "status": "PAID",
  "timestamp": "2024-12-08T10:31:00Z"
}
```

### Consumed Events

#### Payment Success Event
- Updates order status to PAID
- Triggers order confirmation workflow

#### Payment Failure Event
- Updates order status to FAILED
- Releases inventory reservations

## Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/orderdb
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      group-id: order-service
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer

server:
  port: 8082
```

## Testing

### Unit Tests
```bash
mvn test -Dtest=OrderServiceTest,CartServiceTest
```

### Property-Based Tests
```bash
mvn test -Dtest=*PropertyTest
```

Tests validate:
- **Property 5**: Cart item addition consistency
- **Property 6**: Cart total recalculation accuracy
- **Property 7**: Order creation completeness
- **Property 8**: Order event publishing consistency
- **Property 9**: Order history completeness

### Integration Tests
```bash
mvn verify -Dtest=OrderServiceIntegrationTest
```

## Running the Service

### Local Development
```bash
# Start dependencies
docker-compose up postgres kafka

# Run service
mvn spring-boot:run
```

### Docker
```bash
docker-compose up order-service
```

## Dependencies

### Core
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Kafka
- Spring Boot Starter Validation

### Database
- PostgreSQL Driver

### Messaging
- Spring Kafka
- Kafka Clients

### Testing
- Spring Boot Starter Test
- jqwik
- TestContainers (PostgreSQL, Kafka)
- Embedded Kafka

## Requirements Validation

Implements specification requirements:
- ✅ **Requirement 2.1**: Cart item management
- ✅ **Requirement 2.2**: Cart total recalculation
- ✅ **Requirement 2.3**: Order creation from cart
- ✅ **Requirement 2.4**: Order event publishing
- ✅ **Requirement 2.5**: Order history retrieval
- ✅ **Requirement 7.1**: Independent deployment
- ✅ **Requirement 7.2**: Kafka messaging

## License

Private - Part of E-commerce Microservices Platform
