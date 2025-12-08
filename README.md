# E-commerce Microservices Platform

A production-ready, cloud-native e-commerce platform built with microservices architecture, demonstrating modern fullstack and DevOps engineering practices.

## 🏗️ Architecture Overview

The platform consists of two main components:

### Backend Platform (5 Microservices)
- **Product Service**: Product catalog management, search, and categorization
- **Order Service**: Shopping cart and order management
- **Inventory Service**: Stock levels, reservations, and availability tracking
- **Payment Service**: Payment processing simulation with success/failure scenarios
- **Notification Service**: Event-driven customer notifications (email/SMS simulation)

### Frontend Application
- **React SPA**: Modern single-page application with TypeScript and Tailwind CSS
- **Separate Project**: Independently deployable frontend in `ecommerce-frontend/`

### Communication Patterns
- **Synchronous**: REST APIs for frontend-backend and inter-service communication
- **Asynchronous**: Kafka event streaming for service coordination
- **Database**: PostgreSQL with separate instance per service

## 📊 System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         React Frontend                          │
│                    (ecommerce-frontend/)                        │
└────────────────────────┬────────────────────────────────────────┘
                         │ REST APIs
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Application Load Balancer                     │
└─────┬──────┬──────┬──────┬──────────────────────────────────────┘
      │      │      │      │
      ▼      ▼      ▼      ▼
┌─────────┐ ┌─────────┐ ┌──────────┐ ┌─────────┐
│ Product │ │  Order  │ │Inventory │ │ Payment │
│ Service │ │ Service │ │ Service  │ │ Service │
└────┬────┘ └────┬────┘ └────┬─────┘ └────┬────┘
     │           │            │            │
     │           └────────────┴────────────┴──────┐
     │                        │                   │
     ▼                        ▼                   ▼
┌─────────┐            ┌──────────────┐    ┌──────────┐
│Product  │            │ Kafka Cluster│    │Notification│
│   DB    │            │              │◄───┤  Service  │
└─────────┘            └──────────────┘    └─────┬────┘
                                                  │
┌─────────┐  ┌──────────┐  ┌─────────┐          ▼
│ Order   │  │Inventory │  │ Payment │    ┌──────────┐
│   DB    │  │    DB    │  │   DB    │    │Notification│
└─────────┘  └──────────┘  └─────────┘    │    DB    │
                                           └──────────┘
```

## 🚀 Quick Start

### Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Docker & Docker Compose**
- **Node.js 18+** (for frontend)
- **Git**

### 1. Clone and Setup

```bash
git clone <repository-url>
cd ecommerce-microservices-platform
```

### 2. Start Infrastructure

```bash
# Start PostgreSQL databases and Kafka
docker-compose up -d

# Verify services are running
docker-compose ps
```

### 3. Build and Run Backend Services

```bash
# Build all services
mvn clean install

# Run services (in separate terminals)
cd product-service && mvn spring-boot:run      # Port 8081
cd order-service && mvn spring-boot:run        # Port 8082
cd inventory-service && mvn spring-boot:run    # Port 8083
cd payment-service && mvn spring-boot:run      # Port 8084
cd notification-service && mvn spring-boot:run # Port 8085
```

### 4. Run Frontend Application

```bash
cd ecommerce-frontend
npm install
npm start  # Port 3000
```

### 5. Access the Application

- **Frontend**: http://localhost:3000
- **Kafka UI**: http://localhost:8080
- **API Endpoints**: http://localhost:808X (see [API Documentation](#api-documentation))

## 📁 Project Structure

```
Springboot-react-eccomerce/
├── shared-libraries/              # Shared code across services
│   ├── shared-common/            # Common DTOs, exceptions, utilities
│   ├── shared-events/            # Kafka event schemas
│   └── shared-test-utils/        # Testing utilities and builders
├── product-service/              # Product catalog microservice
├── order-service/                # Order and cart microservice
├── inventory-service/            # Inventory management microservice
├── payment-service/              # Payment processing microservice
├── notification-service/         # Notification microservice
├── ecommerce-frontend/           # React frontend application
│   ├── packages/                 # Modular frontend packages
│   │   ├── ui-components/       # Reusable UI components
│   │   ├── api-client/          # API integration layer
│   │   ├── shared-types/        # TypeScript type definitions
│   │   └── utils/               # Shared utilities
│   └── src/                     # Application source code
├── terraform/                    # Infrastructure as Code
│   ├── modules/                 # Terraform modules
│   └── environments/            # Environment configurations
├── docker-compose.yml           # Local development environment
├── Jenkinsfile                  # CI/CD pipeline definition
└── pom.xml                      # Maven parent project
```

## 🔌 API Documentation

### Product Service (Port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products with pagination |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/products/search?q={query}` | Search products by name/description |
| GET | `/api/products/category/{category}` | Filter products by category |
| GET | `/api/categories` | List all categories |
| POST | `/api/products` | Create product (admin) |
| PUT | `/api/products/{id}` | Update product (admin) |
| DELETE | `/api/products/{id}` | Delete product (admin) |

