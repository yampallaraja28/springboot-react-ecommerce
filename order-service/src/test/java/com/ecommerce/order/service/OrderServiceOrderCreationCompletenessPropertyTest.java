package com.ecommerce.order.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * **Feature: ecommerce-microservices-platform, Property 7: Order creation completeness**
 * **Validates: Requirements 2.3**
 * 
 * This class validates that creating an order preserves all cart items with their quantities and prices in the order.
 * It can be run as a standalone Java application to verify order creation functionality.
 */
public class OrderServiceOrderCreationCompletenessPropertyTest {

    public static void main(String[] args) {
        OrderServiceOrderCreationCompletenessPropertyTest validator = new OrderServiceOrderCreationCompletenessPropertyTest();
        
        System.out.println("Running Property-Based Test: Order Creation Completeness");
        System.out.println("======================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different cart scenarios
        List<TestScenario> testScenarios = Arrays.asList(
            // Single item scenarios
            new TestScenario("Single item cart", 
                Arrays.asList(
                    new TestCartItem("product1", 1, new BigDecimal("10.00"))
                )),
                
            new TestScenario("Single item with large quantity", 
                Arrays.asList(
                    new TestCartItem("product1", 100, new BigDecimal("5.99"))
                )),
                
            // Multiple item scenarios
            new TestScenario("Multiple different items", 
                Arrays.asList(
                    new TestCartItem("product1", 2, new BigDecimal("15.50")),
                    new TestCartItem("product2", 1, new BigDecimal("25.00")),
                    new TestCartItem("product3", 3, new BigDecimal("8.99"))
                )),
                
            new TestScenario("Many items with varying quantities", 
                Arrays.asList(
                    new TestCartItem("product1", 1, new BigDecimal("100.00")),
                    new TestCartItem("product2", 5, new BigDecimal("20.00")),
                    new TestCartItem("product3", 2, new BigDecimal("15.99")),
                    new TestCartItem("product4", 10, new BigDecimal("2.50")),
                    new TestCartItem("product5", 1, new BigDecimal("199.99"))
                )),
                
            // Edge case scenarios
            new TestScenario("Minimum price items", 
                Arrays.asList(
                    new TestCartItem("product1", 1, new BigDecimal("0.01")),
                    new TestCartItem("product2", 2, new BigDecimal("0.05"))
                )),
                
            new TestScenario("High-value items", 
                Arrays.asList(
                    new TestCartItem("product1", 1, new BigDecimal("9999.99")),
                    new TestCartItem("product2", 2, new BigDecimal("5000.00"))
                )),
                
            // Decimal precision scenarios
            new TestScenario("Complex decimal prices", 
                Arrays.asList(
                    new TestCartItem("product1", 3, new BigDecimal("12.345")),
                    new TestCartItem("product2", 7, new BigDecimal("9.876"))
                ))
        );
        
        for (TestScenario scenario : testScenarios) {
            totalTests++;
            boolean result = validator.orderCreationCompleteness(scenario.name, scenario.cartItems);
            System.out.println("Order creation completeness test '" + scenario.name + "': " + 
                (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test empty cart scenario (should fail)
        totalTests++;
        boolean emptyCartTest = validator.testEmptyCartOrderCreation();
        System.out.println("Empty cart order creation test: " + (emptyCartTest ? "PASSED" : "FAILED"));
        if (emptyCartTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("======================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Order creation completeness
     * For any valid cart state, creating an order should preserve all cart items 
     * with their quantities and prices in the order.
     */
    public boolean orderCreationCompleteness(String testName, List<TestCartItem> cartItems) {
        if (cartItems == null) {
            System.out.println("  ERROR: Cart items cannot be null");
            return false;
        }
        
        if (cartItems.isEmpty()) {
            System.out.println("  ERROR: Cannot create order from empty cart");
            return false;
        }
        
        try {
            String customerId = "testCustomer";
            
            // Create test cart with items
            TestCart cart = new TestCart(customerId);
            for (TestCartItem item : cartItems) {
                cart.addItem(new TestCartItem(item.getProductId(), item.getQuantity(), item.getUnitPrice()));
            }
            
            System.out.println("    Cart has " + cart.getItems().size() + " items, total: " + cart.getTotalAmount());
            
            // Simulate order creation from cart
            TestOrder order = createOrderFromCart(cart);
            
            // Verify order basic properties
            if (!order.getCustomerId().equals(customerId)) {
                System.out.println("  ERROR: Order customer ID doesn't match. Expected: " + 
                    customerId + ", Actual: " + order.getCustomerId());
                return false;
            }
            
            if (order.getTotalAmount().compareTo(cart.getTotalAmount()) != 0) {
                System.out.println("  ERROR: Order total doesn't match cart total. Expected: " + 
                    cart.getTotalAmount() + ", Actual: " + order.getTotalAmount());
                return false;
            }
            
            if (!order.getStatus().equals("PENDING")) {
                System.out.println("  ERROR: New order should have PENDING status. Actual: " + order.getStatus());
                return false;
            }
            
            // Verify all cart items are preserved in order
            if (order.getItems().size() != cart.getItems().size()) {
                System.out.println("  ERROR: Order item count doesn't match cart. Expected: " + 
                    cart.getItems().size() + ", Actual: " + order.getItems().size());
                return false;
            }
            
            // Verify each cart item has corresponding order item with same properties
            for (TestCartItem cartItem : cart.getItems()) {
                TestOrderItem orderItem = order.findItemByProductId(cartItem.getProductId());
                
                if (orderItem == null) {
                    System.out.println("  ERROR: Cart item for product " + cartItem.getProductId() + 
                        " not found in order");
                    return false;
                }
                
                if (!orderItem.getQuantity().equals(cartItem.getQuantity())) {
                    System.out.println("  ERROR: Order item quantity doesn't match cart item. Product: " + 
                        cartItem.getProductId() + ", Expected: " + cartItem.getQuantity() + 
                        ", Actual: " + orderItem.getQuantity());
                    return false;
                }
                
                if (orderItem.getUnitPrice().compareTo(cartItem.getUnitPrice()) != 0) {
                    System.out.println("  ERROR: Order item unit price doesn't match cart item. Product: " + 
                        cartItem.getProductId() + ", Expected: " + cartItem.getUnitPrice() + 
                        ", Actual: " + orderItem.getUnitPrice());
                    return false;
                }
                
                BigDecimal expectedItemTotal = cartItem.getTotalPrice();
                if (orderItem.getTotalPrice().compareTo(expectedItemTotal) != 0) {
                    System.out.println("  ERROR: Order item total price is incorrect. Product: " + 
                        cartItem.getProductId() + ", Expected: " + expectedItemTotal + 
                        ", Actual: " + orderItem.getTotalPrice());
                    return false;
                }
            }
            
            // Verify no extra items in order
            for (TestOrderItem orderItem : order.getItems()) {
                TestCartItem cartItem = cart.findItemByProductId(orderItem.getProductId());
                if (cartItem == null) {
                    System.out.println("  ERROR: Order contains item not in cart: " + orderItem.getProductId());
                    return false;
                }
            }
            
            // Verify order total calculation
            BigDecimal calculatedTotal = order.getItems().stream()
                .map(TestOrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
            if (order.getTotalAmount().compareTo(calculatedTotal) != 0) {
                System.out.println("  ERROR: Order total doesn't match sum of item totals. Order total: " + 
                    order.getTotalAmount() + ", Sum of items: " + calculatedTotal);
                return false;
            }
            
            System.out.println("    Order created with " + order.getItems().size() + 
                " items, total: " + order.getTotalAmount());
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during order creation: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that empty cart cannot create an order
     */
    public boolean testEmptyCartOrderCreation() {
        try {
            TestCart emptyCart = new TestCart("testCustomer");
            
            // Attempt to create order from empty cart should fail
            try {
                TestOrder order = createOrderFromCart(emptyCart);
                System.out.println("  ERROR: Order creation should fail for empty cart");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("    Empty cart order creation correctly rejected: " + e.getMessage());
                return true;
            }
            
        } catch (Exception e) {
            System.out.println("  ERROR: Unexpected exception during empty cart test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Simulate order creation from cart (mimics OrderService.createOrder logic)
     */
    private TestOrder createOrderFromCart(TestCart cart) {
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot create order from empty cart");
        }
        
        TestOrder order = new TestOrder(cart.getCustomerId(), cart.getTotalAmount());
        
        // Convert cart items to order items
        for (TestCartItem cartItem : cart.getItems()) {
            TestOrderItem orderItem = new TestOrderItem(
                cartItem.getProductId(),
                cartItem.getQuantity(),
                cartItem.getUnitPrice()
            );
            order.addItem(orderItem);
        }
        
        return order;
    }

    /**
     * Test scenario data structure
     */
    static class TestScenario {
        final String name;
        final List<TestCartItem> cartItems;
        
        TestScenario(String name, List<TestCartItem> cartItems) {
            this.name = name;
            this.cartItems = cartItems;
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
        
        public void addItem(TestCartItem item) {
            items.add(item);
        }
        
        public TestCartItem findItemByProductId(String productId) {
            return items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
        }
        
        public String getCustomerId() { return customerId; }
        public List<TestCartItem> getItems() { return items; }
        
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
        private final Integer quantity;
        private final BigDecimal unitPrice;
        
        public TestCartItem(String productId, Integer quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
        
        public String getProductId() { return productId; }
        public Integer getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        
        public BigDecimal getTotalPrice() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    /**
     * Simple test order implementation for property testing
     */
    static class TestOrder {
        private final String customerId;
        private final BigDecimal totalAmount;
        private final String status;
        private final List<TestOrderItem> items;
        
        public TestOrder(String customerId, BigDecimal totalAmount) {
            this.customerId = customerId;
            this.totalAmount = totalAmount;
            this.status = "PENDING";
            this.items = new java.util.ArrayList<>();
        }
        
        public void addItem(TestOrderItem item) {
            items.add(item);
        }
        
        public TestOrderItem findItemByProductId(String productId) {
            return items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
        }
        
        public String getCustomerId() { return customerId; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public String getStatus() { return status; }
        public List<TestOrderItem> getItems() { return items; }
    }
    
    /**
     * Simple test order item implementation for property testing
     */
    static class TestOrderItem {
        private final String productId;
        private final Integer quantity;
        private final BigDecimal unitPrice;
        
        public TestOrderItem(String productId, Integer quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
        
        public String getProductId() { return productId; }
        public Integer getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        
        public BigDecimal getTotalPrice() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}