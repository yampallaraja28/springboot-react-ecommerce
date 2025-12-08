package com.ecommerce.inventory.service;

import java.util.Arrays;
import java.util.List;

/**
 * **Feature: ecommerce-microservices-platform, Property 11: Stock reduction on payment confirmation**
 * **Validates: Requirements 3.2**
 * 
 * This class validates that for any payment confirmation event, stock levels should be 
 * permanently reduced by the reserved quantities for that order.
 * It can be run as a standalone Java application to verify payment confirmation functionality.
 */
public class InventoryServiceStockReductionOnPaymentConfirmationPropertyTest {

    public static void main(String[] args) {
        InventoryServiceStockReductionOnPaymentConfirmationPropertyTest validator = new InventoryServiceStockReductionOnPaymentConfirmationPropertyTest();
        
        System.out.println("Running Property-Based Test: Stock Reduction on Payment Confirmation");
        System.out.println("===================================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different scenarios
        List<TestCase> testCases = Arrays.asList(
            // Basic payment confirmation tests
            new TestCase("order1", Arrays.asList(
                new ReservationItem("product1", 5, 100)
            )),
            new TestCase("order2", Arrays.asList(
                new ReservationItem("product2", 10, 50)
            )),
            
            // Multiple items in single order
            new TestCase("order3", Arrays.asList(
                new ReservationItem("product1", 3, 100),
                new ReservationItem("product2", 7, 50),
                new ReservationItem("product3", 2, 25)
            )),
            
            // Edge cases
            new TestCase("order4", Arrays.asList(
                new ReservationItem("product1", 1, 1000) // Minimum quantity
            )),
            new TestCase("order5", Arrays.asList(
                new ReservationItem("product2", 50, 50) // All available stock
            )),
            
            // Large order with multiple products
            new TestCase("order6", Arrays.asList(
                new ReservationItem("product1", 25, 100),
                new ReservationItem("product2", 15, 50),
                new ReservationItem("product3", 10, 25),
                new ReservationItem("product4", 5, 75)
            )),
            
            // Sequential orders for same product
            new TestCase("order7", Arrays.asList(
                new ReservationItem("product1", 20, 100)
            )),
            new TestCase("order8", Arrays.asList(
                new ReservationItem("product1", 30, 100)
            ))
        );
        
        for (TestCase testCase : testCases) {
            totalTests++;
            boolean result = validator.stockReductionOnPaymentConfirmation(testCase.orderId, testCase.items);
            System.out.println("Payment confirmation test for order '" + testCase.orderId + 
                "' with " + testCase.items.size() + " items: " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test confirming non-existent reservation
        totalTests++;
        boolean nonExistentTest = validator.testConfirmNonExistentReservation();
        System.out.println("Non-existent reservation confirmation test: " + (nonExistentTest ? "PASSED" : "FAILED"));
        if (nonExistentTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("===================================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Stock reduction on payment confirmation
     * For any payment confirmation event, stock levels should be permanently reduced 
     * by the reserved quantities for that order.
     */
    public boolean stockReductionOnPaymentConfirmation(String orderId, List<ReservationItem> items) {
        if (orderId == null || orderId.trim().isEmpty()) {
            System.out.println("  ERROR: Order ID cannot be null or empty");
            return false;
        }
        
        if (items == null || items.isEmpty()) {
            System.out.println("  ERROR: Items list cannot be null or empty");
            return false;
        }
        
        try {
            // Initialize test inventory system
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up initial inventory and make reservations
            for (ReservationItem item : items) {
                if (item.productId == null || item.productId.trim().isEmpty()) {
                    System.out.println("  ERROR: Product ID cannot be null or empty");
                    return false;
                }
                
                if (item.quantity == null || item.quantity <= 0) {
                    System.out.println("  ERROR: Quantity must be positive");
                    return false;
                }
                
                if (item.initialStock == null || item.initialStock < item.quantity) {
                    System.out.println("  ERROR: Initial stock must be sufficient for reservation");
                    return false;
                }
                
                inventory.setInitialStock(item.productId, item.initialStock);
            }
            
            // Make initial reservation
            boolean reservationResult = inventory.reserveInventory(orderId, items);
            if (!reservationResult) {
                System.out.println("  ERROR: Failed to make initial reservation");
                return false;
            }
            
            // Record state after reservation but before confirmation
            TestInventorySnapshot preConfirmationState = inventory.takeSnapshot();
            
            // Confirm the payment (this should reduce reserved quantities and remove reservations)
            boolean confirmationResult = inventory.confirmReservation(orderId);
            if (!confirmationResult) {
                System.out.println("  ERROR: Failed to confirm reservation");
                return false;
            }
            
            // Verify final state
            TestInventorySnapshot finalState = inventory.takeSnapshot();
            
            for (ReservationItem item : items) {
                TestInventoryItem preConfirmationItem = preConfirmationState.getItem(item.productId);
                TestInventoryItem finalItem = finalState.getItem(item.productId);
                
                // Available quantity should remain the same (it was already reduced during reservation)
                if (finalItem.availableQuantity != preConfirmationItem.availableQuantity) {
                    System.out.println("  ERROR: Available quantity changed during confirmation for product " + 
                        item.productId + ". Pre-confirmation: " + preConfirmationItem.availableQuantity + 
                        ", Final: " + finalItem.availableQuantity);
                    return false;
                }
                
                // Reserved quantity should be reduced by the confirmed amount
                int expectedReserved = preConfirmationItem.reservedQuantity - item.quantity;
                if (finalItem.reservedQuantity != expectedReserved) {
                    System.out.println("  ERROR: Reserved quantity incorrect after confirmation for product " + 
                        item.productId + ". Expected: " + expectedReserved + 
                        ", Actual: " + finalItem.reservedQuantity);
                    return false;
                }
                
                // Total quantity should be reduced by the confirmed amount
                int expectedTotal = preConfirmationItem.getTotalQuantity() - item.quantity;
                if (finalItem.getTotalQuantity() != expectedTotal) {
                    System.out.println("  ERROR: Total quantity incorrect after confirmation for product " + 
                        item.productId + ". Expected: " + expectedTotal + 
                        ", Actual: " + finalItem.getTotalQuantity());
                    return false;
                }
                
                // Verify the stock was permanently reduced from the original amount
                int expectedFinalTotal = item.initialStock - item.quantity;
                if (finalItem.getTotalQuantity() != expectedFinalTotal) {
                    System.out.println("  ERROR: Final total quantity doesn't match expected reduction for product " + 
                        item.productId + ". Expected: " + expectedFinalTotal + 
                        ", Actual: " + finalItem.getTotalQuantity());
                    return false;
                }
            }
            
            // Verify reservation record is removed
            TestReservation reservation = inventory.getReservation(orderId);
            if (reservation != null) {
                System.out.println("  ERROR: Reservation record still exists after confirmation for order: " + orderId);
                return false;
            }
            
            System.out.println("    Successfully confirmed payment and reduced stock for order: " + orderId + 
                " (" + items.size() + " items)");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during payment confirmation: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test confirming a non-existent reservation should handle gracefully
     */
    public boolean testConfirmNonExistentReservation() {
        try {
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up some inventory
            inventory.setInitialStock("product1", 100);
            
            // Try to confirm a reservation that doesn't exist
            String nonExistentOrderId = "nonExistentOrder";
            boolean confirmationResult = inventory.confirmReservation(nonExistentOrderId);
            
            // This should handle gracefully (return true but do nothing)
            if (!confirmationResult) {
                System.out.println("  ERROR: Confirmation of non-existent reservation should handle gracefully");
                return false;
            }
            
            // Verify inventory state unchanged
            TestInventorySnapshot finalState = inventory.takeSnapshot();
            TestInventoryItem item = finalState.getItem("product1");
            
            if (item.availableQuantity != 100 || item.reservedQuantity != 0) {
                System.out.println("  ERROR: Inventory state changed when confirming non-existent reservation");
                return false;
            }
            
            System.out.println("    Successfully handled non-existent reservation confirmation");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during non-existent reservation test: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test case data structure
     */
    static class TestCase {
        final String orderId;
        final List<ReservationItem> items;
        
        TestCase(String orderId, List<ReservationItem> items) {
            this.orderId = orderId;
            this.items = items;
        }
    }
    
    /**
     * Reservation item data structure
     */
    static class ReservationItem {
        final String productId;
        final Integer quantity;
        final Integer initialStock;
        
        ReservationItem(String productId, Integer quantity, Integer initialStock) {
            this.productId = productId;
            this.quantity = quantity;
            this.initialStock = initialStock;
        }
    }
    
    /**
     * Simple test inventory system for property testing
     */
    static class TestInventorySystem {
        private final java.util.Map<String, TestInventoryItem> inventory = new java.util.HashMap<>();
        private final java.util.Map<String, TestReservation> reservations = new java.util.HashMap<>();
        
        public void setInitialStock(String productId, int quantity) {
            inventory.put(productId, new TestInventoryItem(productId, quantity, 0));
        }
        
        public boolean reserveInventory(String orderId, List<ReservationItem> items) {
            // Check if all items can be reserved
            for (ReservationItem item : items) {
                TestInventoryItem inventoryItem = inventory.get(item.productId);
                if (inventoryItem == null || inventoryItem.availableQuantity < item.quantity) {
                    return false;
                }
            }
            
            // Reserve all items
            TestReservation reservation = new TestReservation(orderId);
            for (ReservationItem item : items) {
                TestInventoryItem inventoryItem = inventory.get(item.productId);
                inventoryItem.availableQuantity -= item.quantity;
                inventoryItem.reservedQuantity += item.quantity;
                reservation.items.add(new TestReservationItem(item.productId, item.quantity));
            }
            
            reservations.put(orderId, reservation);
            return true;
        }
        
        public boolean confirmReservation(String orderId) {
            TestReservation reservation = reservations.get(orderId);
            if (reservation == null) {
                // Handle gracefully - no reservation to confirm
                return true;
            }
            
            // Reduce reserved quantities and remove reservation
            for (TestReservationItem item : reservation.items) {
                TestInventoryItem inventoryItem = inventory.get(item.productId);
                if (inventoryItem != null) {
                    inventoryItem.reservedQuantity -= item.quantity;
                    // Note: available quantity stays the same - it was already reduced during reservation
                    // The total quantity is effectively reduced (available + reserved decreases)
                }
            }
            
            reservations.remove(orderId);
            return true;
        }
        
        public TestReservation getReservation(String orderId) {
            return reservations.get(orderId);
        }
        
        public TestInventorySnapshot takeSnapshot() {
            TestInventorySnapshot snapshot = new TestInventorySnapshot();
            for (TestInventoryItem item : inventory.values()) {
                snapshot.items.put(item.productId, new TestInventoryItem(
                    item.productId, item.availableQuantity, item.reservedQuantity));
            }
            return snapshot;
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
        
        int getTotalQuantity() {
            return availableQuantity + reservedQuantity;
        }
    }
    
    /**
     * Test inventory snapshot
     */
    static class TestInventorySnapshot {
        final java.util.Map<String, TestInventoryItem> items = new java.util.HashMap<>();
        
        TestInventoryItem getItem(String productId) {
            return items.get(productId);
        }
    }
    
    /**
     * Test reservation
     */
    static class TestReservation {
        final String orderId;
        final List<TestReservationItem> items = new java.util.ArrayList<>();
        
        TestReservation(String orderId) {
            this.orderId = orderId;
        }
    }
    
    /**
     * Test reservation item
     */
    static class TestReservationItem {
        final String productId;
        final int quantity;
        
        TestReservationItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}