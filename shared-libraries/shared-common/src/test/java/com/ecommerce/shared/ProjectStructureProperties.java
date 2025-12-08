package com.ecommerce.shared;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * **Feature: ecommerce-microservices-platform, Property 1: Service isolation verification**
 * **Validates: Requirements 7.1, 7.2**
 * 
 * This class validates that the project structure follows microservices isolation principles.
 * It can be run as a standalone Java application to verify the project structure.
 */
public class ProjectStructureProperties {

    private static final List<String> EXPECTED_SERVICES = Arrays.asList(
        "product-service",
        "order-service", 
        "inventory-service",
        "payment-service",
        "notification-service"
    );

    private static final List<String> EXPECTED_SHARED_MODULES = Arrays.asList(
        "shared-common",
        "shared-events"
    );

    public static void main(String[] args) {
        ProjectStructureProperties validator = new ProjectStructureProperties();
        
        System.out.println("Running Property-Based Test: Service Isolation Verification");
        System.out.println("=========================================================");
        
        boolean allTestsPassed = true;
        
        // Test service isolation for each service
        for (String serviceName : EXPECTED_SERVICES) {
            boolean result = validator.serviceIsolationVerification(serviceName);
            System.out.println("Service isolation test for " + serviceName + ": " + (result ? "PASSED" : "FAILED"));
            if (!result) {
                allTestsPassed = false;
            }
        }
        
        // Test shared libraries isolation
        for (String moduleName : EXPECTED_SHARED_MODULES) {
            boolean result = validator.sharedLibrariesIsolation(moduleName);
            System.out.println("Shared module isolation test for " + moduleName + ": " + (result ? "PASSED" : "FAILED"));
            if (!result) {
                allTestsPassed = false;
            }
        }
        
        // Test Docker Compose configuration
        try {
            validator.dockerComposeConfigurationExists();
            System.out.println("Docker Compose configuration test: PASSED");
        } catch (Exception e) {
            System.out.println("Docker Compose configuration test: FAILED - " + e.getMessage());
            allTestsPassed = false;
        }
        
        System.out.println("=========================================================");
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Service isolation verification - each service has independent structure
     * This property verifies that each microservice follows isolation principles.
     */
    public boolean serviceIsolationVerification(String serviceName) {
        Path projectRoot = getProjectRoot();
        Path servicePath = projectRoot.resolve(serviceName);
        
        // Verify service directory exists
        if (!Files.exists(servicePath)) {
            System.out.println("  ERROR: Service directory does not exist: " + servicePath);
            return false;
        }
        
        // Verify service has its own pom.xml (independent build)
        Path pomPath = servicePath.resolve("pom.xml");
        if (!Files.exists(pomPath)) {
            System.out.println("  ERROR: Service pom.xml does not exist: " + pomPath);
            return false;
        }
        
        // Verify service has its own source structure
        Path srcMainJava = servicePath.resolve("src/main/java");
        if (!Files.exists(srcMainJava)) {
            System.out.println("  ERROR: Service src/main/java does not exist: " + srcMainJava);
            return false;
        }
        
        // Verify service has its own resources (configuration isolation)
        Path srcMainResources = servicePath.resolve("src/main/resources");
        if (!Files.exists(srcMainResources)) {
            System.out.println("  ERROR: Service src/main/resources does not exist: " + srcMainResources);
            return false;
        }
        
        // Verify service has its own application class (independent deployment)
        try {
            boolean hasApplicationClass = Files.walk(srcMainJava)
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".java"))
                .anyMatch(path -> {
                    try {
                        String content = Files.readString(path);
                        return content.contains("@SpringBootApplication") && 
                               content.contains("public static void main");
                    } catch (Exception e) {
                        return false;
                    }
                });
            
            if (!hasApplicationClass) {
                System.out.println("  ERROR: Service does not have a Spring Boot application class");
                return false;
            }
        } catch (Exception e) {
            System.out.println("  ERROR: Failed to check application class: " + e.getMessage());
            return false;
        }
        
