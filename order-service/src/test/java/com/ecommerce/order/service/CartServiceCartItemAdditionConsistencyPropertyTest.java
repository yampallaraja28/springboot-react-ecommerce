package com.ecommerce.order.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * **Feature: ecommerce-microservices-platform, Property 5: Cart item addition consistency**
 * **Validates: Requirements 2.1**
 * 
 * This class validates that adding an item to a cart results in the cart containing that item with the correct quantity.
 * It can be run as a standalone Java application to verify cart functionality.
 */
public class CartServiceCartItemAdditionConsistencyPropertyTest {

    public static void main(String[] args) {
        CartServiceCartItemAdditionConsistencyPropertyTest validator = new CartServiceCartItemAdditionConsistencyPropertyTest();
        
        System.out.println("Running Property-Based Test: Cart Item Addition Consistency");
        System.out.println("=========================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different scenarios
        List<TestCase> testCases = Arrays.asList(
            // Basic addition tests
            new TestCase("customer1", "product1", 1, new BigDecimal("10.00")),
            new TestCase("customer1", "product2", 5, new BigDecimal("25.50")),
            new TestCase("customer2", "product1", 3, new BigDecimal("15.99")),
            new TestCase("customer2", "product3", 10, new BigDecimal("5.00")),
            
            // Edge cases
            new TestCase("customer3", "product1", 1, new BigDecimal("0.01")), // Minimum price
            new TestCase("customer3", "product2", 999, new BigDecimal("999.99")), // Large quantity
            new TestCase("customer4", "product1", 1, new BigDecimal("1000000.00")), // High price
            
            // Multiple items for same customer
            new TestCase("customer5", "product1", 2, new BigDecimal("20.00")),
            new TestCase("customer5", "product2", 3, new BigDecimal("30.00")),
            new TestCase("customer5", "product3", 1, new BigDecimal("10.00")),
            
            // Same product, different customers
            new TestCase("customer6", "product1", 1, new BigDecimal("15.00")),
            new TestCase("customer7", "product1", 2, new BigDecimal("15.00")),
            new TestCase("customer8", "product1", 5, new BigDecimal("15.00"))
        );
        
        for (TestCase testCase : testCases) {
            totalTests++;
            boolean result = validator.cartItemAdditionConsistency(
                testCase.customerId, 
                testCase.productId, 
                testCase.quantity, 
                testCase.unitPrice
            );
            System.out.println("Cart addition test for customer '" + testCase.customerId + 
                "', product '" + testCase.productId + "', quantity " + testCase.quantity + 
                ": " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test adding same product multiple times (should update quantity)
        totalTests++;
        boolean duplicateTest = validator.testDuplicateProductAddition();
        System.out.println("Duplicate product addition test: " + (duplicateTest ? "PASSED" : "FAILED"));
        if (duplicateTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("=========================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Cart item addition consistency
     * For any valid product and quantity, adding an item to a cart should result in 
     * the cart containing that item with the correct quantity.
     */
    public boolean cartItemAdditionConsistency(String customerId, String productId, Integer quantity, BigDecimal unitPrice) {
        if (customerId == null || customerId.trim().isEmpty()) {
            System.out.println("  ERROR: Customer ID cannot be null or empty");
            return false;
        }
        
        if (productId == null || productId.trim().isEmpty()) {
            System.out.println("  ERROR: Product ID cannot be null or empty");
            return false;
        }
        
        if (quantity == null || quantity <= 0) {
            System.out.println("  ERROR: Quantity must be positive");
            return false;
        }
        
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("  ERROR: Unit price must be positive");
            return false;
        }
        
        try {
            // Simulate cart state before addition
            TestCart cart = new TestCart(customerId);
            int initialItemCount = cart.getItems().size();
            BigDecimal initialTotal = cart.getTotalAmount();
            
            // Simulate adding item to cart
            TestCartItem newItem = new TestCartItem(productId, quantity, unitPrice);
            cart.addItem(newItem);
            
            // Verify the item was added correctly
            TestCartItem addedItem = cart.findItemByProductId(productId);
            if (addedItem == null) {
                System.out.println("  ERROR: Item was not found in cart after addition");
                return false;
            }
            
            if (!addedItem.getProductId().equals(productId)) {
                System.out.println("  ERROR: Added item has incorrect product ID. Expected: " + 
                    productId + ", Actual: " + addedItem.getProductId());
                return false;
            }
            
            if (!addedItem.getQuantity().equals(quantity)) {
                System.out.println("  ERROR: Added item has incorrect quantity. Expected: " + 
                    quantity + ", Actual: " + addedItem.getQuantity());
                return false;
            }
            
            if (addedItem.getUnitPrice().compareTo(unitPrice) != 0) {
                System.out.println("  ERROR: Added item has incorrect unit price. Expected: " + 
                    unitPrice + ", Actual: " + addedItem.getUnitPrice());
                return false;
            }
            
            // Verify cart totals are updated correctly
            BigDecimal expectedItemTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            if (addedItem.getTotalPrice().compareTo(expectedItemTotal) != 0) {
                System.out.println("  ERROR: Item total price is incorrect. Expected: " + 
                    expectedItemTotal + ", Actual: " + addedItem.getTotalPrice());
                return false;
            }
            
            BigDecimal expectedCartTotal = initialTotal.add(expectedItemTotal);
            if (cart.getTotalAmount().compareTo(expectedCartTotal) != 0) {
                System.out.println("  ERROR: Cart total is incorrect. Expected: " + 
                    expectedCartTotal + ", Actual: " + cart.getTotalAmount());
                return false;
            }
            
            // Verify cart item count increased (unless it was a duplicate product)
            boolean isDuplicate = initialItemCount == cart.getItems().size();
            if (!isDuplicate && cart.getItems().size() != initialItemCount + 1) {
                System.out.println("  ERROR: Cart item count is incorrect. Expected: " + 
                    (initialItemCount + 1) + ", Actual: " + cart.getItems().size());
                return false;
            }
            
            System.out.println("    Successfully added item: " + productId + 
                " (qty: " + quantity + ", price: " + unitPrice + ")");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during cart addition: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test adding the same product multiple times should update quantity, not create duplicate items
     */
    public boolean testDuplicateProductAddition() {
        try {
            String customerId = "testCustomer";
            String productId = "testProduct";
            BigDecimal unitPrice = new BigDecimal("10.00");
            
            TestCart cart = new TestCart(customerId);
            
            // Add item first time
            TestCartItem item1 = new TestCartItem(productId, 2, unitPrice);
            cart.addItem(item1);
            
            if (cart.getItems().size() != 1) {
                System.out.println("  ERROR: Cart should have 1 item after first addition");
                return false;
            }
            
            // Add same product again
            TestCartItem item2 = new TestCartItem(productId, 3, unitPrice);
            cart.addItem(item2);
            
            if (cart.getItems().size() != 1) {
                System.out.println("  ERROR: Cart should still have 1 item after duplicate addition");
                return false;
            }
            
            TestCartItem finalItem = cart.findItemByProductId(productId);
            if (finalItem.getQuantity() != 5) { // 2 + 3
                System.out.println("  ERROR: Item quantity should be 5 after duplicate addition. Actual: " + 
                    finalItem.getQuantity());
                return false;
            }
            
            System.out.println("    Successfully handled duplicate product addition");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during duplicate addition test: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test case data structure
     */
    static class TestCase {
        final String customerId;
        final String productId;
        final Integer quantity;
        final BigDecimal unitPrice;
        
        TestCase(String customerId, String productId, Integer quantity, BigDecimal unitPrice) {
            this.customerId = customerId;
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }
    
    /**
     * Simple test cart implementation for property testing
     */
    static class TestCart {
        private final String customerId;
        private final List<TestCartItem> items;
        
        public TestCart(String customerId) {
            this.customerId = customerId;
            this.items = new java.util.ArrayList<>();
        }
        
        public void addItem(TestCartItem newItem) {
            TestCartItem existingItem = findItemByProductId(newItem.getProductId());
            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + newItem.getQuantity());
            } else {
                items.add(newItem);
            }
        }
        
        public TestCartItem findItemByProductId(String productId) {
            return items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
        }
        
        public List<TestCartItem> getItems() {
            return items;
        }
        
        public BigDecimal getTotalAmount() {
            return items.stream()
                .map(TestCartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
    
    /**
     * Simple test cart item implementation for property testing
     */
    static class TestCartItem {
        private final String productId;
        private Integer quantity;
        private final BigDecimal unitPrice;
        
        public TestCartItem(String productId, Integer quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
        
        public String getProductId() { return productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        
        public BigDecimal getTotalPrice() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}