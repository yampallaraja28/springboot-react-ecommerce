# Multi-stage build for Order Service
FROM maven:3.9-eclipse-temurin-17-alpine AS build

# Set working directory
WORKDIR /app

# Copy parent pom and shared libraries first for better caching
COPY pom.xml .
COPY shared-libraries ./shared-libraries

# Copy order service pom
COPY order-service/pom.xml ./order-service/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B -pl order-service -am

# Copy order service source code
COPY order-service/src ./order-service/src

# Build the application (skip tests for faster builds)
RUN mvn clean package -DskipTests -pl order-service -am

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

# Add non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring

# Set working directory
WORKDIR /app

# Copy the built jar from build stage
COPY --from=build /app/order-service/target/*.jar app.jar

# Change ownership to non-root user
RUN chown spring:spring app.jar

# Switch to non-root user
USER spring:spring

# Expose application port
EXPOSE 8082

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8082/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
