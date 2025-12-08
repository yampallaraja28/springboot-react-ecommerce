# Testing Guide - E-commerce Microservices Platform

Comprehensive guide for testing the e-commerce microservices platform at all levels.

## Table of Contents

1. [Overview](#overview)
2. [Test Types](#test-types)
3. [Running Tests](#running-tests)
4. [Unit Testing](#unit-testing)
5. [Property-Based Testing](#property-based-testing)
6. [Integration Testing](#integration-testing)
7. [End-to-End Testing](#end-to-end-testing)
8. [Frontend Testing](#frontend-testing)
9. [Performance Testing](#performance-testing)
10. [Test Coverage](#test-coverage)
11. [Continuous Testing](#continuous-testing)

---

## Overview

The platform uses a comprehensive testing strategy with multiple test levels:

- **Unit Tests**: Test individual components in isolation
- **Property-Based Tests**: Verify correctness properties across many inputs
- **Integration Tests**: Test service interactions and database operations
- **End-to-End Tests**: Test complete user journeys
- **Frontend Tests**: Test React components and user interactions

---

## Test Types

### Unit Tests
- **Framework**: JUnit 5, Mockito
- **Purpose**: Test individual classes and methods
- **Scope**: Single service, mocked dependencies
- **Speed**: Fast (milliseconds)

### Property-Based Tests
- **Framework**: jqwik (Java), fast-check (TypeScript)
- **Purpose**: Verify correctness properties
- **Scope**: Core business logic
- **Speed**: Medium (seconds)

### Integration Tests
- **Framework**: Spring Boot Test, TestContainers
- **Purpose**: Test service integration
- **Scope**: Multiple components, real databases
- **Speed**: Slow (seconds to minutes)

### End-to-End Tests
- **Framework**: Bash scripts, cURL
- **Purpose**: Test complete user flows
- **Scope**: All services, full stack
- **Speed**: Slow (minutes)

---

## Running Tests

### Quick Start

```bash
# Run all tests
./scripts/run-all-tests.sh

# Run specific test types
./scripts/run-all-tests.sh --only-unit
./scripts/run-all-tests.sh --only-e2e

# Skip specific test types
./scripts/run-all-tests.sh --skip-integration
```

### Individual Test Commands

```bash
# Unit tests only
mvn test -DskipPropertyTests=true

# Property-based tests only
mvn test -Dtest="*PropertyTest"

# Integration tests only
mvn verify -Dtest="*IntegrationTest"

# Specific service tests
cd product-service && mvn test

# Frontend tests
cd ecommerce-frontend && npm test
```

### End-to-End Tests

```bash
# Start services first
docker-compose up -d

# Run E2E tests
./scripts/e2e-test.sh

# Or with custom configuration
BASE_URL=http://my-alb.amazonaws.com ./scripts/e2e-test.sh
```

---

## Unit Testing

### Writing Unit Tests

**Example: Product Service Test**

```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private ProductService productService;
    
    @Test
    void shouldReturnProductWhenExists() {
        // Given
        Product product = new Product(1L, "Laptop", 999.99);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        
        // When
        Product result = productService.getProduct(1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        verify(productRepository).findById(1L);
    }
    
    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProduct(999L);
        });
    }
}
```

### Running Unit Tests

```bash
# All unit tests
mvn test

# Specific test class
mvn test -Dtest=ProductServiceTest

# Specific test method
mvn test -Dtest=ProductServiceTest#shouldReturnProductWhenExists

# With coverage
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

---

## Property-Based Testing

### Understanding Property-Based Tests

Property-based tests verify that properties hold for all valid inputs, not just specific examples.

**Example: Product Catalog Completeness**

```java
@Property
// **Feature: ecommerce-microservices-platform, Property 1: Product catalog completeness**
void productCatalogCompleteness(@ForAll List<@From("products") Product> products) {
    // Given: A list of products in the database
    productRepository.saveAll(products);
    
    // When: Requesting the product catalog
    List<Product> catalog = productService.getAllProducts();
    
    // Then: All products should be returned with complete details
    assertThat(catalog).hasSize(products.size());
    catalog.forEach(product -> {
        assertThat(product.getId()).isNotNull();
        assertThat(product.getName()).isNotEmpty();
        assertThat(product.getPrice()).isGreaterThan(0);
    });
}

@Provide
Arbitrary<Product> products() {
    return Combinators.combine(
        Arbitraries.longs().greaterOrEqual(1L),
        Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(100),
        Arbitraries.doubles().between(0.01, 10000.0)
    ).as((id, name, price) -> new Product(id, name, price));
}
```

### Running Property-Based Tests

```bash
# All property tests
mvn test -Dtest="*PropertyTest"

# Specific property test
mvn test -Dtest=ProductServiceProductCatalogCompletenessPropertyTest

# With more iterations
mvn test -Dtest="*PropertyTest" -Djqwik.tries=1000

# With specific seed (for reproducing failures)
mvn test -Dtest="*PropertyTest" -Djqwik.seed=1234567890

# View jqwik database
cat .jqwik-database
```

### Debugging Failed Properties

When a property test fails:

1. **Check the counterexample**:
```
Property [productCatalogCompleteness] failed with seed 1234567890
Shrunk Sample: [Product(id=1, name="", price=0.0)]
```

2. **Reproduce with seed**:
```bash
mvn test -Dtest=ProductServicePropertyTest -Djqwik.seed=1234567890
```

3. **Fix the issue**:
   - Update generator constraints
   - Fix the implementation
   - Update the property if specification changed

---

## Integration Testing

### Writing Integration Tests

**Example: Order Service Integration Test**

```java
@SpringBootTest
@Testcontainers
class OrderServiceIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:14")
        .withDatabaseName("orderdb")
        .withUsername("postgres")
        .withPassword("postgres");
    
    @Container
    static KafkaContainer kafka = new KafkaContainer(
        DockerImageName.parse("confluentinc/cp-kafka:latest")
    );
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }
    
    @Test
    void shouldCreateOrderAndPublishEvent() {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(
            "customer-123",
            List.of(new OrderItem(1L, 2)),
            new Address("123 Main St", "SF", "CA", "94102", "USA")
        );
        
        // When
        Order order = orderService.createOrder(request);
        
        // Then
        assertThat(order.getId()).isNotNull();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        
        // Verify database
        Optional<Order> savedOrder = orderRepository.findById(order.getId());
        assertThat(savedOrder).isPresent();
        
        // Verify Kafka event (would need Kafka consumer)
        // ...
    }
}
```

### Running Integration Tests

```bash
# All integration tests
mvn verify -Dtest="*IntegrationTest"

# Specific integration test
mvn verify -Dtest=OrderServiceIntegrationTest

# Skip unit tests, run only integration
mvn verify -DskipUnitTests=true
```

---

## End-to-End Testing

### E2E Test Scenarios

The E2E test script validates complete user journeys:

1. **Service Health**: All services are running and healthy
2. **Product Catalog**: Browse and search products
3. **Shopping Cart**: Add, update, remove items
4. **Order Creation**: Create order from cart
5. **Payment Processing**: Process payment (success/failure)
6. **Order History**: View past orders
7. **Notifications**: Receive order notifications
8. **Kafka Events**: Verify event flow

### Running E2E Tests

```bash
# Prerequisites: Start all services
docker-compose up -d

# Wait for services to be ready
sleep 30

# Run E2E tests
./scripts/e2e-test.sh

# With custom configuration
export PRODUCT_SERVICE_PORT=8081
export ORDER_SERVICE_PORT=8082
./scripts/e2e-test.sh

# Against AWS deployment
BASE_URL=http://my-alb.amazonaws.com ./scripts/e2e-test.sh
```

### E2E Test Output

```
========================================
Test 1: Service Health Checks
========================================

✓ Product Service is healthy
✓ Order Service is healthy
✓ Inventory Service is healthy
✓ Payment Service is healthy
✓ Notification Service is healthy

========================================
Test 2: Product Catalog Journey
========================================

ℹ Fetching product catalog...
✓ Product catalog retrieved successfully
ℹ Found 10 products
...

========================================
Test Summary
========================================

Tests Run: 25
Tests Passed: 24
Tests Failed: 1

Some tests failed! ✗
```

---

## Frontend Testing

### Frontend Test Types

**Component Tests:**
```typescript
import { render, screen, fireEvent } from '@testing-library/react';
import { ProductCard } from './ProductCard';

describe('ProductCard', () => {
  it('should display product information', () => {
    const product = {
      id: 1,
      name: 'Laptop',
      price: 999.99,
      description: 'High-performance laptop'
    };
    
    render(<ProductCard product={product} />);
    
    expect(screen.getByText('Laptop')).toBeInTheDocument();
    expect(screen.getByText('$999.99')).toBeInTheDocument();
  });
  
  it('should call onAddToCart when button clicked', () => {
    const onAddToCart = jest.fn();
    const product = { id: 1, name: 'Laptop', price: 999.99 };
    
    render(<ProductCard product={product} onAddToCart={onAddToCart} />);
    
    fireEvent.click(screen.getByText('Add to Cart'));
    
    expect(onAddToCart).toHaveBeenCalledWith(product);
  });
});
```

**Property-Based Tests:**
```typescript
import fc from 'fast-check';
import { calculateCartTotal } from './cartUtils';

describe('Cart Management Properties', () => {
  it('cart total should never be negative', () => {
    fc.assert(
      fc.property(
        fc.array(fc.record({
          price: fc.double({ min: 0, max: 10000 }),
          quantity: fc.integer({ min: 0, max: 100 })
        })),
        (items) => {
          const total = calculateCartTotal(items);
          expect(total).toBeGreaterThanOrEqual(0);
        }
      ),
      { numRuns: 100 }
    );
  });
});
```

### Running Frontend Tests

```bash
cd ecommerce-frontend

# Run all tests
npm test

# Run in watch mode
npm test -- --watch

# Run with coverage
npm test -- --coverage

# Run specific test file
npm test -- ProductCard.test.tsx

# Run property-based tests
npm test -- --testPathPattern="property"
```

---

## Performance Testing

### Load Testing with Apache Bench

```bash
# Test product catalog endpoint
ab -n 1000 -c 10 http://localhost:8081/api/products

# Test with POST request
ab -n 100 -c 5 -p order.json -T application/json \
  http://localhost:8082/api/orders
```

### JMeter Test Plan

Create a JMeter test plan for comprehensive load testing:

1. **Thread Group**: 100 users, ramp-up 10 seconds
2. **HTTP Requests**:
   - GET /api/products
   - POST /api/cart/{customerId}/items
   - POST /api/orders
   - POST /api/payments
3. **Assertions**: Response time < 2 seconds
4. **Listeners**: View results, graphs

### Performance Metrics

Monitor during load tests:

```bash
# CPU and memory
docker stats

# JVM metrics
curl http://localhost:8081/actuator/metrics/jvm.memory.used
curl http://localhost:8081/actuator/metrics/jvm.gc.pause

# HTTP metrics
curl http://localhost:8081/actuator/metrics/http.server.requests
```

---

## Test Coverage

### Generating Coverage Reports

**Backend (JaCoCo):**
```bash
# Generate coverage report
mvn test jacoco:report

# View report
open target/site/jacoco/index.html

# Coverage for all modules
mvn clean test jacoco:report jacoco:report-aggregate
```

**Frontend (Jest):**
```bash
cd ecommerce-frontend

# Generate coverage report
npm test -- --coverage

# View report
open coverage/lcov-report/index.html
```

### Coverage Goals

- **Unit Tests**: > 80% line coverage
- **Integration Tests**: > 70% line coverage
- **Property-Based Tests**: All correctness properties covered
- **E2E Tests**: All critical user journeys covered

### Viewing Coverage

```bash
# Backend coverage summary
mvn jacoco:report
cat target/site/jacoco/index.html

# Frontend coverage summary
npm test -- --coverage --coverageReporters=text-summary
```

---

## Continuous Testing

### Pre-Commit Testing

```bash
# Run quick tests before commit
mvn test -DskipPropertyTests=true -DskipIntegrationTests=true

# Or use git hooks
cat > .git/hooks/pre-commit << 'EOF'
#!/bin/bash
mvn test -DskipPropertyTests=true
EOF
chmod +x .git/hooks/pre-commit
```

### CI/CD Pipeline Testing

**Jenkins Pipeline:**
```groovy
stage('Test') {
    parallel {
        stage('Unit Tests') {
            steps {
                sh 'mvn test -DskipPropertyTests=true'
            }
        }
        stage('Property Tests') {
            steps {
                sh 'mvn test -Dtest="*PropertyTest"'
            }
        }
        stage('Integration Tests') {
            steps {
                sh 'mvn verify -Dtest="*IntegrationTest"'
            }
        }
    }
}
```

### Nightly Testing

```bash
# Run comprehensive tests nightly
0 2 * * * cd /path/to/project && ./scripts/run-all-tests.sh

# With extended property test iterations
0 2 * * * cd /path/to/project && mvn test -Djqwik.tries=10000
```

---

## Best Practices

1. **Write Tests First**: Follow TDD when possible
2. **Test Behavior, Not Implementation**: Focus on what, not how
3. **Keep Tests Fast**: Unit tests should run in milliseconds
4. **Use Meaningful Names**: Test names should describe the scenario
5. **One Assertion Per Test**: Keep tests focused
6. **Use Test Data Builders**: Create reusable test data
7. **Mock External Dependencies**: Keep tests isolated
8. **Run Tests Frequently**: Catch issues early
9. **Maintain Test Code**: Refactor tests like production code
10. **Monitor Test Performance**: Keep test suite fast

---

## Troubleshooting

### Tests Fail Intermittently

**Possible causes:**
- Race conditions
- Shared state between tests
- External dependencies

**Solutions:**
```java
// Use @DirtiesContext to reset Spring context
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)

// Use @Transactional to rollback database changes
@Transactional

// Increase timeouts for async operations
await().atMost(5, SECONDS).until(() -> condition);
```

### TestContainers Timeout

```java
// Increase startup timeout
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:14")
    .withStartupTimeout(Duration.ofMinutes(5));

// Pull images beforehand
docker pull postgres:14
docker pull confluentinc/cp-kafka:latest
```

### Out of Memory During Tests

```bash
# Increase Maven memory
export MAVEN_OPTS="-Xmx2g -XX:MaxPermSize=512m"

# Run tests in forked JVM
mvn test -DforkCount=1 -DreuseForks=false
```

---

## Resources

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [jqwik User Guide](https://jqwik.net/docs/current/user-guide.html)
- [TestContainers Documentation](https://www.testcontainers.org/)
- [React Testing Library](https://testing-library.com/docs/react-testing-library/intro/)
- [fast-check Documentation](https://github.com/dubzzz/fast-check)

---

**Last Updated**: January 2024
