# Product Service

Spring Boot microservice for product catalog management with advanced search capabilities and comprehensive testing.

## Spring Boot Features Implemented

### 1. **Spring Boot Core**

#### Application Configuration
- **Spring Boot 3.1.5** with Java 17
- **Auto-configuration** for rapid development
- **Externalized Configuration** via `application.yml`
- **Profile-based Configuration** (default, docker profiles)
- **Property Binding** with `@ConfigurationProperties`

#### Dependency Injection
- **Constructor Injection** for all dependencies
- **Component Scanning** with stereotype annotations
- **Bean Lifecycle Management** with `@PostConstruct`
- **Conditional Beans** based on profiles

### 2. **Spring Data JPA**

#### Repository Pattern
- **JpaRepository** for CRUD operations
- **Custom Query Methods** with method name derivation
- **@Query Annotations** for complex queries
- **Native Queries** for database-specific operations
- **Pagination & Sorting** with `Pageable` and `Sort`

#### Entity Management
- **JPA Entities** with proper annotations
- **Entity Relationships** (One-to-Many, Many-to-One)
- **Cascade Operations** for related entities
- **Auditing** with `@CreatedDate` and `@LastModifiedDate`
- **UUID Generation** for primary keys

#### Query Optimization
- **Fetch Strategies** (LAZY, EAGER)
- **Query Projections** for DTO mapping
- **N+1 Query Prevention** with JOIN FETCH
- **Database Indexing** on frequently queried fields

### 3. **Spring Web MVC**

#### REST API Design
- **@RestController** for RESTful endpoints
- **Request Mapping** with HTTP methods
- **Path Variables** for resource identification
- **Request Parameters** for filtering and pagination
- **Request Body** validation with `@Valid`

#### Response Handling
- **ResponseEntity** for flexible responses
- **HTTP Status Codes** for proper REST semantics
- **Content Negotiation** (JSON by default)
- **HATEOAS** support (optional)

#### Exception Handling
- **@ControllerAdvice** for global exception handling
- **@ExceptionHandler** for specific exceptions
- **Custom Exception Classes** for business logic
- **Standardized Error Responses** with ApiResponse wrapper

### 4. **Bean Validation**

#### Input Validation
- **@NotNull, @NotBlank** for required fields
- **@Size** for string length constraints
- **@Positive, @DecimalMin** for numeric validation
- **@Pattern** for regex validation
- **Custom Validators** for complex rules

#### Validation Groups
- Separate validation for create vs update operations
- Field-level error messages
- Automatic validation error handling

### 5. **Spring Boot Actuator**

#### Monitoring & Health Checks
- **Health Endpoints** (`/actuator/health`)
- **Info Endpoint** for application metadata
- **Metrics Endpoint** for performance monitoring
- **Custom Health Indicators** for database connectivity

### 6. **Transaction Management**

#### Declarative Transactions
- **@Transactional** for service methods
- **Transaction Propagation** settings
- **Rollback Rules** for exception handling
- **Read-Only Transactions** for query optimization

### 7. **Testing Framework**

#### Unit Testing
- **JUnit 5** for test execution
- **Mockito** for mocking dependencies
- **@MockBean** for Spring context mocking
- **AssertJ** for fluent assertions

#### Integration Testing
- **@SpringBootTest** for full context loading
- **@WebMvcTest** for controller slice testing
- **TestContainers** for database testing
- **MockMvc** for REST API testing

#### Property-Based Testing
- **jqwik** for property-based testing
- **Custom Arbitraries** for domain object generation
- **100+ iterations** per property test
- **Correctness Properties** validation

### 8. **Logging & Monitoring**

#### Logging Configuration
- **SLF4J + Logback** for logging
- **Structured Logging** with JSON format
- **Log Levels** per package
- **Request/Response Logging** for debugging

## Architecture & Design Patterns

### Layered Architecture
```
Controller Layer (REST API)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Database (PostgreSQL)
```

