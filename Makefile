# E-commerce Microservices Platform Makefile

.PHONY: help build test clean start-infra start-services stop-services stop-all docker-build docker-up docker-down docker-logs docker-clean docker-infra-up

help: ## Show this help message
	@echo "E-commerce Microservices Platform"
	@echo "================================="
	@echo ""
	@echo "Available commands:"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "  %-20s %s\n", $$1, $$2}'

build: ## Build all microservices
	@echo "Building all microservices..."
	mvn clean install

test: ## Run all tests including property-based tests
	@echo "Running all tests..."
	mvn test
	@echo "Running property-based structure validation..."
	cd shared-libraries/shared-common && \
	export PATH="/usr/local/opt/openjdk@17/bin:$$PATH" && \
	javac -d target/classes src/test/java/com/ecommerce/shared/ProjectStructureProperties.java && \
	java -cp target/classes com.ecommerce.shared.ProjectStructureProperties

clean: ## Clean build artifacts
	@echo "Cleaning build artifacts..."
	mvn clean
	rm -rf logs/
	rm -f *.log

start-infra: ## Start infrastructure services (PostgreSQL, Kafka)
	@echo "Starting infrastructure services..."
	./scripts/start-infrastructure.sh

start-services: ## Start all microservices
	@echo "Starting all microservices..."
	./scripts/start-services.sh

stop-services: ## Stop all microservices
	@echo "Stopping all microservices..."
	./scripts/stop-services.sh

stop-all: ## Stop all services including infrastructure
	@echo "Stopping all services..."
	./scripts/stop-services.sh
	docker-compose down

logs: ## Show logs for all services
	@echo "Recent logs from all services:"
	@echo "=============================="
	@if [ -f logs/product-service.log ]; then echo "Product Service:"; tail -n 10 logs/product-service.log; echo ""; fi
	@if [ -f logs/order-service.log ]; then echo "Order Service:"; tail -n 10 logs/order-service.log; echo ""; fi
	@if [ -f logs/inventory-service.log ]; then echo "Inventory Service:"; tail -n 10 logs/inventory-service.log; echo ""; fi
	@if [ -f logs/payment-service.log ]; then echo "Payment Service:"; tail -n 10 logs/payment-service.log; echo ""; fi
	@if [ -f logs/notification-service.log ]; then echo "Notification Service:"; tail -n 10 logs/notification-service.log; echo ""; fi

status: ## Check status of all services
	@echo "Service Status:"
	@echo "==============="
	@echo -n "Product Service (8081): "; nc -z localhost 8081 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Order Service (8082): "; nc -z localhost 8082 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Inventory Service (8083): "; nc -z localhost 8083 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Payment Service (8084): "; nc -z localhost 8084 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Notification Service (8085): "; nc -z localhost 8085 && echo "✓ Running" || echo "✗ Not running"
	@echo ""
	@echo "Infrastructure Status:"
	@echo "====================="
	@echo -n "PostgreSQL (5432): "; nc -z localhost 5432 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Kafka (9092): "; nc -z localhost 9092 && echo "✓ Running" || echo "✗ Not running"
	@echo -n "Kafka UI (8080): "; nc -z localhost 8080 && echo "✓ Running" || echo "✗ Not running"

# Docker commands
docker-build: ## Build all Docker images
	@echo "Building Docker images..."
	./scripts/build-all.sh --skip-tests --docker

docker-up: ## Start all services with Docker Compose
	@echo "Starting all services with Docker Compose..."
	docker-compose up -d

docker-up-build: ## Build and start all services with Docker Compose
	@echo "Building and starting all services..."
	docker-compose up --build -d

docker-down: ## Stop all Docker services
	@echo "Stopping all Docker services..."
	docker-compose down

docker-logs: ## Show Docker logs for all services
	@echo "Showing Docker logs..."
	docker-compose logs -f

docker-logs-service: ## Show logs for specific service (usage: make docker-logs-service SERVICE=product-service)
	@echo "Showing logs for $(SERVICE)..."
	docker-compose logs -f $(SERVICE)

docker-clean: ## Remove all Docker containers, images, and volumes
	@echo "Cleaning up Docker resources..."
	docker-compose down -v --rmi all
	docker system prune -f

docker-restart: ## Restart all Docker services
	@echo "Restarting all Docker services..."
	docker-compose restart

docker-restart-service: ## Restart specific service (usage: make docker-restart-service SERVICE=product-service)
	@echo "Restarting $(SERVICE)..."
	docker-compose restart $(SERVICE)

docker-ps: ## Show running Docker containers
	@echo "Running Docker containers:"
	@docker-compose ps

docker-health: ## Check health of all Docker services
	@echo "Checking health of Docker services..."
	@docker-compose ps | grep -E "(Up|healthy)" || echo "Some services are not healthy"

# Infrastructure only
docker-infra-up: ## Start only infrastructure (databases + Kafka)
	@echo "Starting infrastructure services..."
	docker-compose up -d product-db order-db inventory-db payment-db notification-db zookeeper kafka kafka-ui

docker-infra-down: ## Stop only infrastructure
	@echo "Stopping infrastructure services..."
	docker-compose stop product-db order-db inventory-db payment-db notification-db zookeeper kafka kafka-ui