        // Verify service has its own configuration file
        Path applicationYml = srcMainResources.resolve("application.yml");
        Path applicationProperties = srcMainResources.resolve("application.properties");
        
        boolean hasConfig = Files.exists(applicationYml) || Files.exists(applicationProperties);
        if (!hasConfig) {
            System.out.println("  ERROR: Service does not have application.yml or application.properties");
        }
        
        return hasConfig;
    }

    /**
     * Property: Shared libraries isolation - shared modules are properly separated
     */
    public boolean sharedLibrariesIsolation(String moduleName) {
        Path projectRoot = getProjectRoot();
        Path sharedLibrariesPath = projectRoot.resolve("shared-libraries");
        Path modulePath = sharedLibrariesPath.resolve(moduleName);
        
        // Verify shared module exists
        if (!Files.exists(modulePath)) {
            System.out.println("  ERROR: Shared module does not exist: " + modulePath);
            return false;
        }
        
        // Verify shared module has its own pom.xml
        Path pomPath = modulePath.resolve("pom.xml");
        if (!Files.exists(pomPath)) {
            System.out.println("  ERROR: Shared module pom.xml does not exist: " + pomPath);
            return false;
        }
        
        // Verify shared module has proper Java package structure
        Path srcMainJava = modulePath.resolve("src/main/java");
        if (!Files.exists(srcMainJava)) {
            System.out.println("  ERROR: Shared module src/main/java does not exist: " + srcMainJava);
            return false;
        }
        
        // Verify shared module contains Java files
        try {
            boolean hasJavaFiles = Files.walk(srcMainJava)
                .anyMatch(path -> path.toString().endsWith(".java"));
            
            if (!hasJavaFiles) {
                System.out.println("  ERROR: Shared module does not contain any Java files");
            }
            
            return hasJavaFiles;
        } catch (Exception e) {
            System.out.println("  ERROR: Failed to check Java files: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test: Docker Compose configuration exists and is properly configured
     */
    public void dockerComposeConfigurationExists() {
        Path projectRoot = getProjectRoot();
        Path dockerComposePath = projectRoot.resolve("docker-compose.yml");
        
        // Verify Docker Compose file exists for infrastructure isolation
        if (!Files.exists(dockerComposePath)) {
            throw new RuntimeException("Docker Compose configuration must exist for service isolation");
        }
        
        try {
            String dockerComposeContent = Files.readString(dockerComposePath);
            
            // Verify each service has its own database (database isolation)
            for (String service : EXPECTED_SERVICES) {
                String dbServiceName = service.replace("-service", "-db");
                if (!dockerComposeContent.contains(dbServiceName)) {
                    throw new RuntimeException("Service " + service + " must have its own database: " + dbServiceName);
                }
            }
            
            // Verify Kafka is configured for event-driven communication
            if (!dockerComposeContent.contains("kafka")) {
                throw new RuntimeException("Kafka must be configured for service communication");
            }
            
            if (!dockerComposeContent.contains("zookeeper")) {
                throw new RuntimeException("Zookeeper must be configured for Kafka");
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Docker Compose configuration: " + e.getMessage());
        }
    }

    private Path getProjectRoot() {
        // Navigate up from shared-libraries/shared-common to project root
        Path currentPath = Paths.get("").toAbsolutePath();
        
        // If we're in shared-common, go up two levels to get to project root
        if (currentPath.toString().contains("shared-common")) {
            currentPath = currentPath.getParent().getParent();
        }
        
        // If we're in shared-libraries, go up one level
        if (currentPath.toString().contains("shared-libraries")) {
            currentPath = currentPath.getParent();
        }
        
        // Verify we found the project root by checking for pom.xml
        if (!Files.exists(currentPath.resolve("pom.xml"))) {
            throw new RuntimeException("Could not find project root with pom.xml at: " + currentPath);
        }
        
        return currentPath;
    }
}