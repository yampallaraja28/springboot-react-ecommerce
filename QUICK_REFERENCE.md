# Quick Reference Guide

Fast reference for common tasks and commands.

## 🚀 Quick Start

```bash
# Start infrastructure
docker-compose up -d

# Build all services
mvn clean install

# Run a service
cd product-service && mvn spring-boot:run

# Run frontend
cd ecommerce-frontend && npm install && npm start
```

## 📝 Service Ports

| Service | Port | URL |
|---------|------|-----|
| Product Service | 8081 | http://localhost:8081 |
| Order Service | 8082 | http://localhost:8082 |
| Inventory Service | 8083 | http://localhost:8083 |
| Payment Service | 8084 | http://localhost:8084 |
| Notification Service | 8085 | http://localhost:8085 |
| Frontend | 3000 | http://localhost:3000 |
| Kafka UI | 8080 | http://localhost:8080 |

## 🧪 Testing Commands

```bash
# Run all tests
./scripts/run-all-tests.sh

# Unit tests only
mvn test -DskipPropertyTests=true

# Property-based tests
mvn test -Dtest="*PropertyTest"

# Integration tests
mvn verify -Dtest="*IntegrationTest"

# End-to-end tests
./scripts/e2e-test.sh

# Frontend tests
cd ecommerce-frontend && npm test
```

## 🐳 Docker Commands

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f product-service

# Stop services
docker-compose down

# Rebuild and start
docker-compose up --build

# Clean everything
docker-compose down -v
```

## 🔍 Health Checks

```bash
# Check all services
for port in 8081 8082 8083 8084 8085; do
  curl http://localhost:$port/actuator/health
done

# Check specific service
curl http://localhost:8081/actuator/health | jq
```

## 📊 Monitoring

```bash
# View metrics
curl http://localhost:8081/actuator/metrics

# View specific metric
curl http://localhost:8081/actuator/metrics/jvm.memory.used

# Prometheus format
curl http://localhost:8081/actuator/prometheus

# Docker stats
docker stats
```

## 🗄️ Database Access

```bash
# Product DB
psql -h localhost -p 5432 -U postgres -d productdb

# Order DB
psql -h localhost -p 5433 -U postgres -d orderdb

# Inventory DB
psql -h localhost -p 5434 -U postgres -d inventorydb

# Payment DB
psql -h localhost -p 5435 -U postgres -d paymentdb

# Notification DB
psql -h localhost -p 5436 -U postgres -d notificationdb
```

## 📨 Kafka Commands

```bash
# List topics
docker exec ecommerce-kafka kafka-topics --list --bootstrap-server localhost:9092

# Create topic
docker exec ecommerce-kafka kafka-topics --create --topic test --bootstrap-server localhost:9092

# Consume messages
docker exec ecommerce-kafka kafka-console-consumer --topic order.created --from-beginning --bootstrap-server localhost:9092

# Produce message
docker exec -it ecommerce-kafka kafka-console-producer --topic order.created --bootstrap-server localhost:9092
```

## 🔧 Troubleshooting

```bash
# Check port usage
lsof -i :8081

# Kill process on port
kill -9 $(lsof -t -i:8081)

# Check Docker resources
docker system df

# Clean Docker
docker system prune -a

# View service logs
docker-compose logs -f --tail=100 product-service

# Restart service
docker-compose restart product-service
```

## ☁️ AWS Deployment

```bash
# Deploy infrastructure
cd terraform
terraform init
terraform apply -var-file=environments/dev/terraform.tfvars

# Deploy services
./scripts/deploy-to-ecs.sh dev all

# Validate deployment
./scripts/validate-deployment.sh

# View logs
aws logs tail /ecs/product-service-dev --follow
```

## 📚 API Examples

### Product Service

```bash
# Get all products
curl http://localhost:8081/api/products

# Get product by ID
curl http://localhost:8081/api/products/1

# Search products
curl "http://localhost:8081/api/products/search?q=laptop"

# Get categories
curl http://localhost:8081/api/categories
```

### Order Service

```bash
# Get cart
curl http://localhost:8082/api/cart/customer-123

# Add to cart
curl -X POST http://localhost:8082/api/cart/customer-123/items \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 2}'

# Create order
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"customer-123","shippingAddress":{...}}'

# Get order history
curl http://localhost:8082/api/orders/customer-123
```

### Payment Service

```bash
# Process payment
curl -X POST http://localhost:8084/api/payments \
  -H "Content-Type: application/json" \
  -d '{"orderId":1,"amount":100.00,"paymentMethod":"CREDIT_CARD"}'

# Get payment status
curl http://localhost:8084/api/payments/1
```

## 🔄 CI/CD

```bash
# Build all services
./scripts/build-all.sh

# Build with Docker
./scripts/build-all.sh --docker

# Deploy to ECS
./scripts/deploy-to-ecs.sh dev product-service 1.0.0
```

## 📖 Documentation

- [README.md](README.md) - Main documentation
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Complete API reference
- [AWS_DEPLOYMENT_GUIDE.md](AWS_DEPLOYMENT_GUIDE.md) - AWS deployment
- [CI_CD_GUIDE.md](CI_CD_GUIDE.md) - CI/CD pipeline
- [DOCKER_SETUP.md](DOCKER_SETUP.md) - Docker usage
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) - Common issues
- [MONITORING.md](MONITORING.md) - Monitoring guide
- [TESTING_GUIDE.md](TESTING_GUIDE.md) - Testing guide

## 🆘 Getting Help

1. Check service logs: `docker-compose logs -f <service>`
2. Check health: `curl http://localhost:808X/actuator/health`
3. Review [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
4. Check GitHub issues
5. Enable debug logging in application.yml

---

**Tip**: Bookmark this page for quick access to common commands!