### Design Patterns
- **Repository Pattern** - Data access abstraction
- **DTO Pattern** - Data transfer objects
- **Mapper Pattern** - Entity-DTO conversion
- **Service Layer Pattern** - Business logic encapsulation
- **Exception Translation** - Database exceptions to business exceptions

## API Endpoints

### Products
```
GET    /api/products              # List all products (paginated)
GET    /api/products/{id}         # Get product by ID
GET    /api/products/search       # Search products with ranking
GET    /api/products/category/{id} # Filter by category
POST   /api/products              # Create product
PUT    /api/products/{id}         # Update product
DELETE /api/products/{id}         # Delete product
```

### Categories
```
GET    /api/categories            # List all categories
GET    /api/categories/{id}       # Get category by ID
POST   /api/categories            # Create category
PUT    /api/categories/{id}       # Update category
DELETE /api/categories/{id}       # Delete category
```

## Data Model

### Product Entity
```java
@Entity
@Table(name = "products")
public class Product {
    @Id
    private String id;              // UUID
    
    @NotBlank
    private String name;
    
    @NotBlank
    private String description;
    
    @Positive
    private BigDecimal price;
    
    @NotBlank
    private String categoryId;
    
    private String imageUrl;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### Category Entity
```java
@Entity
@Table(name = "categories")
public class Category {
    @Id
    private String id;              // UUID
    
    @NotBlank
    @Column(unique = true)
    private String name;
    
    private String description;
    
    @CreatedDate
    private LocalDateTime createdAt;
}
```

## Search & Ranking Algorithm

Implements weighted search ranking:
1. **Exact name match (starts with)** - Weight: 4.0
2. **Partial name match (contains)** - Weight: 3.0
3. **Description match (starts with)** - Weight: 2.0
4. **Description match (contains)** - Weight: 1.0

Results sorted by relevance score descending.

## Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/productdb
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
  
server:
  port: 8081

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### Docker Profile
Separate configuration for containerized deployment with environment-based database connection.

## Testing

### Unit Tests
```bash
mvn test -Dtest=ProductServiceTest
```

### Property-Based Tests
```bash
mvn test -Dtest=*PropertyTest
```

Tests validate:
- **Property 1**: Product catalog completeness
- **Property 2**: Search result relevance
- **Property 3**: Category filtering accuracy
- **Property 4**: Product detail completeness

### Integration Tests
```bash
mvn verify
```

Uses TestContainers for PostgreSQL integration.

## Running the Service

### Local Development
```bash
# With local PostgreSQL
mvn spring-boot:run

# With Docker Compose
docker-compose up product-service
```

### Build
```bash
# Build JAR
mvn clean package

# Build Docker image
docker build -t product-service .
```

### Environment Variables
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/productdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SERVER_PORT=8081
```

## Dependencies

### Core
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Validation
- Spring Boot Starter Actuator

### Database
- PostgreSQL Driver
- Flyway (optional for migrations)

### Testing
- Spring Boot Starter Test
- jqwik for property-based testing
- TestContainers for integration tests
- H2 for in-memory testing

### Utilities
- Lombok for boilerplate reduction
- MapStruct for object mapping (optional)

## Requirements Validation

Implements specification requirements:
- ✅ **Requirement 1.1**: Product catalog with complete details
- ✅ **Requirement 1.2**: Search by name/description with ranking
- ✅ **Requirement 1.3**: Category-based filtering
- ✅ **Requirement 1.4**: Complete product information retrieval
- ✅ **Requirement 7.1**: Independent Docker deployment
- ✅ **Requirement 7.4**: Health check endpoints

## Performance Considerations

- Database connection pooling (HikariCP)
- Query result caching (optional)
- Pagination for large datasets
- Index optimization on search fields
- Lazy loading for relationships

## Security (Future Enhancement)

- Spring Security for authentication
- JWT token validation
- Role-based access control (RBAC)
- Input sanitization
- SQL injection prevention (via JPA)

## License

Private - Part of E-commerce Microservices Platform