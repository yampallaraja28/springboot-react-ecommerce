# Troubleshooting Guide - E-commerce Microservices Platform

This guide helps you diagnose and resolve common issues with the e-commerce microservices platform.

## Table of Contents

1. [Service Startup Issues](#service-startup-issues)
2. [Database Connection Problems](#database-connection-problems)
3. [Kafka Connection Issues](#kafka-connection-issues)
4. [Docker and Docker Compose Issues](#docker-and-docker-compose-issues)
5. [Build and Compilation Errors](#build-and-compilation-errors)
6. [Test Failures](#test-failures)
7. [API and Network Issues](#api-and-network-issues)
8. [AWS Deployment Issues](#aws-deployment-issues)
9. [Performance Problems](#performance-problems)
10. [Data Consistency Issues](#data-consistency-issues)

---

## Service Startup Issues

### Problem: Service fails to start with "Port already in use"

**Symptoms:**
```
Error starting ApplicationContext. To display the conditions report re-run your application with 'debug' enabled.
***************************
APPLICATION FAILED TO START
***************************

Description:

Web server failed to start. Port 8081 was already in use.
```

**Solution:**

1. Check what's using the port:
```bash
# On macOS/Linux
lsof -i :8081

# On Windows
netstat -ano | findstr :8081
```

2. Kill the process:
```bash
# On macOS/Linux
kill -9 <PID>

# On Windows
taskkill /PID <PID> /F
```

3. Or change the service port:
```bash
# Set environment variable
export SERVER_PORT=8091
mvn spring-boot:run

# Or in application.yml
server:
  port: 8091
```

### Problem: Service starts but immediately crashes

**Symptoms:**
```
Exception in thread "main" java.lang.IllegalStateException: Failed to execute CommandLineRunner
```

**Diagnosis:**

1. Check the full stack trace:
```bash
mvn spring-boot:run
# or
docker-compose logs -f product-service
```

2. Common causes:
   - Database connection failure
   - Kafka connection failure
   - Missing environment variables
   - Configuration errors

**Solution:**

1. Verify dependencies are running:
```bash
docker-compose ps
# Ensure databases and Kafka are "Up"
```

2. Check application logs:
```bash
tail -f logs/product-service.log
```

3. Enable debug logging:
```yaml
# application.yml
logging:
  level:
    root: DEBUG
    com.ecommerce: DEBUG
```

### Problem: Service starts but health check fails

**Symptoms:**
```bash
curl http://localhost:8081/actuator/health
# Returns: {"status":"DOWN"}
```

**Solution:**

1. Check detailed health:
```bash
curl http://localhost:8081/actuator/health | jq
```

2. Common issues:
   - Database connection down
   - Kafka broker unreachable
   - Disk space full

3. Fix database connection:
```bash
# Test database connectivity
psql -h localhost -p 5432 -U postgres -d productdb

# Restart database
docker-compose restart product-db
```

4. Fix Kafka connection:
```bash
# Check Kafka is running
docker-compose ps kafka

# Restart Kafka
docker-compose restart kafka zookeeper
```

---

## Database Connection Problems

### Problem: "Connection refused" to PostgreSQL

**Symptoms:**
```
org.postgresql.util.PSQLException: Connection to localhost:5432 refused.
Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.
```

**Solution:**

1. Verify database is running:
```bash
docker-compose ps product-db
```

2. Check database logs:
```bash
docker-compose logs product-db
```

3. Test connection manually:
```bash
psql -h localhost -p 5432 -U postgres -d productdb
# Password: postgres
```

4. Verify connection string:
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/productdb
    username: postgres
    password: postgres
```

5. If using Docker, check network:
```bash
docker network ls
docker network inspect ecommerce-microservices-platform_default
```

### Problem: "Authentication failed" for PostgreSQL

**Symptoms:**
```
org.postgresql.util.PSQLException: FATAL: password authentication failed for user "postgres"
```

**Solution:**

1. Verify credentials:
```bash
# Check environment variables
echo $POSTGRES_PASSWORD

# Check docker-compose.yml
grep POSTGRES_PASSWORD docker-compose.yml
```

2. Reset database password:
```bash
docker-compose down -v
docker-compose up -d product-db
```

3. Update application configuration:
```yaml
spring:
  datasource:
    username: postgres
    password: your_correct_password
```

### Problem: Database schema not created

**Symptoms:**
```
org.postgresql.util.PSQLException: ERROR: relation "products" does not exist
```

**Solution:**

1. Check if Flyway/Liquibase ran:
```bash
# Check migration history
psql -h localhost -p 5432 -U postgres -d productdb
SELECT * FROM flyway_schema_history;
```

2. Manually run migrations:
```bash
mvn flyway:migrate
```

3. Check migration files:
```bash
ls -la src/main/resources/db/migration/
```

4. Force clean and migrate (WARNING: deletes all data):
```bash
mvn flyway:clean flyway:migrate
```

---

## Kafka Connection Issues

### Problem: "Connection to node -1 could not be established"

**Symptoms:**
```
org.apache.kafka.common.errors.TimeoutException: Failed to update metadata after 60000 ms.
```

**Solution:**

1. Verify Kafka is running:
```bash
docker-compose ps kafka zookeeper
```

2. Check Kafka logs:
```bash
docker-compose logs kafka
```

3. Test Kafka connectivity:
```bash
# List topics
docker exec -it ecommerce-kafka kafka-topics --list --bootstrap-server localhost:9092

# Create test topic
docker exec -it ecommerce-kafka kafka-topics --create --topic test --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

4. Verify bootstrap servers configuration:
```yaml
# application.yml
spring:
  kafka:
    bootstrap-servers: localhost:9092
```

5. If using Docker, use service name:
```yaml
spring:
  kafka:
    bootstrap-servers: kafka:29092
```

### Problem: Messages not being consumed

**Symptoms:**
- Producer sends messages successfully
- Consumer doesn't receive messages
- No errors in logs

**Diagnosis:**

1. Check Kafka UI:
```
http://localhost:8080
```

2. Verify topic exists and has messages:
```bash
docker exec -it ecommerce-kafka kafka-topics --describe --topic order.created --bootstrap-server localhost:9092

docker exec -it ecommerce-kafka kafka-console-consumer --topic order.created --from-beginning --bootstrap-server localhost:9092
```

**Solution:**

1. Check consumer group:
```bash
docker exec -it ecommerce-kafka kafka-consumer-groups --list --bootstrap-server localhost:9092

docker exec -it ecommerce-kafka kafka-consumer-groups --describe --group inventory-service-group --bootstrap-server localhost:9092
```

2. Verify consumer configuration:
```yaml
spring:
  kafka:
    consumer:
      group-id: inventory-service-group
      auto-offset-reset: earliest
```

3. Check for consumer errors:
```bash
# Enable debug logging
logging:
  level:
    org.apache.kafka: DEBUG
```

4. Reset consumer offset:
```bash
docker exec -it ecommerce-kafka kafka-consumer-groups --reset-offsets --group inventory-service-group --topic order.created --to-earliest --execute --bootstrap-server localhost:9092
```

### Problem: Kafka broker not available

**Symptoms:**
```
org.apache.kafka.common.errors.BrokerNotAvailableException: Broker may not be available.
```

**Solution:**

1. Restart Kafka and Zookeeper:
```bash
docker-compose restart zookeeper
sleep 10
docker-compose restart kafka
```

2. Check Zookeeper connection:
```bash
docker-compose logs zookeeper | grep -i error
```

3. Verify Kafka configuration:
```bash
docker exec -it ecommerce-kafka cat /etc/kafka/server.properties
```

4. Clean Kafka data (WARNING: deletes all messages):
```bash
docker-compose down
docker volume rm ecommerce-microservices-platform_kafka-data
docker-compose up -d
```

---

## Docker and Docker Compose Issues

### Problem: "Cannot connect to Docker daemon"

**Symptoms:**
```
Cannot connect to the Docker daemon at unix:///var/run/docker.sock. Is the docker daemon running?
```

**Solution:**

1. Start Docker Desktop (macOS/Windows)
2. Or start Docker service (Linux):
```bash
sudo systemctl start docker
sudo systemctl enable docker
```

3. Verify Docker is running:
```bash
docker info
docker ps
```

### Problem: "No space left on device"

**Symptoms:**
```
Error response from daemon: no space left on device
```

**Solution:**

1. Check Docker disk usage:
```bash
docker system df
```

2. Clean up unused resources:
```bash
# Remove stopped containers
docker container prune

# Remove unused images
docker image prune -a

# Remove unused volumes
docker volume prune

# Remove everything (WARNING: deletes all data)
docker system prune -a --volumes
```

3. Increase Docker disk space:
   - Docker Desktop: Preferences → Resources → Disk image size

### Problem: Container keeps restarting

**Symptoms:**
```bash
docker-compose ps
# Shows container status as "Restarting"
```

**Solution:**

1. Check container logs:
```bash
docker-compose logs -f product-service
```

2. Check exit code:
```bash
docker inspect product-service --format='{{.State.ExitCode}}'
```

3. Common exit codes:
   - `137`: Out of memory (OOM killed)
   - `139`: Segmentation fault
   - `1`: General error

4. Increase memory limit:
```yaml
# docker-compose.yml
services:
  product-service:
    mem_limit: 1g
    memswap_limit: 1g
```

5. Check health check:
```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8081/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 3
  start_period: 40s
```

### Problem: "Network not found"

**Symptoms:**
```
ERROR: Network ecommerce-network declared as external, but could not be found.
```

**Solution:**

1. Create the network:
```bash
docker network create ecommerce-network
```

2. Or remove external declaration:
```yaml
# docker-compose.yml
networks:
  default:
    # Remove: external: true
```

3. Let Docker Compose create it:
```bash
docker-compose up -d
```

---

## Build and Compilation Errors

### Problem: Maven build fails with "Cannot resolve dependencies"

**Symptoms:**
```
[ERROR] Failed to execute goal on project product-service: Could not resolve dependencies
```

**Solution:**

1. Clean Maven cache:
```bash
mvn clean
rm -rf ~/.m2/repository
```

2. Update dependencies:
```bash
mvn clean install -U
```

3. Check parent POM:
```bash
cd shared-libraries
mvn clean install
cd ..
mvn clean install
```

4. Verify Maven settings:
```bash
mvn -version
cat ~/.m2/settings.xml
```

### Problem: "Package does not exist" compilation error

**Symptoms:**
```
[ERROR] /path/to/ProductService.java:[10,32] package com.ecommerce.shared.dto does not exist
```

**Solution:**

1. Build shared libraries first:
```bash
cd shared-libraries
mvn clean install
```

2. Verify shared library version:
```xml
<!-- pom.xml -->
<dependency>
    <groupId>com.ecommerce</groupId>
    <artifactId>shared-common</artifactId>
    <version>1.0.0</version>
</dependency>
```

3. Check local Maven repository:
```bash
ls -la ~/.m2/repository/com/ecommerce/shared-common/
```

### Problem: Docker build fails

**Symptoms:**
```
ERROR [internal] load metadata for docker.io/library/openjdk:17-jdk-slim
```

**Solution:**

1. Check Docker Hub connectivity:
```bash
docker pull openjdk:17-jdk-slim
```

2. Use alternative base image:
```dockerfile
FROM eclipse-temurin:17-jdk-alpine
```

3. Build with no cache:
```bash
docker build --no-cache -t product-service:latest .
```

4. Check Dockerfile syntax:
```bash
docker build --progress=plain -t product-service:latest .
```

---

## Test Failures

### Problem: Unit tests fail

**Symptoms:**
```
[ERROR] Tests run: 10, Failures: 2, Errors: 0, Skipped: 0
```

**Solution:**

1. Run specific test:
```bash
mvn test -Dtest=ProductServiceTest
```

2. Run with debug output:
```bash
mvn test -X
```

3. Check test reports:
```bash
cat target/surefire-reports/TEST-*.xml
```

4. Common issues:
   - Database not available for integration tests
   - Kafka not available
   - Test data conflicts

5. Use test containers:
```java
@Testcontainers
public class ProductServiceIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:14");
}
```

### Problem: Property-based tests fail

**Symptoms:**
```
Property [productCatalogCompleteness] failed with seed 1234567890
```

**Solution:**

1. Check jqwik database:
```bash
cat .jqwik-database
```

2. Run with specific seed:
```bash
mvn test -Djqwik.seed=1234567890
```

3. Increase iterations:
```bash
mvn test -Djqwik.tries=1000
```

4. Enable shrinking:
```java
@Property(shrinking = ShrinkingMode.FULL)
void myProperty(@ForAll List<Product> products) {
    // test
}
```

5. Check generator constraints:
```java
@Provide
Arbitrary<Product> products() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofMinLength(1),
        Arbitraries.doubles().greaterOrEqual(0.01)
    ).as((name, price) -> new Product(name, price));
}
```

### Problem: Integration tests timeout

**Symptoms:**
```
org.junit.jupiter.api.extension.TestInstantiationException: TestContainers startup timeout
```

**Solution:**

1. Increase timeout:
```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:14")
    .withStartupTimeout(Duration.ofMinutes(5));
```

2. Check Docker resources:
```bash
docker stats
```

3. Pull images beforehand:
```bash
docker pull postgres:14
docker pull confluentinc/cp-kafka:latest
```

4. Use lighter images:
```java
new PostgreSQLContainer<>("postgres:14-alpine")
```

---

## API and Network Issues

### Problem: "Connection refused" when calling API

**Symptoms:**
```bash
curl http://localhost:8081/api/products
curl: (7) Failed to connect to localhost port 8081: Connection refused
```

**Solution:**

1. Verify service is running:
```bash
ps aux | grep product-service
# or
docker-compose ps product-service
```

2. Check service logs:
```bash
docker-compose logs product-service | grep "Started"
```

3. Verify port binding:
```bash
netstat -an | grep 8081
```

4. Test health endpoint:
```bash
curl http://localhost:8081/actuator/health
```

### Problem: API returns 404 Not Found

**Symptoms:**
```bash
curl http://localhost:8081/api/products
{"status":404,"error":"Not Found"}
```

**Solution:**

1. Check controller mapping:
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {
    // ...
}
```

2. Verify component scanning:
```java
@SpringBootApplication
@ComponentScan(basePackages = "com.ecommerce.product")
public class ProductServiceApplication {
    // ...
}
```

3. Check application context:
```bash
curl http://localhost:8081/actuator/mappings | jq
```

4. Enable request logging:
```yaml
logging:
  level:
    org.springframework.web: DEBUG
```

### Problem: API returns 500 Internal Server Error

**Symptoms:**
```bash
curl http://localhost:8081/api/products/1
{"status":500,"error":"Internal Server Error"}
```

**Solution:**

1. Check service logs:
```bash
docker-compose logs -f product-service
```

2. Look for stack traces:
```
java.lang.NullPointerException
    at com.ecommerce.product.service.ProductService.getProduct(ProductService.java:45)
```

3. Enable detailed error messages (dev only):
```yaml
server:
  error:
    include-message: always
    include-stacktrace: always
```

4. Check database connection:
```bash
curl http://localhost:8081/actuator/health | jq '.components.db'
```

### Problem: Slow API response times

**Symptoms:**
- API calls take > 5 seconds
- Timeouts occur frequently

**Solution:**

1. Check database query performance:
```sql
-- Enable query logging
ALTER DATABASE productdb SET log_statement = 'all';

-- Check slow queries
SELECT * FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;
```

2. Add database indexes:
```sql
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_category ON products(category_id);
```

3. Enable connection pooling:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
```

4. Check for N+1 queries:
```java
@OneToMany(fetch = FetchType.LAZY)
@BatchSize(size = 10)
private List<OrderItem> items;
```

5. Add caching:
```java
@Cacheable("products")
public Product getProduct(Long id) {
    return productRepository.findById(id);
}
```

---

## AWS Deployment Issues

### Problem: ECS task fails to start

**Symptoms:**
```
Task stopped at: 2024-01-20 12:00:00 UTC
Stopped reason: Essential container in task exited
```

**Solution:**

1. Check task logs:
```bash
aws logs tail /ecs/product-service-dev --follow
```

2. Describe task:
```bash
aws ecs describe-tasks \
  --cluster ecommerce-microservices-dev \
  --tasks <task-arn>
```

3. Common issues:
   - Docker image not found in ECR
   - Insufficient memory/CPU
   - Environment variables missing
   - Security group blocking traffic

4. Verify ECR image:
```bash
aws ecr describe-images \
  --repository-name product-service \
  --image-ids imageTag=latest
```

5. Check task definition:
```bash
aws ecs describe-task-definition \
  --task-definition product-service-dev
```

### Problem: Service won't stabilize

**Symptoms:**
```
Service product-service-dev did not stabilize
```

**Solution:**

1. Check service events:
```bash
aws ecs describe-services \
  --cluster ecommerce-microservices-dev \
  --services product-service-dev \
  --query 'services[0].events[:10]'
```

2. Check target group health:
```bash
aws elbv2 describe-target-health \
  --target-group-arn <target-group-arn>
```

3. Verify health check settings:
```hcl
# Terraform
health_check {
  path                = "/actuator/health"
  healthy_threshold   = 2
  unhealthy_threshold = 3
  timeout             = 5
  interval            = 30
}
```

4. Check security groups:
```bash
aws ec2 describe-security-groups \
  --group-ids <security-group-id>
```

5. Test connectivity from task:
```bash
aws ecs execute-command \
  --cluster ecommerce-microservices-dev \
  --task <task-id> \
  --container product-service \
  --interactive \
  --command "/bin/bash"

# Inside container:
curl http://localhost:8081/actuator/health
```

### Problem: RDS connection timeout

**Symptoms:**
```
com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
```

**Solution:**

1. Check security group rules:
```bash
aws ec2 describe-security-groups \
  --group-ids <rds-security-group-id>
```

2. Verify inbound rules allow ECS tasks:
```
Type: PostgreSQL
Protocol: TCP
Port: 5432
Source: <ecs-security-group-id>
```

3. Check RDS endpoint:
```bash
aws rds describe-db-instances \
  --db-instance-identifier ecommerce-product-db-dev \
  --query 'DBInstances[0].Endpoint'
```

4. Test connection from ECS task:
```bash
# From ECS task
nc -zv <rds-endpoint> 5432
```

### Problem: Terraform apply fails

**Symptoms:**
```
Error: Error creating ECS service: InvalidParameterException: Unable to assume role
```

**Solution:**

1. Check IAM permissions:
```bash
aws sts get-caller-identity
```

2. Verify IAM role trust policy:
```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Principal": {
      "Service": "ecs-tasks.amazonaws.com"
    },
    "Action": "sts:AssumeRole"
  }]
}
```

3. Check Terraform state:
```bash
terraform show
terraform state list
```

4. Refresh state:
```bash
terraform refresh -var-file=environments/dev/terraform.tfvars
```

5. Import existing resources:
```bash
terraform import aws_ecs_service.product ecommerce-microservices-dev/product-service-dev
```

---

## Performance Problems

### Problem: High CPU usage

**Symptoms:**
- Service becomes unresponsive
- CPU usage > 80%

**Solution:**

1. Check CPU metrics:
```bash
docker stats
# or
aws cloudwatch get-metric-statistics \
  --namespace AWS/ECS \
  --metric-name CPUUtilization \
  --dimensions Name=ServiceName,Value=product-service-dev
```

2. Profile application:
```bash
# Enable JMX
java -Dcom.sun.management.jmxremote -jar app.jar

# Use VisualVM or JProfiler
```

3. Check for infinite loops:
```bash
# Thread dump
jstack <pid>
```

4. Optimize code:
   - Add caching
   - Reduce database queries
   - Use async processing
   - Implement pagination

### Problem: High memory usage

**Symptoms:**
- OutOfMemoryError
- Container killed by OOM killer

**Solution:**

1. Check memory usage:
```bash
docker stats
```

2. Increase heap size:
```bash
java -Xmx1g -Xms512m -jar app.jar
```

3. Analyze heap dump:
```bash
# Generate heap dump
jmap -dump:format=b,file=heap.bin <pid>

# Analyze with Eclipse MAT
```

4. Check for memory leaks:
   - Unclosed connections
   - Static collections growing
   - Event listeners not removed

5. Tune garbage collection:
```bash
java -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -jar app.jar
```

### Problem: Database connection pool exhausted

**Symptoms:**
```
HikariPool-1 - Connection is not available, request timed out after 30000ms
```

**Solution:**

1. Increase pool size:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
```

2. Check for connection leaks:
```java
// Always use try-with-resources
try (Connection conn = dataSource.getConnection()) {
    // use connection
}
```

3. Monitor pool metrics:
```bash
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active
```

4. Reduce connection timeout:
```yaml
spring:
  datasource:
    hikari:
      connection-timeout: 20000
```

---

## Data Consistency Issues

### Problem: Inventory not updating after payment

**Symptoms:**
- Payment succeeds
- Order status updates
- Inventory remains reserved

**Diagnosis:**

1. Check Kafka messages:
```bash
# View payment.success messages
docker exec -it ecommerce-kafka kafka-console-consumer \
  --topic payment.success \
  --from-beginning \
  --bootstrap-server localhost:9092
```

2. Check consumer logs:
```bash
docker-compose logs inventory-service | grep "payment.success"
```

**Solution:**

1. Verify consumer is running:
```bash
docker-compose ps inventory-service
```

2. Check consumer group lag:
```bash
docker exec -it ecommerce-kafka kafka-consumer-groups \
  --describe \
  --group inventory-service-group \
  --bootstrap-server localhost:9092
```

3. Reset consumer offset:
```bash
docker exec -it ecommerce-kafka kafka-consumer-groups \
  --reset-offsets \
  --group inventory-service-group \
  --topic payment.success \
  --to-earliest \
  --execute \
  --bootstrap-server localhost:9092
```

4. Check for consumer errors:
```bash
docker-compose logs inventory-service | grep -i error
```

### Problem: Duplicate order processing

**Symptoms:**
- Same order processed multiple times
- Inventory over-reserved
- Multiple notifications sent

**Solution:**

1. Implement idempotency:
```java
@Transactional
public void processOrder(OrderCreatedEvent event) {
    // Check if already processed
    if (processedEvents.contains(event.getEventId())) {
        log.info("Event already processed: {}", event.getEventId());
        return;
    }
    
    // Process order
    // ...
    
    // Mark as processed
    processedEvents.add(event.getEventId());
}
```

2. Use database constraints:
```sql
CREATE UNIQUE INDEX idx_reservations_order_id ON reservations(order_id);
```

3. Enable Kafka exactly-once semantics:
```yaml
spring:
  kafka:
    producer:
      acks: all
      enable-idempotence: true
    consumer:
      enable-auto-commit: false
      isolation-level: read_committed
```

### Problem: Stale data in cache

**Symptoms:**
- UI shows old product prices
- Inventory levels incorrect
- Order status not updated

**Solution:**

1. Clear cache:
```bash
curl -X POST http://localhost:8081/actuator/caches/products
```

2. Reduce cache TTL:
```java
@Cacheable(value = "products", unless = "#result == null")
@CacheEvict(value = "products", allEntries = true)
public Product updateProduct(Product product) {
    return productRepository.save(product);
}
```

3. Use cache invalidation events:
```java
@EventListener
public void handleInventoryUpdate(InventoryUpdatedEvent event) {
    cacheManager.getCache("products").evict(event.getProductId());
}
```

---

## Getting Help

If you're still experiencing issues:

1. **Check logs**: Always start with service logs
2. **Search issues**: Check GitHub issues for similar problems
3. **Enable debug logging**: Get more detailed information
4. **Isolate the problem**: Test components individually
5. **Ask for help**: Provide logs, configuration, and steps to reproduce

### Useful Commands

```bash
# View all service logs
docker-compose logs -f

# Check service health
for port in 8081 8082 8083 8084 8085; do
  echo "Port $port:"
  curl -s http://localhost:$port/actuator/health | jq '.status'
done

# Check database connectivity
for port in 5432 5433 5434 5435 5436; do
  echo "Port $port:"
  pg_isready -h localhost -p $port
done

# Check Kafka topics
docker exec -it ecommerce-kafka kafka-topics --list --bootstrap-server localhost:9092

# Monitor resource usage
docker stats --no-stream
```

---

**Last Updated**: January 2024
