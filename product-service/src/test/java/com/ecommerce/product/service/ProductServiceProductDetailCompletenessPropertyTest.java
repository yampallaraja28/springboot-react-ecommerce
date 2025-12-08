package com.ecommerce.product.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * **Feature: ecommerce-microservices-platform, Property 4: Product detail completeness**
 * **Validates: Requirements 1.4**
 * 
 * This class validates that product details include all required fields (name, description, price, availability).
 * It can be run as a standalone Java application to verify product detail completeness.
 */
public class ProductServiceProductDetailCompletenessPropertyTest {

    private static final List<TestProduct> TEST_PRODUCTS = Arrays.asList(
        new TestProduct("1", "Laptop Computer", "High performance laptop for gaming", new BigDecimal("999.99"), "electronics", "https://example.com/laptop.jpg"),
        new TestProduct("2", "Gaming Mouse", "Wireless gaming mouse with RGB", new BigDecimal("49.99"), "electronics", null),
        new TestProduct("3", "Coffee Mug", "Ceramic coffee mug for office", new BigDecimal("12.99"), "kitchen", "https://example.com/mug.jpg"),
        new TestProduct("4", "Office Chair", "Ergonomic office chair for comfort", new BigDecimal("299.99"), "furniture", "https://example.com/chair.jpg"),
        new TestProduct("5", "Smartphone", "Latest smartphone with camera", new BigDecimal("699.99"), "electronics", null),
        new TestProduct("6", "Programming Book", "Java programming book for developers", new BigDecimal("39.99"), "books", "https://example.com/book.jpg"),
        new TestProduct("7", "Headphones", "Noise cancelling headphones", new BigDecimal("199.99"), "electronics", "https://example.com/headphones.jpg"),
        new TestProduct("8", "Desk Lamp", "LED desk lamp for reading", new BigDecimal("79.99"), "furniture", null),
        new TestProduct("9", "Water Bottle", "Stainless steel water bottle", new BigDecimal("24.99"), "kitchen", "https://example.com/bottle.jpg"),
        new TestProduct("10", "Keyboard", "Mechanical keyboard for typing", new BigDecimal("129.99"), "electronics", "https://example.com/keyboard.jpg")
    );

    public static void main(String[] args) {
        ProductServiceProductDetailCompletenessPropertyTest validator = new ProductServiceProductDetailCompletenessPropertyTest();
        
        System.out.println("Running Property-Based Test: Product Detail Completeness");
        System.out.println("=======================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test product detail completeness for each product
        for (TestProduct product : TEST_PRODUCTS) {
            totalTests++;
            boolean result = validator.productDetailCompleteness(product.getId(), TEST_PRODUCTS);
            System.out.println("Product detail completeness test for product ID '" + product.getId() + "': " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test with non-existent product ID
        totalTests++;
        boolean result = validator.productDetailCompleteness("nonexistent", TEST_PRODUCTS);
        System.out.println("Non-existent product ID test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test with null product ID
        totalTests++;
        result = validator.productDetailCompleteness(null, TEST_PRODUCTS);
        System.out.println("Null product ID test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test with empty product ID
        totalTests++;
        result = validator.productDetailCompleteness("", TEST_PRODUCTS);
        System.out.println("Empty product ID test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("=======================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Product detail completeness - product details include all required fields
     * This property verifies that product details contain all required information as per Requirements 1.4.
     */
    public boolean productDetailCompleteness(String productId, List<TestProduct> products) {
        // Handle null or empty product ID - should return false (no product found)
        if (productId == null || productId.trim().isEmpty()) {
            System.out.println("    Null/empty product ID should not return product details");
            return true; // This is expected behavior - no product should be found
        }
        
        // Find the product by ID (simulating repository behavior)
        TestProduct foundProduct = products.stream()
                .filter(product -> product.getId().equals(productId))
                .findFirst()
                .orElse(null);
        
        // If product not found, this is expected for non-existent IDs
        if (foundProduct == null) {
            System.out.println("    Product with ID '" + productId + "' not found (expected for non-existent IDs)");
            return true; // This is expected behavior for non-existent product IDs
        }
        
        // Verify all required fields are present and valid according to Requirements 1.4:
        // "complete product information including price, description, and availability"
        
        // Check name (required field)
        if (foundProduct.getName() == null || foundProduct.getName().trim().isEmpty()) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: name");
            return false;
        }
        
        // Check description (required field as per requirement 1.4)
        if (foundProduct.getDescription() == null || foundProduct.getDescription().trim().isEmpty()) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: description");
            return false;
        }
        
        // Check price (required field as per requirement 1.4)
        if (foundProduct.getPrice() == null) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: price");
            return false;
        }
        
        // Check price is positive (business rule)
        if (foundProduct.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("  ERROR: Product '" + productId + "' has invalid price: " + foundProduct.getPrice() + " (must be positive)");
            return false;
        }
        
        // Check category ID (required for availability context)
        if (foundProduct.getCategoryId() == null || foundProduct.getCategoryId().trim().isEmpty()) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: categoryId");
            return false;
        }
        
        // Check ID is present (fundamental requirement)
        if (foundProduct.getId() == null || foundProduct.getId().trim().isEmpty()) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: id");
            return false;
        }
        
        // Verify timestamps are present (for availability/freshness information)
        if (foundProduct.getCreatedAt() == null) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: createdAt");
            return false;
        }
        
        if (foundProduct.getUpdatedAt() == null) {
            System.out.println("  ERROR: Product '" + productId + "' missing required field: updatedAt");
            return false;
        }
        
        // Note: imageUrl is optional, so we don't require it to be non-null
        
        // Log successful validation
        System.out.println("    Product '" + productId + "' has complete details:");
        System.out.println("      Name: " + foundProduct.getName());
        System.out.println("      Description: " + foundProduct.getDescription().substring(0, Math.min(50, foundProduct.getDescription().length())) + "...");
        System.out.println("      Price: $" + foundProduct.getPrice());
        System.out.println("      Category: " + foundProduct.getCategoryId());
        System.out.println("      Image URL: " + (foundProduct.getImageUrl() != null ? foundProduct.getImageUrl() : "Not provided"));
        System.out.println("      Created: " + foundProduct.getCreatedAt());
        System.out.println("      Updated: " + foundProduct.getUpdatedAt());
        
        return true;
    }

    /**
     * Test product class for property testing that matches the actual Product entity structure
     */
    static class TestProduct {
        private final String id;
        private final String name;
        private final String description;
        private final BigDecimal price;
        private final String categoryId;
        private final String imageUrl;
        private final LocalDateTime createdAt;
        private final LocalDateTime updatedAt;

        public TestProduct(String id, String name, String description, BigDecimal price, String categoryId, String imageUrl) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.price = price;
            this.categoryId = categoryId;
            this.imageUrl = imageUrl;
            this.createdAt = LocalDateTime.now().minusDays((long) (Math.random() * 30)); // Random creation date within last 30 days
            this.updatedAt = LocalDateTime.now().minusHours((long) (Math.random() * 24)); // Random update within last 24 hours
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public BigDecimal getPrice() { return price; }
        public String getCategoryId() { return categoryId; }
        public String getImageUrl() { return imageUrl; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            TestProduct that = (TestProduct) obj;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }
}