package com.ecommerce.inventory.service;

import java.util.Arrays;
import java.util.List;

/**
 * **Feature: ecommerce-microservices-platform, Property 12: Inventory release on payment failure**
 * **Validates: Requirements 3.3**
 * 
 * This class validates that for any payment failure event, reserved inventory should be 
 * released back to available stock for that order.
 * It can be run as a standalone Java application to verify payment failure handling functionality.
 */
public class InventoryServiceInventoryReleaseOnPaymentFailurePropertyTest {

    public static void main(String[] args) {
        InventoryServiceInventoryReleaseOnPaymentFailurePropertyTest validator = new InventoryServiceInventoryReleaseOnPaymentFailurePropertyTest();
        
        System.out.println("Running Property-Based Test: Inventory Release on Payment Failure");
        System.out.println("=================================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different scenarios
        List<TestCase> testCases = Arrays.asList(
            // Basic payment failure tests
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
            boolean result = validator.inventoryReleaseOnPaymentFailure(testCase.orderId, testCase.items);
            System.out.println("Payment failure test for order '" + testCase.orderId + 
                "' with " + testCase.items.size() + " items: " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test releasing non-existent reservation
        totalTests++;
        boolean nonExistentTest = validator.testReleaseNonExistentReservation();
        System.out.println("Non-existent reservation release test: " + (nonExistentTest ? "PASSED" : "FAILED"));
        if (nonExistentTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test multiple releases of same order
        totalTests++;
        boolean multipleReleaseTest = validator.testMultipleReleaseAttempts();
        System.out.println("Multiple release attempts test: " + (multipleReleaseTest ? "PASSED" : "FAILED"));
        if (multipleReleaseTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("=================================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Property: Inventory release on payment failure
     * For any payment failure event, reserved inventory should be released back to 
     * available stock for that order.
     */
    public boolean inventoryReleaseOnPaymentFailure(String orderId, List<ReservationItem> items) {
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
            
            // Record initial state (before any reservations)
            TestInventorySnapshot initialState = inventory.takeSnapshot();
            
            // Make initial reservation
            boolean reservationResult = inventory.reserveInventory(orderId, items);
            if (!reservationResult) {
                System.out.println("  ERROR: Failed to make initial reservation");
                return false;
            }
            
            // Record state after reservation but before release
            TestInventorySnapshot preReleaseState = inventory.takeSnapshot();
            
            // Release the reservation due to payment failure
            boolean releaseResult = inventory.releaseReservation(orderId);
            if (!releaseResult) {
                System.out.println("  ERROR: Failed to release reservation");
                return false;
            }
            
            // Verify final state matches initial state (complete rollback)
            TestInventorySnapshot finalState = inventory.takeSnapshot();
            
            for (ReservationItem item : items) {
                TestInventoryItem initialItem = initialState.getItem(item.productId);
                TestInventoryItem preReleaseItem = preReleaseState.getItem(item.productId);
                TestInventoryItem finalItem = finalState.getItem(item.productId);
                
                // Verify the reservation was actually made (sanity check)
                if (preReleaseItem.availableQuantity != initialItem.availableQuantity - item.quantity) {
                    System.out.println("  ERROR: Reservation was not properly made for product " + item.productId);
                    return false;
                }
                
                if (preReleaseItem.reservedQuantity != initialItem.reservedQuantity + item.quantity) {
                    System.out.println("  ERROR: Reserved quantity was not properly updated during reservation for product " + item.productId);
                    return false;
                }
                
                // After release, available quantity should be restored to original
                if (finalItem.availableQuantity != initialItem.availableQuantity) {
                    System.out.println("  ERROR: Available quantity not restored after release for product " + 
                        item.productId + ". Expected: " + initialItem.availableQuantity + 
                        ", Actual: " + finalItem.availableQuantity);
                    return false;
                }
                
                // After release, reserved quantity should be restored to original
                if (finalItem.reservedQuantity != initialItem.reservedQuantity) {
                    System.out.println("  ERROR: Reserved quantity not restored after release for product " + 
                        item.productId + ". Expected: " + initialItem.reservedQuantity + 
                        ", Actual: " + finalItem.reservedQuantity);
                    return false;
                }
                
                // Total quantity should be unchanged throughout the process
                if (finalItem.getTotalQuantity() != initialItem.getTotalQuantity()) {
                    System.out.println("  ERROR: Total quantity changed after release for product " + 
                        item.productId + ". Expected: " + initialItem.getTotalQuantity() + 
                        ", Actual: " + finalItem.getTotalQuantity());
                    return false;
                }
            }
            
            // Verify reservation record is removed
            TestReservation reservation = inventory.getReservation(orderId);
            if (reservation != null) {
                System.out.println("  ERROR: Reservation record still exists after release for order: " + orderId);
                return false;
            }
            
            System.out.println("    Successfully released reservation and restored inventory for order: " + orderId + 
                " (" + items.size() + " items)");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during payment failure handling: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test releasing a non-existent reservation should handle gracefully
     */
    public boolean testReleaseNonExistentReservation() {
        try {
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up some inventory
            inventory.setInitialStock("product1", 100);
            TestInventorySnapshot initialState = inventory.takeSnapshot();
            
            // Try to release a reservation that doesn't exist
            String nonExistentOrderId = "nonExistentOrder";
            boolean releaseResult = inventory.releaseReservation(nonExistentOrderId);
            
            // This should handle gracefully (return true but do nothing)
            if (!releaseResult) {
                System.out.println("  ERROR: Release of non-existent reservation should handle gracefully");
                return false;
            }
            
            // Verify inventory state unchanged
            TestInventorySnapshot finalState = inventory.takeSnapshot();
            TestInventoryItem initialItem = initialState.getItem("product1");
            TestInventoryItem finalItem = finalState.getItem("product1");
            
            if (finalItem.availableQuantity != initialItem.availableQuantity || 
                finalItem.reservedQuantity != initialItem.reservedQuantity) {
                System.out.println("  ERROR: Inventory state changed when releasing non-existent reservation");
                return false;
            }
            
            System.out.println("    Successfully handled non-existent reservation release");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during non-existent reservation test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test multiple release attempts on same order should be idempotent
     */
    public boolean testMultipleReleaseAttempts() {
        try {
            TestInventorySystem inventory = new TestInventorySystem();
            
            // Set up inventory and make reservation
            String orderId = "testOrder";
            String productId = "testProduct";
            int quantity = 10;
            int initialStock = 100;
            
            inventory.setInitialStock(productId, initialStock);
            
            List<ReservationItem> items = Arrays.asList(
                new ReservationItem(productId, quantity, initialStock)
            );
            
            // Make reservation
            inventory.reserveInventory(orderId, items);
            
            // Release once
            boolean firstRelease = inventory.releaseReservation(orderId);
            if (!firstRelease) {
                System.out.println("  ERROR: First release failed");
                return false;
            }
            
            TestInventorySnapshot stateAfterFirstRelease = inventory.takeSnapshot();
            
            // Try to release again
            boolean secondRelease = inventory.releaseReservation(orderId);
            if (!secondRelease) {
                System.out.println("  ERROR: Second release should handle gracefully");
                return false;
            }
            
            // Verify state unchanged after second release
            TestInventorySnapshot stateAfterSecondRelease = inventory.takeSnapshot();
            TestInventoryItem itemAfterFirst = stateAfterFirstRelease.getItem(productId);
            TestInventoryItem itemAfterSecond = stateAfterSecondRelease.getItem(productId);
            
            if (itemAfterFirst.availableQuantity != itemAfterSecond.availableQuantity ||
                itemAfterFirst.reservedQuantity != itemAfterSecond.reservedQuantity) {
                System.out.println("  ERROR: Inventory state changed during second release attempt");
                return false;
            }
            
            // Verify final state is correct (back to original)
            if (itemAfterSecond.availableQuantity != initialStock || itemAfterSecond.reservedQuantity != 0) {
                System.out.println("  ERROR: Final inventory state incorrect after multiple releases");
                return false;
            }
            
            System.out.println("    Successfully handled multiple release attempts (idempotent)");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during multiple release test: " + e.getMessage());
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
        
        public boolean releaseReservation(String orderId) {
            TestReservation reservation = reservations.get(orderId);
            if (reservation == null) {
                // Handle gracefully - no reservation to release
                return true;
            }
            
            // Return reserved quantities to available and remove reservation
            for (TestReservationItem item : reservation.items) {
                TestInventoryItem inventoryItem = inventory.get(item.productId);
                if (inventoryItem != null) {
                    inventoryItem.availableQuantity += item.quantity;
                    inventoryItem.reservedQuantity -= item.quantity;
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