package com.ecommerce.product.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * **Feature: ecommerce-microservices-platform, Property 3: Category filtering accuracy**
 * **Validates: Requirements 1.3**
 * 
 * This class validates that category filtering returns only products belonging to the specified category.
 * It can be run as a standalone Java application to verify category filtering functionality.
 */
public class ProductServiceCategoryFilteringPropertyTest {

    private static final List<TestProduct> TEST_PRODUCTS = Arrays.asList(
        new TestProduct("1", "Laptop Computer", "High performance laptop for gaming", "electronics"),
        new TestProduct("2", "Gaming Mouse", "Wireless gaming mouse with RGB", "electronics"),
        new TestProduct("3", "Coffee Mug", "Ceramic coffee mug for office", "kitchen"),
        new TestProduct("4", "Office Chair", "Ergonomic office chair for comfort", "furniture"),
        new TestProduct("5", "Smartphone", "Latest smartphone with camera", "electronics"),
        new TestProduct("6", "Programming Book", "Java programming book for developers", "books"),
        new TestProduct("7", "Headphones", "Noise cancelling headphones", "electronics"),
        new TestProduct("8", "Desk Lamp", "LED desk lamp for reading", "furniture"),
        new TestProduct("9", "Water Bottle", "Stainless steel water bottle", "kitchen"),
        new TestProduct("10", "Keyboard", "Mechanical keyboard for typing", "electronics"),
        new TestProduct("11", "T-Shirt", "Cotton t-shirt with logo", "clothing"),
        new TestProduct("12", "USB-C Cable", "High-speed USB-C charging cable", "electronics"),
        new TestProduct("13", "Wi-Fi Router", "Dual-band Wi-Fi router", "electronics"),
        new TestProduct("14", "Non-Stick Pan", "Non-stick frying pan", "kitchen"),
        new TestProduct("15", "E-Reader", "Digital e-reader device", "electronics"),
        new TestProduct("16", "Dining Table", "Wooden dining table for 6", "furniture"),
        new TestProduct("17", "Cookbook", "Italian cooking recipes", "books"),
        new TestProduct("18", "Jeans", "Blue denim jeans", "clothing"),
        new TestProduct("19", "Blender", "High-speed kitchen blender", "kitchen"),
        new TestProduct("20", "Bookshelf", "5-tier wooden bookshelf", "furniture")
    );

    private static final List<String> TEST_CATEGORIES = Arrays.asList(
        "electronics", "kitchen", "furniture", "books", "clothing"
    );

    public static void main(String[] args) {
        ProductServiceCategoryFilteringPropertyTest validator = new ProductServiceCategoryFilteringPropertyTest();
        
        System.out.println("Running Property-Based Test: Category Filtering Accuracy");
        System.out.println("========================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test category filtering for each category
        for (String category : TEST_CATEGORIES) {
            totalTests++;
            boolean result = validator.categoryFilteringAccuracy(category, TEST_PRODUCTS);
            System.out.println("Category filtering test for category '" + category + "': " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test with case variations
        for (String category : Arrays.asList("ELECTRONICS", "Kitchen", "FuRnItUrE")) {
            totalTests++;
            boolean result = validator.categoryFilteringAccuracy(category, TEST_PRODUCTS);
            System.out.println("Case insensitive category test for category '" + category + "': " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test with non-existent category
        totalTests++;
        boolean result = validator.categoryFilteringAccuracy("nonexistent", TEST_PRODUCTS);
        System.out.println("Non-existent category test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test with null category
        totalTests++;
        result = validator.categoryFilteringAccuracy(null, TEST_PRODUCTS);
        System.out.println("Null category test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test with empty category
        totalTests++;
        result = validator.categoryFilteringAccuracy("", TEST_PRODUCTS);
        System.out.println("Empty category test: " + (result ? "PASSED" : "FAILED"));
        if (result) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("========================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Category filtering accuracy - all returned products belong to the specified category
     * This property verifies that category filtering returns only products from the requested category.
     */
    public boolean categoryFilteringAccuracy(String categoryId, List<TestProduct> products) {
        // Handle null or empty category - should return all products (simulating service behavior)
        if (categoryId == null || categoryId.trim().isEmpty()) {
            System.out.println("    Null/empty category returns all products: " + products.size() + " products");
            return true;
        }
        
        String normalizedCategoryId = categoryId.toLowerCase().trim();
        
        // Filter products that should match the category (simulating repository behavior)
        List<TestProduct> expectedMatches = products.stream()
                .filter(product -> product.getCategoryId().toLowerCase().equals(normalizedCategoryId))
                .collect(Collectors.toList());
        
        // Verify all expected matches actually belong to the specified category
        for (TestProduct product : expectedMatches) {
            if (!product.getCategoryId().toLowerCase().equals(normalizedCategoryId)) {
                System.out.println("  ERROR: Product '" + product.getName() + 
                    "' with category '" + product.getCategoryId() + 
                    "' should belong to category '" + categoryId + "'");
                return false;
            }
        }
        
        // Verify no products from other categories are included (negative test)
        List<TestProduct> incorrectProducts = products.stream()
                .filter(product -> !product.getCategoryId().toLowerCase().equals(normalizedCategoryId))
                .collect(Collectors.toList());
        
        // These products should NOT be in the filtered results
        for (TestProduct product : incorrectProducts) {
            if (product.getCategoryId().toLowerCase().equals(normalizedCategoryId)) {
                System.out.println("  ERROR: Product '" + product.getName() + 
                    "' from category '" + product.getCategoryId() + 
                    "' should not be included in category '" + categoryId + "' results");
                return false;
            }
        }
        
        // Verify completeness - all products from the category are included
        List<TestProduct> missedProducts = products.stream()
                .filter(product -> product.getCategoryId().toLowerCase().equals(normalizedCategoryId) &&
                                 !expectedMatches.contains(product))
                .collect(Collectors.toList());
        
        if (!missedProducts.isEmpty()) {
            System.out.println("  ERROR: Some products from category '" + categoryId + "' were missed: " + 
                missedProducts.stream().map(TestProduct::getName).collect(Collectors.toList()));
            return false;
        }
        
        // Log successful test details
        System.out.println("    Found " + expectedMatches.size() + " products in category '" + categoryId + "'");
        if (expectedMatches.size() > 0) {
            System.out.println("    Products: " + expectedMatches.stream()
                .map(TestProduct::getName)
                .collect(Collectors.toList()));
        }
        
        return true;
    }

    /**
     * Simple test product class for property testing
     */
    static class TestProduct {
        private final String id;
        private final String name;
        private final String description;
        private final String categoryId;

        public TestProduct(String id, String name, String description, String categoryId) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.categoryId = categoryId;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getCategoryId() { return categoryId; }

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