### Order Service (Port 8082)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart/{customerId}` | Get customer cart |
| POST | `/api/cart/{customerId}/items` | Add item to cart |
| PUT | `/api/cart/{customerId}/items/{itemId}` | Update cart item quantity |
| DELETE | `/api/cart/{customerId}/items/{itemId}` | Remove item from cart |
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{customerId}` | Get customer order history |
| GET | `/api/orders/{orderId}` | Get order details |

### Inventory Service (Port 8083)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/inventory/{productId}` | Get product stock level |
| PUT | `/api/inventory/{productId}` | Update stock level (admin) |
| POST | `/api/inventory/reserve` | Reserve inventory for order |
| POST | `/api/inventory/release` | Release reserved inventory |

### Payment Service (Port 8084)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Process payment |
| GET | `/api/payments/{paymentId}` | Get payment status |
| GET | `/api/payments/order/{orderId}` | Get payments for order |

### Notification Service (Port 8085)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications/{customerId}` | Get customer notifications |
| GET | `/api/notifications/{notificationId}` | Get notification details |

### Health Checks

All services expose Spring Boot Actuator endpoints:

```bash
# Health check
curl http://localhost:8081/actuator/health

# Metrics
curl http://localhost:8081/actuator/metrics

# Info
curl http://localhost:8081/actuator/info
```

## 📨 Kafka Events

### Event Topics

| Topic | Producer | Consumer | Description |
|-------|----------|----------|-------------|
| `order.created` | Order Service | Inventory Service | New order placed |
| `order.updated` | Order Service | Notification Service | Order status changed |
| `payment.success` | Payment Service | Order, Inventory, Notification | Payment succeeded |
| `payment.failure` | Payment Service | Order, Inventory, Notification | Payment failed |
| `payment.processing` | Payment Service | Notification Service | Payment in progress |
| `inventory.updated` | Inventory Service | Notification Service | Stock level changed |
| `inventory.low_stock` | Inventory Service | Notification Service | Low stock alert |
| `inventory.reserved` | Inventory Service | - | Inventory reserved |
| `inventory.released` | Inventory Service | - | Reservation released |

### Event Flow Examples

**Successful Order Flow:**
```
1. Customer creates order → Order Service
2. Order Service publishes order.created → Kafka
3. Inventory Service consumes order.created → Reserves stock
4. Customer submits payment → Payment Service
5. Payment Service publishes payment.success → Kafka
6. Inventory Service consumes payment.success → Confirms reservation
7. Order Service consumes payment.success → Updates order status
8. Notification Service consumes events → Sends notifications
```

**Failed Payment Flow:**
```
1. Customer creates order → Order Service
2. Inventory Service reserves stock
3. Payment fails → Payment Service
4. Payment Service publishes payment.failure → Kafka
5. Inventory Service consumes payment.failure → Releases reservation
6. Order Service updates order status to failed
7. Notification Service sends failure notification
```

## 🧪 Testing

### Run All Tests

```bash
# Run all tests
mvn test

# Run tests for specific service
cd product-service && mvn test

# Run with coverage
mvn test jacoco:report
```

### Property-Based Testing

The platform uses **jqwik** for property-based testing to verify correctness properties:

```bash
# Run property tests
mvn test -Dtest="*PropertyTest"

# Run with more iterations
mvn test -Djqwik.tries=1000
```

### Frontend Testing

```bash
cd ecommerce-frontend

# Run unit tests
npm test

# Run property-based tests
npm test -- --testPathPattern="property"

# Run with coverage
npm test -- --coverage
```

### Integration Testing

```bash
# Run integration tests (requires Docker)
mvn verify -P integration-tests
```

## 🐳 Docker Deployment

### Build Docker Images

```bash
# Build all services
./scripts/build-all.sh --docker

# Build specific service
cd product-service
mvn clean package -DskipTests
docker build -t product-service:latest .
```

### Run with Docker Compose

```bash
# Start all services
docker-compose up --build

# Start in detached mode
docker-compose up -d

# View logs
docker-compose logs -f product-service

# Stop services
docker-compose down
```

See [DOCKER_SETUP.md](DOCKER_SETUP.md) for detailed Docker instructions.

## ☁️ AWS Deployment

### Deploy to AWS ECS

