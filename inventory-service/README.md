# Inventory Service

Spring Boot microservice for inventory management with event-driven stock reservations and automated cleanup.

## Spring Boot Features Implemented

### 1. **Spring Boot Core**

#### Application Configuration
- **Spring Boot 3.1.5** with Java 17
- **Auto-configuration** for components
- **Externalized Configuration** via `application.yml`
- **Profile-based Configuration**
- **Property Binding** with type-safe configuration

### 2. **Spring Data JPA**

#### Repository Pattern
- **JpaRepository** for CRUD operations
- **Custom Query Methods** for complex queries
- **@Query Annotations** with JPQL
- **Transaction Management** for data consistency
- **Optimistic Locking** for concurrent updates

#### Entity Management
- **JPA Entities** with relationships
- **Cascade Operations** for reservations
- **Entity Lifecycle Callbacks**
- **Auditing** with timestamps

### 3. **Spring Kafka**

#### Event-Driven Architecture
- **@KafkaListener** for event consumption
- **KafkaTemplate** for event publishing
- **Multiple Topic Subscriptions**
- **Consumer Groups** for scalability
- **Error Handling** with retry logic

#### Event Consumption
- **Order Created Events** - Reserve inventory
- **Payment Success Events** - Confirm reservations
- **Payment Failure Events** - Release reservations

#### Event Publishing
- **Inventory Updated Events** - Stock level changes
- **Low Stock Alerts** - Threshold-based notifications
- **Inventory Reserved Events** - Reservation confirmations
- **Inventory Released Events** - Reservation cancellations

### 4. **Spring Scheduling**

#### Scheduled Tasks
- **@Scheduled** for periodic tasks
- **Cron Expressions** for flexible scheduling
- **Fixed Rate Execution** for cleanup tasks
- **Async Execution** for non-blocking operations

#### Reservation Cleanup
- **Expired Reservation Cleanup** - Runs every 5 minutes
- **Automatic Stock Release** - For expired reservations
- **Configurable Expiration** - Default 30 minutes

### 5. **Spring Web MVC**

#### REST API Design
- **@RestController** for REST endpoints
- **Request Validation** with Bean Validation
- **Exception Handling** with @ControllerAdvice
- **Response Standardization** with ApiResponse

### 6. **Transaction Management**

#### Declarative Transactions
- **@Transactional** with proper isolation levels
- **Pessimistic Locking** for inventory updates
- **Rollback Rules** for exception handling
- **Transaction Propagation** for nested operations

### 7. **Testing Framework**

#### Property-Based Testing
- **jqwik** for property-based tests
- **Custom Arbitraries** for inventory scenarios
- **Concurrent Operation Testing**
- **Correctness Properties** validation

## Architecture & Design Patterns

### Event-Driven Architecture
```
Kafka Consumer (Order Events)
    ↓
Service Layer (Reserve Inventory)
    ↓
Repository Layer (Update Stock)
    ↓
Kafka Producer (Inventory Events)

Scheduled Task (Cleanup)
    ↓
Service Layer (Release Expired)
    ↓
Repository Layer (Update Stock)
```

### Design Patterns
- **Event-Driven Pattern** - Kafka messaging
- **Repository Pattern** - Data access
- **Saga Pattern** - Distributed transactions
- **Scheduler Pattern** - Periodic cleanup
- **Optimistic Locking** - Concurrent updates

## API Endpoints

### Inventory Management
```
GET    /api/inventory/{productId}         # Get stock level
PUT    /api/inventory/{productId}         # Update stock (admin)
POST   /api/inventory/reserve             # Reserve inventory
POST   /api/inventory/release             # Release reservation
```

## Data Model

### Inventory Entity
```java
@Entity
@Table(name = "inventory")
public class Inventory {
    @Id
    private String id;
    
    @NotBlank
    @Column(unique = true)
    private String productId;
    
    @PositiveOrZero
    private Integer availableQuantity;
    
    @PositiveOrZero
    private Integer reservedQuantity;
    
    @Version
    private Long version;  // Optimistic locking
    
    private LocalDateTime updatedAt;
}
```

