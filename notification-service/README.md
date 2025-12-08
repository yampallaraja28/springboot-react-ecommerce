# Notification Service

Spring Boot microservice for event-driven notifications with email and SMS simulation.

## Spring Boot Features Implemented

### 1. **Spring Boot Core**

#### Application Configuration
- **Spring Boot 3.1.5** with Java 17
- **Auto-configuration** for components
- **Externalized Configuration** via `application.yml`
- **Profile-based Configuration**

### 2. **Spring Data JPA**

#### Repository Pattern
- **JpaRepository** for CRUD operations
- **Custom Query Methods** for notification history
- **Transaction Management** for data consistency

#### Entity Management
- **JPA Entities** with enums
- **Auditing** with timestamps
- **Query Methods** for filtering

### 3. **Spring Kafka**

#### Event-Driven Architecture
- **@KafkaListener** for multiple topics
- **Consumer Groups** for scalability
- **JSON Deserialization** for events
- **Error Handling** with retry logic

#### Event Consumption
- **Order Events** - Order confirmations
- **Payment Events** - Payment notifications
- **Inventory Events** - Stock alerts

### 4. **Spring Web MVC**

#### REST API Design
- **@RestController** for REST endpoints
- **Query Parameters** for filtering
- **Pagination Support** for large datasets

### 5. **Async Processing**

#### Asynchronous Execution
- **@Async** for non-blocking notifications
- **Thread Pool Configuration**
- **Simulated Email/SMS Sending**

### 6. **Testing Framework**

#### Property-Based Testing
- **jqwik** for property-based tests
- **Event Processing Verification**
- **Notification Logging Validation**
- **Correctness Properties** validation

## Architecture & Design Patterns

### Event-Driven Notification Flow
```
Kafka Consumer (Multiple Topics)
    ↓
Service Layer (Process Event)
    ↓
Notification Creation
    ↓
Email/SMS Service (Simulated)
    ↓
Database (Log Notification)
```

### Design Patterns
- **Observer Pattern** - Event-driven notifications
- **Strategy Pattern** - Multiple notification channels
- **Repository Pattern** - Data access
- **Template Method** - Notification processing

## API Endpoints

### Notification Management
```
GET    /api/notifications                 # List all notifications
GET    /api/notifications/{id}            # Get notification by ID
GET    /api/notifications/user/{userId}   # Get user notifications
```

## Data Model

### Notification Entity
```java
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    private String id;
    
    @Enumerated(EnumType.STRING)
    private NotificationType type;  // EMAIL, SMS
    
    @NotBlank
    private String recipient;
    
    @NotBlank
    private String subject;
    
    @NotBlank
    private String message;
    
    @Enumerated(EnumType.STRING)
    private NotificationStatus status;  // PENDING, SENT, FAILED
    
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
```

### Notification Type Enum
```java
public enum NotificationType {
    EMAIL,
    SMS
}
```

### Notification Status Enum
```java
public enum NotificationStatus {
    PENDING,   // Created but not sent
    SENT,      // Successfully sent
    FAILED     // Failed to send
}
```

## Kafka Event Consumers

### Order Event Consumer

#### Order Created Event
```java
@KafkaListener(topics = "order-events", groupId = "notification-service")
public void handleOrderCreated(OrderEvent event) {
    // Send order confirmation email
    // Send order confirmation SMS
}
```

**Notification**: "Your order #${orderId} has been placed successfully!"

### Payment Event Consumer

#### Payment Success Event
```java
@KafkaListener(topics = "payment-events", groupId = "notification-service")
public void handlePaymentSuccess(PaymentEvent event) {
    // Send payment confirmation
}
```

**Notification**: "Payment of $${amount} received for order #${orderId}"

#### Payment Failure Event
```java
@KafkaListener(topics = "payment-events", groupId = "notification-service")
public void handlePaymentFailure(PaymentEvent event) {
    // Send payment failure notice
}
```

**Notification**: "Payment failed for order #${orderId}. Please try again."

### Inventory Event Consumer

#### Low Stock Alert
```java
@KafkaListener(topics = "inventory-events", groupId = "notification-service")
public void handleLowStock(InventoryEvent event) {
    // Send admin alert
}
```

**Notification**: "Low stock alert: Product ${productId} has only ${quantity} units remaining"

## Notification Services

### Email Service (Simulated)
```java
@Service
public class EmailService {
    public void sendEmail(String to, String subject, String body) {
        // Simulate email sending with delay
        log.info("Sending email to: {}, subject: {}", to, subject);
        Thread.sleep(500); // Simulate network delay
        log.info("Email sent successfully");
    }
}
```

### SMS Service (Simulated)
```java
@Service
public class SmsService {
    public void sendSms(String phoneNumber, String message) {
        // Simulate SMS sending with delay
        log.info("Sending SMS to: {}, message: {}", phoneNumber, message);
        Thread.sleep(300); // Simulate network delay
        log.info("SMS sent successfully");
    }
}
```

## Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/notificationdb
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: notification-service
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"

server:
  port: 8085

notification:
  email:
    from: noreply@ecommerce.com
  sms:
    from: "+1234567890"
```

## Testing

### Property-Based Tests
```bash
mvn test -Dtest=*PropertyTest
```

Tests validate:
- **Property 19**: Order confirmation notification consistency
- **Property 20**: Payment success notification consistency
- **Property 21**: Payment failure notification consistency
- **Property 22**: Inventory notification consistency
- **Property 23**: Notification logging completeness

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
docker-compose up notification-service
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
- ✅ **Requirement 5.1**: Order confirmation notifications
- ✅ **Requirement 5.2**: Payment success notifications
- ✅ **Requirement 5.3**: Payment failure notifications
- ✅ **Requirement 5.4**: Inventory update notifications
- ✅ **Requirement 5.5**: Notification logging with timestamps
- ✅ **Requirement 7.1**: Independent deployment
- ✅ **Requirement 7.2**: Kafka messaging

## Event Processing

### Event Types Handled
1. **ORDER_CREATED** → Order confirmation
2. **PAYMENT_SUCCESS** → Payment confirmation
3. **PAYMENT_FAILURE** → Payment failure notice
4. **INVENTORY_LOW_STOCK** → Admin alert
5. **INVENTORY_UPDATED** → Stock update notification

### Notification Channels
- **Email**: For detailed notifications
- **SMS**: For urgent alerts
- **Both**: For critical events (order confirmation)

## Future Enhancements

### Real Integration
- **SendGrid** for email
- **Twilio** for SMS
- **Firebase** for push notifications
- **Slack** for admin alerts

### Advanced Features
- **Template Engine** (Thymeleaf, Freemarker)
- **Notification Preferences** per user
- **Retry Mechanism** for failed notifications
- **Rate Limiting** to prevent spam
- **Notification Queue** for high volume

### Monitoring
- **Delivery Tracking** with webhooks
- **Bounce Handling** for emails
- **Analytics Dashboard** for notification metrics

## License

Private - Part of E-commerce Microservices Platform
