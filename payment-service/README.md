# Payment Service

Spring Boot microservice for payment processing simulation with randomized outcomes and event publishing.

## Spring Boot Features Implemented

### 1. **Spring Boot Core**

#### Application Configuration
- **Spring Boot 3.1.5** with Java 17
- **Auto-configuration** for rapid development
- **Externalized Configuration** via `application.yml`
- **Profile-based Configuration**

### 2. **Spring Data JPA**

#### Repository Pattern
- **JpaRepository** for CRUD operations
- **Custom Query Methods** for payment history
- **Transaction Management** for data consistency

#### Entity Management
- **JPA Entities** with proper annotations
- **Enum Types** for payment status
- **Auditing** with timestamps

### 3. **Spring Kafka**

#### Event Publishing
- **KafkaTemplate** for message publishing
- **Async Event Publishing** for non-blocking
- **JSON Serialization** for events
- **Topic Configuration** with auto-creation

#### Event Types
- **Payment Processing Events** - Initial processing
- **Payment Success Events** - Successful payments
- **Payment Failure Events** - Failed payments

### 4. **Spring Web MVC**

#### REST API Design
- **@RestController** for REST endpoints
- **Request Validation** with Bean Validation
- **Exception Handling** with @ControllerAdvice
- **Async Processing** with CompletableFuture

### 5. **Async Processing**

#### Asynchronous Execution
- **@Async** for non-blocking operations
- **CompletableFuture** for async results
- **Thread Pool Configuration** for concurrency
- **Simulated Delays** for realistic processing

### 6. **Testing Framework**

#### Property-Based Testing
- **jqwik** for property-based tests
- **Random Outcome Validation**
- **Event Publishing Verification**
- **Correctness Properties** validation

## Architecture & Design Patterns

### Payment Processing Flow
```
REST API (Payment Request)
    ↓
Service Layer (Simulate Processing)
    ↓
Random Outcome (Success/Failure)
    ↓
Kafka Producer (Publish Event)
    ↓
Database (Store Payment Record)
```

### Design Patterns
- **Strategy Pattern** - Payment method handling
- **Event-Driven Pattern** - Kafka messaging
- **Repository Pattern** - Data access
- **Async Pattern** - Non-blocking processing

## API Endpoints

### Payment Processing
```
POST   /api/payments                      # Process payment
GET    /api/payments/{paymentId}          # Get payment status
GET    /api/payments/order/{orderId}      # Get payments for order
```

## Data Model

### Payment Entity
```java
@Entity
@Table(name = "payments")
public class Payment {
    @Id
    private String id;
    
    @NotBlank
    private String orderId;
    
    @Positive
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;  // PROCESSING, SUCCESS, FAILED
    
    @NotBlank
    private String paymentMethod;  // CREDIT_CARD, DEBIT_CARD, PAYPAL
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### Payment Status Enum
```java
public enum PaymentStatus {
    PROCESSING,  // Initial state
    SUCCESS,     // Payment succeeded
    FAILED       // Payment failed
}
```

## Payment Simulation Logic

### Randomized Outcomes
```java
// 70% success rate, 30% failure rate
boolean isSuccess = random.nextDouble() < 0.7;

// Simulated processing delay: 1-3 seconds
Thread.sleep(1000 + random.nextInt(2000));
```

### Payment Flow
1. **Receive Payment Request** - Validate input
2. **Create Payment Record** - Status: PROCESSING
3. **Simulate Processing** - Random delay (1-3s)
4. **Determine Outcome** - Random success/failure
5. **Update Payment Status** - SUCCESS or FAILED
6. **Publish Event** - Kafka event with outcome
7. **Return Response** - Payment details

## Kafka Events

### Published Events

#### Payment Success Event
```json
{
  "eventType": "PAYMENT_SUCCESS",
  "paymentId": "uuid",
  "orderId": "order-uuid",
  "amount": 99.99,
  "paymentMethod": "CREDIT_CARD",
  "timestamp": "2024-12-08T10:30:00Z"
}
```

#### Payment Failure Event
```json
{
  "eventType": "PAYMENT_FAILURE",
  "paymentId": "uuid",
  "orderId": "order-uuid",
  "amount": 99.99,
  "reason": "Insufficient funds",
  "timestamp": "2024-12-08T10:30:00Z"
}
```

#### Payment Processing Event
```json
{
  "eventType": "PAYMENT_PROCESSING",
  "paymentId": "uuid",
  "orderId": "order-uuid",
  "amount": 99.99,
  "timestamp": "2024-12-08T10:30:00Z"
}
```

## Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/paymentdb
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

server:
  port: 8084

payment:
  simulation:
    success-rate: 0.7
    min-delay-ms: 1000
    max-delay-ms: 3000
```

## Testing

### Property-Based Tests
```bash
mvn test -Dtest=*PropertyTest
```

Tests validate:
- **Property 15**: Payment success event publishing
- **Property 16**: Payment failure event publishing
- **Property 17**: Payment event completeness
- **Property 18**: Payment outcome randomization

### Integration Tests
```bash
mvn verify -Dtest=PaymentServiceIntegrationTest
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
docker-compose up payment-service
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
- TestContainers

## Requirements Validation

Implements specification requirements:
- ✅ **Requirement 4.1**: Payment processing simulation
- ✅ **Requirement 4.2**: Payment success event publishing
- ✅ **Requirement 4.3**: Payment failure event publishing
- ✅ **Requirement 4.4**: Complete payment event details
- ✅ **Requirement 4.5**: Random success/failure outcomes
- ✅ **Requirement 7.1**: Independent deployment
- ✅ **Requirement 7.2**: Kafka messaging

## Future Enhancements

### Real Payment Integration
- Stripe API integration
- PayPal SDK integration
- Payment gateway abstraction
- Webhook handling

### Security
- PCI DSS compliance
- Tokenization for card data
- Encryption at rest
- Secure communication (TLS)

### Advanced Features
- Refund processing
- Partial payments
- Payment retries
- Fraud detection

## License

Private - Part of E-commerce Microservices Platform
