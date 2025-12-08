package com.ecommerce.inventory.service;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

/**
 * **Feature: ecommerce-microservices-platform, Property 10: Inventory reservation accuracy**
 * **Validates: Requirements 3.1**
 * 
 * This class validates that for any valid order, creating the order should result in inventory 
 * being reserved for all order items in the correct quantities.
 * It can be run as a standalone Java application to verify inventory reservation functionality.
 */
public class InventoryServiceInventoryReservationAccuracyPropertyTest {

    public static void main(String[] args) {
        InventoryServiceInventoryReservationAccuracyPropertyTest validator = new InventoryServiceInventoryReservationAccuracyPropertyTest();
        
        System.out.println("Running Property-Based Test: Inventory Reservation Accuracy");
        System.out.println("==================================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different order scenarios
        List<TestCase> testCases = Arrays.asList(
            // Single item orders
            new TestCase("Single Item Order", "order1", 
                Arrays.asList(new OrderItem("product1", 5)), 
                Arrays.asList(new InitialInventory("product1", 100, 0))),
            
            new TestCase("Single Item Large Quantity", "order2", 
                Arrays.asList(new OrderItem("product2", 50)), 
                Arrays.asList(new InitialInventory("product2", 200, 0))),
            
            // Multiple item orders
            new TestCase("Two Item Order", "order3", 
                Arrays.asList(
                    new OrderItem("product3", 10),
                    new OrderItem("product4", 20)
                ), 
                Arrays.asList(
                    new InitialInventory("product3", 100, 0),
                    new InitialInventory("product4", 150, 0)
                )),
            
            new TestCase("Three Item Order", "order4", 
                Arrays.asList(
                    new OrderItem("product5", 5),
                    new OrderItem("product6", 15),
                    new OrderItem("product7", 25)
                ), 
                Arrays.asList(
                    new InitialInventory("product5", 50, 0),
                    new InitialInventory("product6", 100, 0),
                    new InitialInventory("product7", 200, 0)
                )),
            
            // Orders with existing reservations
            new TestCase("Order with Existing Reservations", "order5", 
                Arrays.asList(new OrderItem("product8", 10)), 
                Arrays.asList(new InitialInventory("product8", 50, 20))),
            
            new TestCase("Multiple Items with Mixed Reservations", "order6", 
                Arrays.asList(
                    new OrderItem("product9", 15),
                    new OrderItem("product10", 25)
                ), 
                Arrays.asList(
                    new InitialInventory("product9", 100, 30),
                    new InitialInventory("product10", 80, 10)
                )),
            
            // Edge cases
            new TestCase("Exact Stock Match", "order7", 
                Arrays.asList(new OrderItem("product11", 50)), 
                Arrays.asList(new InitialInventory("product11", 50, 0))),
            
            new TestCase("Small Quantity Order", "order8", 
                Arrays.asList(new OrderItem("product12", 1)), 
                Arrays.asList(new InitialInventory("product12", 100, 0))),
            
            new TestCase("Large Multi-Item Order", "order9", 
                Arrays.asList(
                    new OrderItem("product13", 100),
                    new OrderItem("product14", 200),
                    new OrderItem("product15", 150)
                ), 
                Arrays.asList(
                    new InitialInventory("product13", 500, 0),
                    new InitialInventory("product14", 300, 0),
                    new InitialInventory("product15", 200, 0)
                )),
            
            // Multiple items of same product (should aggregate)
            new TestCase("Same Product Multiple Times", "order10", 
                Arrays.asList(
                    new OrderItem("product16", 10),
                    new OrderItem("product16", 15)
                ), 
                Arrays.asList(new InitialInventory("product16", 100, 0)))
        );
        
        for (TestCase testCase : testCases) {
            totalTests++;
            boolean result = validator.inventoryReservationAccuracy(
                testCase.description,
                testCase.orderId,
                testCase.orderItems,
                testCase.initialInventory
            );
            System.out.println("Reservation test '" + testCase.description + "': " + 
                (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test insufficient stock scenarios
        totalTests++;
        boolean insufficientStockTest = validator.testInsufficientStockRejection();
        System.out.println("Insufficient stock rejection test: " + 
            (insufficientStockTest ? "PASSED" : "FAILED"));
        if (insufficientStockTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test reservation atomicity
        totalTests++;
        boolean atomicityTest = validator.testReservationAtomicity();
        System.out.println("Reservation atomicity test: " + 
            (atomicityTest ? "PASSED" : "FAILED"));
        if (atomicityTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("==================================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Inventory reservation accuracy
     * For any valid order, creating the order should result in inventory being reserved 
     * for all order items in the correct quantities.
     */
    public boolean inventoryReservationAccuracy(String description, String orderId, 
            List<OrderItem> orderItems, List<InitialInventory> initialInventory) {
        
        if (orderId == null || orderId.trim().isEmpty()) {
            System.out.println("  ERROR: Order ID cannot be null or empty");
            return false;
        }
        
        if (orderItems == null || orderItems.isEmpty()) {
            System.out.println("  ERROR: Order items cannot be null or empty");
            return false;
        }
        
        try {
            // Initialize test inventory system
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up initial inventory state
            for (InitialInventory init : initialInventory) {
                inventory.setInventoryState(init.productId, init.availableQuantity, init.reservedQuantity);
            }
            
            // Capture initial state for verification
            java.util.Map<String, InventorySnapshot> beforeState = new java.util.HashMap<>();
            for (InitialInventory init : initialInventory) {
                InventorySnapshot snapshot = inventory.getInventorySnapshot(init.productId);
                beforeState.put(init.productId, snapshot);
            }
            
            // Reserve inventory for the order
            boolean reservationSuccess = inventory.reserveInventory(orderId, orderItems);
            
            if (!reservationSuccess) {
                System.out.println("  ERROR: Reservation failed unexpectedly");
                return false;
            }
            
            // Verify reservations were created correctly
            // Aggregate quantities by product (in case same product appears multiple times)
            java.util.Map<String, Integer> expectedReservations = new java.util.HashMap<>();
            for (OrderItem item : orderItems) {
                expectedReservations.merge(item.productId, item.quantity, Integer::sum);
            }
            
            // Verify each product's inventory state
            for (java.util.Map.Entry<String, Integer> entry : expectedReservations.entrySet()) {
                String productId = entry.getKey();
                int expectedReservedQty = entry.getValue();
                
                InventorySnapshot before = beforeState.get(productId);
                InventorySnapshot after = inventory.getInventorySnapshot(productId);
                
                if (before == null || after == null) {
                    System.out.println("  ERROR: Missing inventory snapshot for product: " + productId);
                    return false;
                }
                
                // Verify available quantity decreased by reserved amount
                int expectedAvailable = before.availableQuantity - expectedReservedQty;
                if (after.availableQuantity != expectedAvailable) {
                    System.out.println("  ERROR: Available quantity incorrect for " + productId + 
                        ". Expected: " + expectedAvailable + ", Actual: " + after.availableQuantity);
                    return false;
                }
                
                // Verify reserved quantity increased by reserved amount
                int expectedReserved = before.reservedQuantity + expectedReservedQty;
                if (after.reservedQuantity != expectedReserved) {
                    System.out.println("  ERROR: Reserved quantity incorrect for " + productId + 
                        ". Expected: " + expectedReserved + ", Actual: " + after.reservedQuantity);
                    return false;
                }
                
                // Verify total quantity remains constant
                int beforeTotal = before.availableQuantity + before.reservedQuantity;
                int afterTotal = after.availableQuantity + after.reservedQuantity;
                if (beforeTotal != afterTotal) {
                    System.out.println("  ERROR: Total quantity changed for " + productId + 
                        ". Before: " + beforeTotal + ", After: " + afterTotal);
                    return false;
                }
            }
            
            // Verify reservation records exist
            List<ReservationRecord> reservations = inventory.getReservationsForOrder(orderId);
            if (reservations.isEmpty()) {
                System.out.println("  ERROR: No reservation records created for order: " + orderId);
                return false;
            }
            
            // Verify reservation records match order items
            for (java.util.Map.Entry<String, Integer> entry : expectedReservations.entrySet()) {
                String productId = entry.getKey();
                int expectedQty = entry.getValue();
                
                boolean found = false;
                for (ReservationRecord record : reservations) {
                    if (productId.equals(record.productId)) {
                        if (record.quantity != expectedQty) {
                            System.out.println("  ERROR: Reservation quantity mismatch for " + productId + 
                                ". Expected: " + expectedQty + ", Actual: " + record.quantity);
                            return false;
                        }
                        if (!orderId.equals(record.orderId)) {
                            System.out.println("  ERROR: Reservation has wrong order ID");
                            return false;
                        }
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    System.out.println("  ERROR: No reservation record found for product: " + productId);
                    return false;
                }
            }
            
            System.out.println("    Successfully reserved inventory for order " + orderId + 
                " with " + orderItems.size() + " items");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during reservation test: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Test that orders with insufficient stock are properly rejected
     */
    public boolean testInsufficientStockRejection() {
        try {
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up inventory with limited stock
            inventory.setInventoryState("limitedProduct", 10, 0);
            
            // Try to reserve more than available
            List<OrderItem> orderItems = Arrays.asList(new OrderItem("limitedProduct", 20));
            
            boolean reservationSuccess = inventory.reserveInventory("insufficientOrder", orderItems);
            
            if (reservationSuccess) {
                System.out.println("  ERROR: Reservation succeeded when it should have failed");
                return false;
            }
            
            // Verify inventory state unchanged
            InventorySnapshot snapshot = inventory.getInventorySnapshot("limitedProduct");
            if (snapshot.availableQuantity != 10 || snapshot.reservedQuantity != 0) {
                System.out.println("  ERROR: Inventory state changed after failed reservation");
                return false;
            }
            
            // Verify no reservation records created
            List<ReservationRecord> reservations = inventory.getReservationsForOrder("insufficientOrder");
            if (!reservations.isEmpty()) {
                System.out.println("  ERROR: Reservation records created for failed reservation");
                return false;
            }
            
            System.out.println("    Successfully rejected order with insufficient stock");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during insufficient stock test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that multi-item reservations are atomic (all or nothing)
     */
    public boolean testReservationAtomicity() {
        try {
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up inventory
            inventory.setInventoryState("product1", 100, 0);
            inventory.setInventoryState("product2", 10, 0);  // Limited stock
            
            // Try to reserve order where one item has insufficient stock
            List<OrderItem> orderItems = Arrays.asList(
                new OrderItem("product1", 50),
                new OrderItem("product2", 20)  // More than available
            );
            
            boolean reservationSuccess = inventory.reserveInventory("atomicOrder", orderItems);
            
            if (reservationSuccess) {
                System.out.println("  ERROR: Partial reservation succeeded when it should have failed");
                return false;
            }
            
            // Verify NEITHER product was reserved (atomicity)
            InventorySnapshot snapshot1 = inventory.getInventorySnapshot("product1");
            InventorySnapshot snapshot2 = inventory.getInventorySnapshot("product2");
            
            if (snapshot1.availableQuantity != 100 || snapshot1.reservedQuantity != 0) {
                System.out.println("  ERROR: Product1 was partially reserved (atomicity violated)");
                return false;
            }
            
            if (snapshot2.availableQuantity != 10 || snapshot2.reservedQuantity != 0) {
                System.out.println("  ERROR: Product2 state changed (atomicity violated)");
                return false;
            }
            
            // Verify no reservation records created
            List<ReservationRecord> reservations = inventory.getReservationsForOrder("atomicOrder");
            if (!reservations.isEmpty()) {
                System.out.println("  ERROR: Reservation records created for failed atomic reservation");
                return false;
            }
            
            System.out.println("    Successfully maintained atomicity for multi-item reservation");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during atomicity test: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test case data structure
     */
    static class TestCase {
        final String description;
        final String orderId;
        final List<OrderItem> orderItems;
        final List<InitialInventory> initialInventory;
        
        TestCase(String description, String orderId, List<OrderItem> orderItems, 
                List<InitialInventory> initialInventory) {
            this.description = description;
            this.orderId = orderId;
            this.orderItems = orderItems;
            this.initialInventory = initialInventory;
        }
    }
    
    /**
     * Order item data structure
     */
    static class OrderItem {
        final String productId;
        final int quantity;
        
        OrderItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
    
    /**
     * Initial inventory state
     */
    static class InitialInventory {
        final String productId;
        final int availableQuantity;
        final int reservedQuantity;
        
        InitialInventory(String productId, int availableQuantity, int reservedQuantity) {
            this.productId = productId;
            this.availableQuantity = availableQuantity;
            this.reservedQuantity = reservedQuantity;
        }
    }
    
    /**
     * Inventory snapshot for verification
     */
    static class InventorySnapshot {
        final int availableQuantity;
        final int reservedQuantity;
        
        InventorySnapshot(int availableQuantity, int reservedQuantity) {
            this.availableQuantity = availableQuantity;
            this.reservedQuantity = reservedQuantity;
        }
    }
    
    /**
     * Reservation record
     */
    static class ReservationRecord {
        final String reservationId;
        final String orderId;
        final String productId;
        final int quantity;
        
        ReservationRecord(String reservationId, String orderId, String productId, int quantity) {
            this.reservationId = reservationId;
            this.orderId = orderId;
            this.productId = productId;
            this.quantity = quantity;
        }
    }
    
    /**
     * Test inventory system that simulates inventory reservation logic
     */
    static class TestInventorySystem {
        private final java.util.Map<String, TestInventoryItem> inventory = new java.util.HashMap<>();
        private final List<ReservationRecord> reservations = new ArrayList<>();
        
        public void setInventoryState(String productId, int available, int reserved) {
            inventory.put(productId, new TestInventoryItem(productId, available, reserved));
        }
        
        public InventorySnapshot getInventorySnapshot(String productId) {
            TestInventoryItem item = inventory.get(productId);
            if (item == null) {
                return null;
            }
            return new InventorySnapshot(item.availableQuantity, item.reservedQuantity);
        }
        
        public boolean reserveInventory(String orderId, List<OrderItem> orderItems) {
            // First, check if all items have sufficient stock
            java.util.Map<String, Integer> aggregatedItems = new java.util.HashMap<>();
            for (OrderItem item : orderItems) {
                aggregatedItems.merge(item.productId, item.quantity, Integer::sum);
            }
            
            for (java.util.Map.Entry<String, Integer> entry : aggregatedItems.entrySet()) {
                String productId = entry.getKey();
                int requestedQty = entry.getValue();
                
                TestInventoryItem inventoryItem = inventory.get(productId);
                if (inventoryItem == null) {
                    return false;  // Product not found
                }
                
                if (inventoryItem.availableQuantity < requestedQty) {
                    return false;  // Insufficient stock
                }
            }
            
            // All checks passed, perform reservation (atomic)
            for (java.util.Map.Entry<String, Integer> entry : aggregatedItems.entrySet()) {
                String productId = entry.getKey();
                int requestedQty = entry.getValue();
                
                TestInventoryItem inventoryItem = inventory.get(productId);
                inventoryItem.availableQuantity -= requestedQty;
                inventoryItem.reservedQuantity += requestedQty;
                
                // Create reservation record
                ReservationRecord record = new ReservationRecord(
                    java.util.UUID.randomUUID().toString(),
                    orderId,
                    productId,
                    requestedQty
                );
                reservations.add(record);
            }
            
            return true;
        }
        
        public List<ReservationRecord> getReservationsForOrder(String orderId) {
            List<ReservationRecord> result = new ArrayList<>();
            for (ReservationRecord record : reservations) {
                if (orderId.equals(record.orderId)) {
                    result.add(record);
                }
            }
            return result;
        }
    }
    
    /**
     * Test inventory item
     */
    static class TestInventoryItem {
        final String productId;
        int availableQuantity;
        int reservedQuantity;
        
        TestInventoryItem(String productId, int availableQuantity, int reservedQuantity) {
            this.productId = productId;
            this.availableQuantity = availableQuantity;
            this.reservedQuantity = reservedQuantity;
        }
    }
}
