# Docker Setup Guide

This guide explains how to run the E-commerce Microservices Platform using Docker and Docker Compose.

## Prerequisites

- Docker 20.10 or higher
- Docker Compose 2.0 or higher
- At least 8GB of RAM allocated to Docker
- At least 20GB of free disk space

## Quick Start

### 1. Start Infrastructure Only (Databases + Kafka)

To start only the infrastructure services (PostgreSQL databases and Kafka):

```bash
docker-compose up -d product-db order-db inventory-db payment-db notification-db zookeeper kafka kafka-ui
```

This is useful when you want to run microservices locally (outside Docker) for development.

### 2. Start Everything (Infrastructure + Microservices)

To build and start all services:

```bash
docker-compose up --build
```

Or to run in detached mode:

```bash
docker-compose up --build -d
```

### 3. Start Specific Services

To start only specific services:

```bash
docker-compose up product-service order-service
```

## Service Ports

### Microservices
- **Product Service**: http://localhost:8081
- **Order Service**: http://localhost:8082
- **Inventory Service**: http://localhost:8083
- **Payment Service**: http://localhost:8084
- **Notification Service**: http://localhost:8085

### Infrastructure
- **Kafka**: localhost:9092
- **Kafka UI**: http://localhost:8080
- **Product DB**: localhost:5432
- **Order DB**: localhost:5433
- **Inventory DB**: localhost:5434
- **Payment DB**: localhost:5435
- **Notification DB**: localhost:5436

### Health Checks

Each microservice exposes health check endpoints:

```bash
curl http://localhost:8081/actuator/health  # Product Service
curl http://localhost:8082/actuator/health  # Order Service
curl http://localhost:8083/actuator/health  # Inventory Service
curl http://localhost:8084/actuator/health  # Payment Service
curl http://localhost:8085/actuator/health  # Notification Service
```

## Docker Commands

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f product-service

# Last 100 lines
docker-compose logs --tail=100 order-service
```

### Stop Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: deletes all data)
docker-compose down -v

# Stop specific service
docker-compose stop product-service
```

### Rebuild Services

```bash
# Rebuild all services
docker-compose build

# Rebuild specific service
docker-compose build product-service

# Rebuild without cache
docker-compose build --no-cache
```

### Scale Services

```bash
# Run multiple instances of a service
docker-compose up --scale product-service=3
```

## Development Workflow

### 1. Local Development with Docker Infrastructure

Run infrastructure in Docker, microservices locally:

```bash
# Start infrastructure
docker-compose up -d product-db order-db inventory-db payment-db notification-db zookeeper kafka

# Run microservices locally using Maven
cd product-service && mvn spring-boot:run
cd order-service && mvn spring-boot:run
# ... etc
```

### 2. Full Docker Development

Run everything in Docker:

```bash
docker-compose up --build
```

### 3. Hybrid Approach

Run some services in Docker, others locally:

```bash
# Start infrastructure + some services
docker-compose up -d product-db order-db kafka product-service

# Run other services locally
cd order-service && mvn spring-boot:run
```

## Troubleshooting

### Services Won't Start

1. Check if ports are already in use:
```bash
lsof -i :8081  # Check if port 8081 is in use
```

2. Check Docker logs:
```bash
docker-compose logs product-service
```

3. Verify Docker resources:
```bash
docker system df  # Check disk usage
docker stats      # Check resource usage
```

### Database Connection Issues

1. Ensure databases are running:
```bash
docker-compose ps
```

2. Check database logs:
```bash
docker-compose logs product-db
```

3. Connect to database directly:
```bash
docker exec -it ecommerce-product-db psql -U postgres -d productdb
```

### Kafka Connection Issues

1. Check Kafka is running:
```bash
docker-compose logs kafka
```

2. View Kafka topics in Kafka UI:
   - Open http://localhost:8080
   - Check topics and messages

3. Test Kafka connectivity:
```bash
docker exec -it ecommerce-kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Build Failures

1. Clean Maven cache:
```bash
mvn clean
```

2. Rebuild without cache:
```bash
docker-compose build --no-cache
```

3. Check Docker disk space:
```bash
docker system prune -a
```

## Environment Variables

You can override environment variables by creating a `.env` file:

```env
# Database
POSTGRES_PASSWORD=your_secure_password

# Kafka
KAFKA_BOOTSTRAP_SERVERS=kafka:29092

# Service Ports
PRODUCT_SERVICE_PORT=8081
ORDER_SERVICE_PORT=8082
```

## Production Considerations

For production deployment:

1. **Use external databases**: Don't run PostgreSQL in containers for production
2. **Use managed Kafka**: Consider AWS MSK or Confluent Cloud
3. **Add monitoring**: Integrate with Prometheus/Grafana
4. **Configure resource limits**: Set memory and CPU limits
5. **Use secrets management**: Don't hardcode passwords
6. **Enable TLS**: Secure all communication
7. **Implement backup strategy**: Regular database backups
8. **Use container orchestration**: Deploy to Kubernetes or ECS

## Docker Compose Profiles

The docker-compose.yml supports different profiles:

```bash
# Start only infrastructure
docker-compose --profile infrastructure up

# Start infrastructure + services
docker-compose --profile full up
```

## Cleaning Up

### Remove All Containers and Volumes

```bash
docker-compose down -v
```

### Remove All Images

```bash
docker-compose down --rmi all
```

### Complete Cleanup

```bash
# Stop and remove everything
docker-compose down -v --rmi all

# Remove unused Docker resources
docker system prune -a --volumes
```

## Next Steps

- See [README.md](README.md) for application architecture
- See [Jenkinsfile](Jenkinsfile) for CI/CD pipeline
- See individual service READMEs for API documentation
