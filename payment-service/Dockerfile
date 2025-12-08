# Multi-stage build for Payment Service
FROM maven:3.9-eclipse-temurin-17-alpine AS build

# Set working directory
WORKDIR /app

# Copy parent pom and shared libraries first for better caching
COPY pom.xml .
COPY shared-libraries ./shared-libraries

# Copy payment service pom
COPY payment-service/pom.xml ./payment-service/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B -pl payment-service -am

# Copy payment service source code
COPY payment-service/src ./payment-service/src

# Build the application (skip tests for faster builds)
RUN mvn clean package -DskipTests -pl payment-service -am

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

# Add non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring

# Set working directory
WORKDIR /app

# Copy the built jar from build stage
COPY --from=build /app/payment-service/target/*.jar app.jar

# Change ownership to non-root user
RUN chown spring:spring app.jar

# Switch to non-root user
USER spring:spring

# Expose application port
EXPOSE 8084

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8084/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