```bash
# Configure AWS credentials
aws configure

# Deploy infrastructure with Terraform
cd terraform
terraform init
terraform apply -var-file=environments/dev/terraform.tfvars

# Deploy services
./scripts/deploy-to-ecs.sh dev all
```

See [AWS_DEPLOYMENT_GUIDE.md](AWS_DEPLOYMENT_GUIDE.md) for complete deployment instructions.

## 🔄 CI/CD Pipeline

The project uses Jenkins for continuous integration and deployment:

- **Develop Branch**: Auto-deploy to dev environment
- **Release Branches**: Auto-deploy to staging
- **Main Branch**: Manual approval for production

See [CI_CD_GUIDE.md](CI_CD_GUIDE.md) for pipeline details.

## 📊 Monitoring

### CloudWatch Dashboards

Access monitoring dashboards:
- ECS service metrics
- RDS database performance
- Kafka cluster health
- Application logs

### Kafka UI

Monitor Kafka topics and messages:
```
http://localhost:8080 (local)
```

### Application Metrics

View Spring Boot Actuator metrics:
```bash
curl http://localhost:8081/actuator/metrics
curl http://localhost:8081/actuator/prometheus
```

## 🔧 Configuration

### Environment Variables

Each service can be configured via environment variables:

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/productdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# Kafka
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Service Port
SERVER_PORT=8081
```

### Application Profiles

Services support multiple Spring profiles:

- `default`: Local development
- `docker`: Docker Compose environment
- `aws`: AWS ECS deployment

```bash
# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=docker
```

## 🛠️ Development

### Code Style

The project follows standard Java and TypeScript conventions:

```bash
# Format Java code
mvn spotless:apply

# Format TypeScript code
cd ecommerce-frontend && npm run format
```

### Database Migrations

Database schemas are managed with Flyway:

```bash
# Run migrations
mvn flyway:migrate

# Rollback
mvn flyway:undo
```

### Adding a New Service

1. Create service module in root directory
2. Add to parent `pom.xml`
3. Create Dockerfile
4. Add to `docker-compose.yml`
5. Update Terraform configurations
6. Add to Jenkins pipeline

## 📚 Additional Documentation

- **[Quick Reference](QUICK_REFERENCE.md)** - Fast reference for common commands
- **[API Documentation](API_DOCUMENTATION.md)** - Complete API reference with examples
- **[Testing Guide](TESTING_GUIDE.md)** - Comprehensive testing documentation
- **[Troubleshooting Guide](TROUBLESHOOTING.md)** - Common issues and solutions
- **[Monitoring Guide](MONITORING.md)** - Observability and monitoring setup
- **[AWS Deployment Guide](AWS_DEPLOYMENT_GUIDE.md)** - AWS deployment instructions
- **[CI/CD Guide](CI_CD_GUIDE.md)** - Pipeline configuration and automation
- **[Docker Setup](DOCKER_SETUP.md)** - Docker usage and configuration
- **[Frontend Setup](ecommerce-frontend/SETUP.md)** - Frontend development guide

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🎯 Requirements Validation

This platform satisfies all specified requirements:

### Backend Requirements
- ✅ **Requirement 1**: Product catalog with search and filtering
- ✅ **Requirement 2**: Shopping cart and order management
- ✅ **Requirement 3**: Automated inventory management
- ✅ **Requirement 4**: Payment processing simulation
- ✅ **Requirement 5**: Event-driven notifications
- ✅ **Requirement 7**: Independent microservice deployment

### Frontend Requirements
- ✅ **Requirement 6**: React web interface
- ✅ **Requirement 8**: Separate frontend project
- ✅ **Requirement 12**: Advanced React development practices

### DevOps Requirements
- ✅ **Requirement 9**: Automated CI/CD pipelines
- ✅ **Requirement 10**: Cloud-native AWS deployment
- ✅ **Requirement 11**: Comprehensive testing coverage

## 🏆 Key Features

- **Microservices Architecture**: Independently deployable services
- **Event-Driven**: Kafka-based asynchronous communication
- **Cloud-Native**: AWS ECS, RDS, MSK deployment
- **Modern Frontend**: React with TypeScript and Tailwind CSS
- **Property-Based Testing**: Correctness verification with jqwik
- **CI/CD Pipeline**: Automated testing and deployment
- **Infrastructure as Code**: Terraform for AWS resources
- **Containerized**: Docker and Docker Compose support
- **Monitoring**: CloudWatch, X-Ray, and custom metrics
- **Scalable**: Auto-scaling and load balancing

## 📞 Support

For issues, questions, or contributions:
- Open an issue on GitHub
- Check the [Troubleshooting Guide](TROUBLESHOOTING.md)
- Review existing documentation

---

**Built with ❤️ using Spring Boot, React, Kafka, PostgreSQL, and AWS**
