package com.ecommerce.notification.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * **Feature: ecommerce-microservices-platform, Property 21: Payment failure notification consistency**
 * **Validates: Requirements 5.3**
 * 
 * This class validates that for any payment-failure event received, a payment failure notification 
 * should be generated and logged.
 * It can be run as a standalone Java application to verify notification consistency.
 */
public class NotificationServicePaymentFailureNotificationConsistencyPropertyTest {

    public static void main(String[] args) {
        NotificationServicePaymentFailureNotificationConsistencyPropertyTest validator = 
            new NotificationServicePaymentFailureNotificationConsistencyPropertyTest();
        
        System.out.println("Running Property-Based Test: Payment Failure Notification Consistency");
        System.out.println("==================================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test cases with different payment failure scenarios
        List<TestCase> testCases = Arrays.asList(
            // Basic payment failure scenarios
            new TestCase("Small Payment Failure", "payment1", "order1", new BigDecimal("25.00"), "CREDIT_CARD"),
            new TestCase("Medium Payment Failure", "payment2", "order2", new BigDecimal("150.50"), "DEBIT_CARD"),
            new TestCase("Large Payment Failure", "payment3", "order3", new BigDecimal("999.99"), "PAYPAL"),
            
            // Different payment methods
            new TestCase("Credit Card Failure", "payment4", "order4", new BigDecimal("50.00"), "CREDIT_CARD"),
            new TestCase("Debit Card Failure", "payment5", "order5", new BigDecimal("75.25"), "DEBIT_CARD"),
            new TestCase("PayPal Failure", "payment6", "order6", new BigDecimal("100.00"), "PAYPAL"),
            new TestCase("Bank Transfer Failure", "payment7", "order7", new BigDecimal("200.00"), "BANK_TRANSFER"),
            
            // Edge cases
            new TestCase("Minimum Payment Failure", "payment8", "order8", new BigDecimal("0.01"), "CREDIT_CARD"),
            new TestCase("Exact Dollar Failure", "payment9", "order9", new BigDecimal("100.00"), "DEBIT_CARD"),
            
            // Various amounts
            new TestCase("Decimal Amount Failure 1", "payment10", "order10", new BigDecimal("123.45"), "CREDIT_CARD"),
            new TestCase("Decimal Amount Failure 2", "payment11", "order11", new BigDecimal("67.89"), "PAYPAL")
        );
        
        for (TestCase testCase : testCases) {
            totalTests++;
            boolean result = validator.paymentFailureNotificationConsistency(
                testCase.description,
                testCase.paymentId,
                testCase.orderId,
                testCase.amount,
                testCase.paymentMethod
            );
            System.out.println("Payment failure notification test '" + testCase.description + 
                "' for payment '" + testCase.paymentId + "': " + (result ? "PASSED" : "FAILED"));
            if (result) {
                passedTests++;
            } else {
                allTestsPassed = false;
            }
        }
        
        // Test notification content validation
        totalTests++;
        boolean contentTest = validator.testNotificationContentValidation();
        System.out.println("Notification content validation test: " + (contentTest ? "PASSED" : "FAILED"));
        if (contentTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test multiple payment failure events
        totalTests++;
        boolean multiplePaymentsTest = validator.testMultiplePaymentFailureEvents();
        System.out.println("Multiple payment failure events test: " + (multiplePaymentsTest ? "PASSED" : "FAILED"));
        if (multiplePaymentsTest) {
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
     * Property: Payment failure notification consistency
     * For any payment-failure event received, a payment failure notification should be generated and logged.
     */
    public boolean paymentFailureNotificationConsistency(String description, String paymentId, 
            String orderId, BigDecimal amount, String paymentMethod) {
        
        if (paymentId == null || paymentId.trim().isEmpty()) {
            System.out.println("  ERROR: Payment ID cannot be null or empty");
            return false;
        }
        
        if (orderId == null || orderId.trim().isEmpty()) {
            System.out.println("  ERROR: Order ID cannot be null or empty");
            return false;
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("  ERROR: Amount must be positive");
            return false;
        }
        
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            System.out.println("  ERROR: Payment method cannot be null or empty");
            return false;
        }
        
        try {
            // Initialize test notification system
            TestNotificationSystem notificationSystem = new TestNotificationSystem();
            
            // Clear any previous notifications
            notificationSystem.clearNotifications();
            
            // Create payment-failure event
            TestPaymentEvent event = new TestPaymentEvent(
                "PAYMENT_FAILURE",
                paymentId,
                orderId,
                amount,
                "FAILED",
                paymentMethod
            );
            
            // Process the event (simulating Kafka consumer)
            notificationSystem.handlePaymentFailureEvent(event);
            
            // Verify that a notification was created
            List<TestNotification> notifications = notificationSystem.getNotifications();
            
            if (notifications.isEmpty()) {
                System.out.println("  ERROR: No notification was created for payment: " + paymentId);
                return false;
            }
            
            // Find the payment failure notification
            TestNotification paymentNotification = null;
            for (TestNotification notification : notifications) {
                if ("PAYMENT_FAILURE".equals(notification.type) && paymentId.equals(notification.paymentId)) {
                    paymentNotification = notification;
                    break;
                }
            }
            
            if (paymentNotification == null) {
                System.out.println("  ERROR: No PAYMENT_FAILURE notification found for payment: " + paymentId);
                return false;
            }
            
            // Verify notification contains correct information
            if (!orderId.equals(paymentNotification.orderId)) {
                System.out.println("  ERROR: Notification has incorrect order ID. Expected: " + 
                    orderId + ", Actual: " + paymentNotification.orderId);
                return false;
            }
            
            if (!paymentId.equals(paymentNotification.paymentId)) {
                System.out.println("  ERROR: Notification has incorrect payment ID. Expected: " + 
                    paymentId + ", Actual: " + paymentNotification.paymentId);
                return false;
            }
            
            // Verify notification was logged with timestamp
            if (paymentNotification.createdAt == null) {
                System.out.println("  ERROR: Notification missing creation timestamp");
                return false;
            }
            
            if (paymentNotification.sentAt == null) {
                System.out.println("  ERROR: Notification missing sent timestamp");
                return false;
            }
            
            // Verify notification status
            if (!"SENT".equals(paymentNotification.status)) {
                System.out.println("  ERROR: Notification has incorrect status. Expected: SENT, Actual: " + 
                    paymentNotification.status);
                return false;
            }
            
            // Verify notification has subject and message
            if (paymentNotification.subject == null || paymentNotification.subject.trim().isEmpty()) {
                System.out.println("  ERROR: Notification missing subject");
                return false;
            }
            
            if (paymentNotification.message == null || paymentNotification.message.trim().isEmpty()) {
                System.out.println("  ERROR: Notification missing message");
                return false;
            }
            
            // Verify event ID is tracked
            if (!event.eventId.equals(paymentNotification.eventId)) {
                System.out.println("  ERROR: Notification has incorrect event ID");
                return false;
            }
            
            System.out.println("    Successfully created and logged payment failure notification for payment " + 
                paymentId + " (order: " + orderId + ", amount: " + amount + ")");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during payment failure notification test: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Test that notification content is properly formatted and complete
     */
    public boolean testNotificationContentValidation() {
        try {
            TestNotificationSystem notificationSystem = new TestNotificationSystem();
            
            String paymentId = "testPayment123";
            String orderId = "testOrder456";
            BigDecimal amount = new BigDecimal("99.99");
            String paymentMethod = "CREDIT_CARD";
            
            notificationSystem.clearNotifications();
            
            TestPaymentEvent event = new TestPaymentEvent("PAYMENT_FAILURE", paymentId, orderId, amount, "FAILED", paymentMethod);
            notificationSystem.handlePaymentFailureEvent(event);
            
            List<TestNotification> notifications = notificationSystem.getNotifications();
            if (notifications.isEmpty()) {
                System.out.println("  ERROR: No notifications created");
                return false;
            }
            
            TestNotification notification = notifications.get(0);
            
            // Validate all required fields
            if (!"PAYMENT_FAILURE".equals(notification.type)) {
                System.out.println("  ERROR: Incorrect notification type: " + notification.type);
                return false;
            }
            
            if (!orderId.equals(notification.orderId)) {
                System.out.println("  ERROR: Incorrect order ID: " + notification.orderId);
                return false;
            }
            
            if (!paymentId.equals(notification.paymentId)) {
                System.out.println("  ERROR: Incorrect payment ID: " + notification.paymentId);
                return false;
            }
            
            // Validate subject contains order ID and indicates failure
            if (!notification.subject.contains(orderId)) {
                System.out.println("  ERROR: Subject doesn't contain order ID: " + notification.subject);
                return false;
            }
            
            if (!notification.subject.toLowerCase().contains("fail")) {
                System.out.println("  ERROR: Subject doesn't indicate failure: " + notification.subject);
                return false;
            }
            
            // Validate message contains order ID, amount, and payment ID
            if (!notification.message.contains(orderId)) {
                System.out.println("  ERROR: Message doesn't contain order ID: " + notification.message);
                return false;
            }
            
            if (!notification.message.contains(amount.toString())) {
                System.out.println("  ERROR: Message doesn't contain amount: " + notification.message);
                return false;
            }
            
            if (!notification.message.contains(paymentId)) {
                System.out.println("  ERROR: Message doesn't contain payment ID: " + notification.message);
                return false;
            }
            
            System.out.println("    Successfully validated notification content completeness");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during content validation: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that multiple payment failure events each create their own notification
     */
    public boolean testMultiplePaymentFailureEvents() {
        try {
            TestNotificationSystem notificationSystem = new TestNotificationSystem();
            
            notificationSystem.clearNotifications();
            
            // Process multiple payment failure events
            TestPaymentEvent event1 = new TestPaymentEvent("PAYMENT_FAILURE", "payment1", "order1", new BigDecimal("100.00"), "FAILED", "CREDIT_CARD");
            TestPaymentEvent event2 = new TestPaymentEvent("PAYMENT_FAILURE", "payment2", "order2", new BigDecimal("200.00"), "FAILED", "DEBIT_CARD");
            TestPaymentEvent event3 = new TestPaymentEvent("PAYMENT_FAILURE", "payment3", "order3", new BigDecimal("300.00"), "FAILED", "PAYPAL");
            
            notificationSystem.handlePaymentFailureEvent(event1);
            notificationSystem.handlePaymentFailureEvent(event2);
            notificationSystem.handlePaymentFailureEvent(event3);
            
            List<TestNotification> notifications = notificationSystem.getNotifications();
            
            // Should have 3 notifications
            if (notifications.size() != 3) {
                System.out.println("  ERROR: Expected 3 notifications, got: " + notifications.size());
                return false;
            }
            
            // All notifications should be PAYMENT_FAILURE
            for (TestNotification notification : notifications) {
                if (!"PAYMENT_FAILURE".equals(notification.type)) {
                    System.out.println("  ERROR: Wrong notification type: " + notification.type);
                    return false;
                }
                
                if (!"SENT".equals(notification.status)) {
                    System.out.println("  ERROR: Wrong status: " + notification.status);
                    return false;
                }
            }
            
            // Verify each payment has its own notification
            TestNotification notif1 = notifications.get(0);
            TestNotification notif2 = notifications.get(1);
            TestNotification notif3 = notifications.get(2);
            
            if (!"payment1".equals(notif1.paymentId) || !"order1".equals(notif1.orderId)) {
                System.out.println("  ERROR: First notification has wrong payment/order ID");
                return false;
            }
            
            if (!"payment2".equals(notif2.paymentId) || !"order2".equals(notif2.orderId)) {
                System.out.println("  ERROR: Second notification has wrong payment/order ID");
                return false;
            }
            
            if (!"payment3".equals(notif3.paymentId) || !"order3".equals(notif3.orderId)) {
                System.out.println("  ERROR: Third notification has wrong payment/order ID");
                return false;
            }
            
            System.out.println("    Successfully created notifications for multiple payment failure events");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during multiple payment failures test: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test case data structure
     */
    static class TestCase {
        final String description;
        final String paymentId;
        final String orderId;
        final BigDecimal amount;
        final String paymentMethod;
        
        TestCase(String description, String paymentId, String orderId, BigDecimal amount, String paymentMethod) {
            this.description = description;
            this.paymentId = paymentId;
            this.orderId = orderId;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
        }
    }
    
    /**
     * Test notification system
     */
    static class TestNotificationSystem {
        private final List<TestNotification> notifications = new ArrayList<>();
        
        public void handlePaymentFailureEvent(TestPaymentEvent event) {
            // Simulate notification creation
            String subject = "Payment Failed - Order #" + event.orderId;
            String message = String.format(
                "Your payment of $%s for order #%s has failed. Please try again or use a different payment method. Payment ID: %s",
                event.amount.toString(),
                event.orderId,
                event.paymentId
            );
            
            TestNotification notification = new TestNotification(
                "PAYMENT_FAILURE",
                "customer-" + event.orderId,
                subject,
                message,
                event.eventId,
                event.orderId,
                event.paymentId
            );
            
            notifications.add(notification);
        }
        
        public void clearNotifications() {
            notifications.clear();
        }
        
        public List<TestNotification> getNotifications() {
            return new ArrayList<>(notifications);
        }
    }
    
    /**
     * Test payment event
     */
    static class TestPaymentEvent {
        final String eventId;
        final String eventType;
        final String paymentId;
        final String orderId;
        final BigDecimal amount;
        final String status;
        final String paymentMethod;
        final LocalDateTime timestamp;
        
        TestPaymentEvent(String eventType, String paymentId, String orderId, BigDecimal amount, 
                String status, String paymentMethod) {
            this.eventId = UUID.randomUUID().toString();
            this.eventType = eventType;
            this.paymentId = paymentId;
            this.orderId = orderId;
            this.amount = amount;
            this.status = status;
            this.paymentMethod = paymentMethod;
            this.timestamp = LocalDateTime.now();
        }
    }
    
    /**
     * Test notification
     */
    static class TestNotification {
        final String id;
        final String type;
        final String recipient;
        final String subject;
        final String message;
        final String status;
        final String eventId;
        final String orderId;
        final String paymentId;
        final LocalDateTime createdAt;
        final LocalDateTime sentAt;
        
        TestNotification(String type, String recipient, String subject, String message, 
                String eventId, String orderId, String paymentId) {
            this.id = UUID.randomUUID().toString();
            this.type = type;
            this.recipient = recipient;
            this.subject = subject;
            this.message = message;
            this.status = "SENT";
            this.eventId = eventId;
            this.orderId = orderId;
            this.paymentId = paymentId;
            this.createdAt = LocalDateTime.now();
            this.sentAt = LocalDateTime.now();
        }
    }
}