### Reservation Entity
```java
@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    private String id;
    
    @NotBlank
    private String orderId;
    
    @NotBlank
    private String productId;
    
    @Positive
    private Integer quantity;
    
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
```

## Kafka Events

### Consumed Events

#### Order Created Event
```json
{
  "eventType": "ORDER_CREATED",
  "orderId": "uuid",
  "items": [
    {
      "productId": "product-uuid",
      "quantity": 2
    }
  ]
}
```
**Action**: Reserve inventory for all items

#### Payment Success Event
```json
{
  "eventType": "PAYMENT_SUCCESS",
  "orderId": "uuid"
}
```
**Action**: Permanently reduce stock, remove reservations

#### Payment Failure Event
```json
{
  "eventType": "PAYMENT_FAILURE",
  "orderId": "uuid"
}
```
**Action**: Release reserved inventory

### Published Events

#### Inventory Updated Event
```json
{
  "eventType": "INVENTORY_UPDATED",
  "productId": "uuid",
  "availableQuantity": 50,
  "reservedQuantity": 5,
  "timestamp": "2024-12-08T10:30:00Z"
}
```

#### Low Stock Alert
```json
{
  "eventType": "LOW_STOCK_ALERT",
  "productId": "uuid",
  "currentQuantity": 3,
  "threshold": 10,
  "timestamp": "2024-12-08T10:30:00Z"
}
```

## Business Logic

### Inventory Reservation Flow
1. **Order Created** → Reserve stock (available → reserved)
2. **Payment Success** → Confirm reservation (reserved → 0, available -= quantity)
3. **Payment Failure** → Release reservation (reserved → available)
4. **Expiration** → Auto-release after 30 minutes

### Stock Level Calculation
```
Total Stock = Available Quantity + Reserved Quantity
Sellable Stock = Available Quantity
```

### Low Stock Detection
- Threshold: 10 units (configurable)
- Triggers alert when available quantity falls below threshold
- Publishes event to notification service

## Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/inventorydb
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: inventory-service

server:
  port: 8083

inventory:
  reservation:
    expiration-minutes: 30
  low-stock:
    threshold: 10
```

### Scheduled Tasks
```yaml
inventory:
  cleanup:
    cron: "0 */5 * * * *"  # Every 5 minutes
```

## Testing

### Property-Based Tests
```bash
mvn test -Dtest=*PropertyTest
```

Tests validate:
- **Property 10**: Inventory reservation accuracy
- **Property 11**: Stock reduction on payment confirmation
- **Property 12**: Inventory release on payment failure
- **Property 13**: Inventory event publishing consistency
- **Property 14**: Low stock alert triggering

### Integration Tests
```bash
mvn verify -Dtest=InventoryServiceIntegrationTest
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
docker-compose up inventory-service
```

## Dependencies

### Core
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Kafka
- Spring Boot Starter Validation

### Scheduling
- Spring Context (includes scheduling)

### Database
- PostgreSQL Driver

### Testing
- Spring Boot Starter Test
- jqwik
- TestContainers

## Requirements Validation

Implements specification requirements:
- ✅ **Requirement 3.1**: Inventory reservation
- ✅ **Requirement 3.2**: Stock reduction on payment
- ✅ **Requirement 3.3**: Inventory release on failure
- ✅ **Requirement 3.4**: Inventory event publishing
- ✅ **Requirement 3.5**: Low stock alerts
- ✅ **Requirement 7.1**: Independent deployment
- ✅ **Requirement 7.2**: Kafka messaging

## Performance Considerations

- **Optimistic Locking** prevents lost updates
- **Indexed Queries** on productId
- **Batch Processing** for cleanup tasks
- **Connection Pooling** for database
- **Async Event Publishing** for non-blocking

## License

Private - Part of E-commerce Microservices Platform
