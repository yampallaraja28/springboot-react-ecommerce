# Monitoring and Observability Guide

Comprehensive guide for monitoring the e-commerce microservices platform.

## Table of Contents

1. [Overview](#overview)
2. [Local Development Monitoring](#local-development-monitoring)
3. [AWS CloudWatch Monitoring](#aws-cloudwatch-monitoring)
4. [Application Metrics](#application-metrics)
5. [Distributed Tracing](#distributed-tracing)
6. [Log Aggregation](#log-aggregation)
7. [Alerting](#alerting)
8. [Dashboards](#dashboards)
9. [Performance Monitoring](#performance-monitoring)
10. [Business Metrics](#business-metrics)

---

## Overview

The platform uses multiple monitoring tools and strategies:

- **Spring Boot Actuator**: Application health and metrics
- **Kafka UI**: Kafka cluster and message monitoring
- **AWS CloudWatch**: Infrastructure and application monitoring
- **AWS X-Ray**: Distributed tracing
- **PostgreSQL Logs**: Database query monitoring
- **Custom Metrics**: Business-specific metrics

---

## Local Development Monitoring

### Spring Boot Actuator

All services expose Actuator endpoints for monitoring.

**Available Endpoints:**

```bash
# Health check
curl http://localhost:8081/actuator/health

# Detailed health with components
curl http://localhost:8081/actuator/health | jq

# Application info
curl http://localhost:8081/actuator/info

# Metrics list
curl http://localhost:8081/actuator/metrics

# Specific metric
curl http://localhost:8081/actuator/metrics/jvm.memory.used

# Environment properties
curl http://localhost:8081/actuator/env

# Thread dump
curl http://localhost:8081/actuator/threaddump

# Heap dump (downloads file)
curl http://localhost:8081/actuator/heapdump -o heapdump.hprof

# HTTP trace
curl http://localhost:8081/actuator/httptrace

# Loggers configuration
curl http://localhost:8081/actuator/loggers

# Change log level at runtime
curl -X POST http://localhost:8081/actuator/loggers/com.ecommerce.product \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel":"DEBUG"}'
```

**Health Check Response:**

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 500000000000,
        "free": 250000000000,
        "threshold": 10485760
      }
    },
    "kafka": {
      "status": "UP",
      "details": {
        "clusterId": "kafka-cluster-1"
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### Kafka UI

Monitor Kafka topics, messages, and consumer groups.

**Access:** http://localhost:8080

**Features:**
- View all topics and partitions
- Browse messages in topics
- Monitor consumer groups and lag
- View broker information
- Create and delete topics

**Monitoring Consumer Lag:**

1. Navigate to "Consumers" tab
2. Select consumer group (e.g., `inventory-service-group`)
3. View lag per partition
4. Check last commit time

**Viewing Messages:**

1. Navigate to "Topics" tab
2. Select topic (e.g., `order.created`)
3. Click "Messages"
4. View message content, headers, and metadata

### Database Monitoring

**PostgreSQL Query Logging:**

```bash
# Connect to database
docker exec -it ecommerce-product-db psql -U postgres -d productdb

# Enable query logging
ALTER DATABASE productdb SET log_statement = 'all';

# View slow queries
SELECT query, calls, total_exec_time, mean_exec_time
FROM pg_stat_statements
ORDER BY mean_exec_time DESC
LIMIT 10;

# View active connections
SELECT * FROM pg_stat_activity WHERE state = 'active';

# View database size
SELECT pg_size_pretty(pg_database_size('productdb'));

# View table sizes
SELECT schemaname, tablename,
       pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

**Connection Pool Monitoring:**

```bash
# HikariCP metrics
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active
curl http://localhost:8081/actuator/metrics/hikaricp.connections.idle
curl http://localhost:8081/actuator/metrics/hikaricp.connections.pending
curl http://localhost:8081/actuator/metrics/hikaricp.connections.timeout
```

### Docker Container Monitoring

```bash
# Real-time resource usage
docker stats

# Specific container
docker stats product-service

# Container logs
docker-compose logs -f product-service

# Last 100 lines
docker-compose logs --tail=100 product-service

# Follow logs with timestamp
docker-compose logs -f -t product-service

# Container inspect
docker inspect product-service

# Container processes
docker top product-service
```

---

## AWS CloudWatch Monitoring

### CloudWatch Metrics

**ECS Service Metrics:**

```bash
# CPU utilization
aws cloudwatch get-metric-statistics \
  --namespace AWS/ECS \
  --metric-name CPUUtilization \
  --dimensions Name=ServiceName,Value=product-service-dev Name=ClusterName,Value=ecommerce-microservices-dev \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Average

# Memory utilization
aws cloudwatch get-metric-statistics \
  --namespace AWS/ECS \
  --metric-name MemoryUtilization \
  --dimensions Name=ServiceName,Value=product-service-dev Name=ClusterName,Value=ecommerce-microservices-dev \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Average
```

**RDS Metrics:**

```bash
# Database connections
aws cloudwatch get-metric-statistics \
  --namespace AWS/RDS \
  --metric-name DatabaseConnections \
  --dimensions Name=DBInstanceIdentifier,Value=ecommerce-product-db-dev \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Average

# CPU utilization
aws cloudwatch get-metric-statistics \
  --namespace AWS/RDS \
  --metric-name CPUUtilization \
  --dimensions Name=DBInstanceIdentifier,Value=ecommerce-product-db-dev \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Average
```

**ALB Metrics:**

```bash
# Request count
aws cloudwatch get-metric-statistics \
  --namespace AWS/ApplicationELB \
  --metric-name RequestCount \
  --dimensions Name=LoadBalancer,Value=app/ecommerce-alb-dev/1234567890 \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Sum

# Target response time
aws cloudwatch get-metric-statistics \
  --namespace AWS/ApplicationELB \
  --metric-name TargetResponseTime \
  --dimensions Name=LoadBalancer,Value=app/ecommerce-alb-dev/1234567890 \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Average

# HTTP 5xx errors
aws cloudwatch get-metric-statistics \
  --namespace AWS/ApplicationELB \
  --metric-name HTTPCode_Target_5XX_Count \
  --dimensions Name=LoadBalancer,Value=app/ecommerce-alb-dev/1234567890 \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z \
  --period 300 \
  --statistics Sum
```

### CloudWatch Logs

**View Logs:**

```bash
# Tail logs
aws logs tail /ecs/product-service-dev --follow

# Filter logs
aws logs tail /ecs/product-service-dev --filter-pattern "ERROR"

# Specific time range
aws logs tail /ecs/product-service-dev \
  --since 1h \
  --until 30m

# Export logs
aws logs create-export-task \
  --log-group-name /ecs/product-service-dev \
  --from 1642684800000 \
  --to 1642771200000 \
  --destination s3-bucket-name \
  --destination-prefix logs/product-service
```

**Log Insights Queries:**

```bash
# Query logs
aws logs start-query \
  --log-group-name /ecs/product-service-dev \
  --start-time 1642684800 \
  --end-time 1642771200 \
  --query-string 'fields @timestamp, @message | filter @message like /ERROR/ | sort @timestamp desc | limit 20'

# Get query results
aws logs get-query-results --query-id <query-id>
```

**Common Log Insights Queries:**

```sql
-- Error count by service
fields @timestamp, @message
| filter @message like /ERROR/
| stats count() by bin(5m)

-- Slow requests (> 1 second)
fields @timestamp, @message
| filter @message like /duration/
| parse @message /duration=(?<duration>\d+)/
| filter duration > 1000
| sort duration desc

-- Top error messages
fields @timestamp, @message
| filter @message like /ERROR/
| stats count() by @message
| sort count desc
| limit 10

-- Request rate
fields @timestamp
| filter @message like /GET|POST|PUT|DELETE/
| stats count() by bin(1m)
```

### CloudWatch Alarms

**Create Alarms:**

```bash
# High CPU alarm
aws cloudwatch put-metric-alarm \
  --alarm-name product-service-high-cpu \
  --alarm-description "Alert when CPU exceeds 80%" \
  --metric-name CPUUtilization \
  --namespace AWS/ECS \
  --statistic Average \
  --period 300 \
  --threshold 80 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2 \
  --dimensions Name=ServiceName,Value=product-service-dev Name=ClusterName,Value=ecommerce-microservices-dev \
  --alarm-actions arn:aws:sns:us-east-1:123456789:ecommerce-alarms

# High error rate alarm
aws cloudwatch put-metric-alarm \
  --alarm-name product-service-high-errors \
  --alarm-description "Alert when error rate exceeds 5%" \
  --metric-name HTTPCode_Target_5XX_Count \
  --namespace AWS/ApplicationELB \
  --statistic Sum \
  --period 60 \
  --threshold 10 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2 \
  --alarm-actions arn:aws:sns:us-east-1:123456789:ecommerce-alarms

# Database connection alarm
aws cloudwatch put-metric-alarm \
  --alarm-name product-db-high-connections \
  --alarm-description "Alert when connections exceed 80" \
  --metric-name DatabaseConnections \
  --namespace AWS/RDS \
  --statistic Average \
  --period 300 \
  --threshold 80 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2 \
  --dimensions Name=DBInstanceIdentifier,Value=ecommerce-product-db-dev \
  --alarm-actions arn:aws:sns:us-east-1:123456789:ecommerce-alarms
```

---

## Application Metrics

### Custom Metrics

**Micrometer Integration:**

```java
@Service
public class ProductService {
    private final MeterRegistry meterRegistry;
    private final Counter productViewCounter;
    private final Timer productSearchTimer;
    
    public ProductService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.productViewCounter = Counter.builder("product.views")
            .description("Number of product views")
            .tag("service", "product")
            .register(meterRegistry);
        this.productSearchTimer = Timer.builder("product.search.duration")
            .description("Product search duration")
            .register(meterRegistry);
    }
    
    public Product getProduct(Long id) {
        productViewCounter.increment();
        return productRepository.findById(id);
    }
    
    public List<Product> searchProducts(String query) {
        return productSearchTimer.record(() -> {
            return productRepository.search(query);
        });
    }
}
```

**View Custom Metrics:**

```bash
# List all metrics
curl http://localhost:8081/actuator/metrics

# View custom metric
curl http://localhost:8081/actuator/metrics/product.views
curl http://localhost:8081/actuator/metrics/product.search.duration
```

### Prometheus Integration

**Enable Prometheus Endpoint:**

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

**Scrape Metrics:**

```bash
# Prometheus format
curl http://localhost:8081/actuator/prometheus
```

**Prometheus Configuration:**

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'product-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['product-service:8081']
  - job_name: 'order-service'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['order-service:8082']
```

---

## Distributed Tracing

### AWS X-Ray

**Enable X-Ray:**

```xml
<!-- pom.xml -->
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-xray-recorder-sdk-spring</artifactId>
</dependency>
```

```java
@Configuration
public class XRayConfig {
    @Bean
    public Filter TracingFilter() {
        return new AWSXRayServletFilter("product-service");
    }
}
```

**View Traces:**

```bash
# AWS Console: X-Ray → Traces
# Or use AWS CLI
aws xray get-trace-summaries \
  --start-time 2024-01-20T00:00:00Z \
  --end-time 2024-01-20T23:59:59Z

# Get specific trace
aws xray batch-get-traces --trace-ids <trace-id>
```

**Service Map:**

1. Go to AWS Console → X-Ray → Service Map
2. View service dependencies
3. Identify bottlenecks and errors
4. Analyze latency distribution

### Correlation IDs

**Add Correlation ID to Logs:**

```java
@Component
public class CorrelationIdFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
```

```xml
<!-- logback.xml -->
<pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} [%X{correlationId}] - %msg%n</pattern>
```

**Propagate Correlation ID:**

```java
@Component
public class RestTemplateInterceptor implements ClientHttpRequestInterceptor {
    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) {
        String correlationId = MDC.get("correlationId");
        if (correlationId != null) {
            request.getHeaders().add("X-Correlation-ID", correlationId);
        }
        return execution.execute(request, body);
    }
}
```

---

## Log Aggregation

### Structured Logging

**JSON Logging:**

```xml
<!-- pom.xml -->
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
</dependency>
```

```xml
<!-- logback.xml -->
<appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
    <encoder class="net.logstash.logback.encoder.LogstashEncoder">
        <includeMdcKeyName>correlationId</includeMdcKeyName>
        <includeMdcKeyName>userId</includeMdcKeyName>
    </encoder>
</appender>
```

**Log Example:**

```json
{
  "@timestamp": "2024-01-20T12:00:00.000Z",
  "level": "INFO",
  "logger": "com.ecommerce.product.service.ProductService",
  "message": "Product retrieved successfully",
  "correlationId": "abc-123-def-456",
  "userId": "customer-123",
  "productId": 1,
  "duration": 45
}
```

### Log Levels

**Configure Log Levels:**

```yaml
# application.yml
logging:
  level:
    root: INFO
    com.ecommerce: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

**Change at Runtime:**

```bash
curl -X POST http://localhost:8081/actuator/loggers/com.ecommerce.product \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel":"DEBUG"}'
```

---

## Alerting

### SNS Notifications

**Subscribe to Alerts:**

```bash
# Subscribe email
aws sns subscribe \
  --topic-arn arn:aws:sns:us-east-1:123456789:ecommerce-alarms \
  --protocol email \
  --notification-endpoint your-email@example.com

# Subscribe SMS
aws sns subscribe \
  --topic-arn arn:aws:sns:us-east-1:123456789:ecommerce-alarms \
  --protocol sms \
  --notification-endpoint +1234567890

# Subscribe Lambda
aws sns subscribe \
  --topic-arn arn:aws:sns:us-east-1:123456789:ecommerce-alarms \
  --protocol lambda \
  --notification-endpoint arn:aws:lambda:us-east-1:123456789:function:alert-handler
```

### Alert Types

**Critical Alerts:**
- Service down (health check failing)
- Database connection failure
- High error rate (> 5%)
- CPU > 90% for 5 minutes
- Memory > 90% for 5 minutes

**Warning Alerts:**
- CPU > 80% for 10 minutes
- Memory > 80% for 10 minutes
- Disk space < 20%
- High response time (> 2 seconds)
- Consumer lag > 1000 messages

**Info Alerts:**
- Deployment started
- Deployment completed
- Auto-scaling event
- Configuration change

---

## Dashboards

### CloudWatch Dashboard

**Create Dashboard:**

```bash
aws cloudwatch put-dashboard \
  --dashboard-name ecommerce-dev \
  --dashboard-body file://dashboard.json
```

**Dashboard Configuration:**

```json
{
  "widgets": [
    {
      "type": "metric",
      "properties": {
        "metrics": [
          ["AWS/ECS", "CPUUtilization", {"stat": "Average"}],
          [".", "MemoryUtilization", {"stat": "Average"}]
        ],
        "period": 300,
        "stat": "Average",
        "region": "us-east-1",
        "title": "ECS Service Metrics"
      }
    },
    {
      "type": "metric",
      "properties": {
        "metrics": [
          ["AWS/ApplicationELB", "RequestCount", {"stat": "Sum"}],
          [".", "TargetResponseTime", {"stat": "Average"}]
        ],
        "period": 60,
        "stat": "Average",
        "region": "us-east-1",
        "title": "Load Balancer Metrics"
      }
    }
  ]
}
```

### Grafana Dashboard

**Prometheus + Grafana Setup:**

```yaml
# docker-compose.yml
services:
  prometheus:
    image: prom/prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
  
  grafana:
    image: grafana/grafana
    ports:
      - "3001:3000"
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
```

**Access Grafana:**
- URL: http://localhost:3001
- Username: admin
- Password: admin

**Import Dashboards:**
1. Go to Dashboards → Import
2. Use dashboard ID: 4701 (JVM Micrometer)
3. Use dashboard ID: 11378 (Spring Boot Statistics)

---

## Performance Monitoring

### JVM Metrics

```bash
# Heap memory
curl http://localhost:8081/actuator/metrics/jvm.memory.used
curl http://localhost:8081/actuator/metrics/jvm.memory.max

# Garbage collection
curl http://localhost:8081/actuator/metrics/jvm.gc.pause
curl http://localhost:8081/actuator/metrics/jvm.gc.memory.allocated

# Threads
curl http://localhost:8081/actuator/metrics/jvm.threads.live
curl http://localhost:8081/actuator/metrics/jvm.threads.peak
```

### HTTP Metrics

```bash
# Request count
curl http://localhost:8081/actuator/metrics/http.server.requests

# Response time
curl http://localhost:8081/actuator/metrics/http.server.requests?tag=uri:/api/products

# Error rate
curl http://localhost:8081/actuator/metrics/http.server.requests?tag=status:500
```

### Database Metrics

```bash
# Connection pool
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active
curl http://localhost:8081/actuator/metrics/hikaricp.connections.idle

# Query performance
curl http://localhost:8081/actuator/metrics/spring.data.repository.invocations
```

---

## Business Metrics

### Order Metrics

```java
@Service
public class OrderMetricsService {
    private final MeterRegistry registry;
    
    public void recordOrderCreated(Order order) {
        registry.counter("orders.created",
            "status", order.getStatus(),
            "customerId", order.getCustomerId()
        ).increment();
        
        registry.gauge("orders.total.amount",
            Tags.of("customerId", order.getCustomerId()),
            order.getTotalAmount()
        );
    }
    
    public void recordOrderProcessingTime(long duration) {
        registry.timer("orders.processing.time").record(duration, TimeUnit.MILLISECONDS);
    }
}
```

### Inventory Metrics

```java
@Service
public class InventoryMetricsService {
    private final MeterRegistry registry;
    
    public void recordStockLevel(Long productId, int quantity) {
        registry.gauge("inventory.stock.level",
            Tags.of("productId", productId.toString()),
            quantity
        );
    }
    
    public void recordLowStockAlert(Long productId) {
        registry.counter("inventory.low.stock.alerts",
            "productId", productId.toString()
        ).increment();
    }
}
```

### Payment Metrics

```java
@Service
public class PaymentMetricsService {
    private final MeterRegistry registry;
    
    public void recordPaymentAttempt(String status) {
        registry.counter("payments.attempts",
            "status", status
        ).increment();
    }
    
    public void recordPaymentAmount(double amount, String status) {
        registry.summary("payments.amount",
            "status", status
        ).record(amount);
    }
}
```

---

## Best Practices

1. **Use Structured Logging**: JSON format for easy parsing
2. **Add Correlation IDs**: Track requests across services
3. **Monitor Business Metrics**: Not just technical metrics
4. **Set Appropriate Thresholds**: Avoid alert fatigue
5. **Create Runbooks**: Document response procedures
6. **Regular Reviews**: Review and update dashboards
7. **Test Alerts**: Verify alerting works correctly
8. **Monitor Costs**: Track CloudWatch and monitoring costs

---

**Last Updated**: January 2024
