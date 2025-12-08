package com.ecommerce.notification.consumer;

import com.ecommerce.notification.entity.NotificationType;
import com.ecommerce.notification.service.NotificationService;
import com.ecommerce.shared.events.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {
    
    private final NotificationService notificationService;

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    public void handlePaymentEvent(PaymentEvent event) {
        try {
            log.info("Received payment event: {} for order: {}", event.getEventType(), event.getOrderId());
            
            if ("PAYMENT_SUCCESS".equals(event.getEventType())) {
                handlePaymentSuccess(event);
            } else if ("PAYMENT_FAILURE".equals(event.getEventType())) {
                handlePaymentFailure(event);
            }
            
            log.info("Successfully processed payment event for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error processing payment event for order: {}", event.getOrderId(), e);
        }
    }
    
    private void handlePaymentSuccess(PaymentEvent event) {
        String subject = "Payment Successful - Order #" + event.getOrderId();
        String message = String.format(
            "Your payment of $%.2f for order #%s has been processed successfully. Payment ID: %s",
            event.getAmount(),
            event.getOrderId(),
            event.getPaymentId()
        );
        
        notificationService.createAndSendNotification(
            NotificationType.PAYMENT_SUCCESS,
            "customer-" + event.getOrderId(), // In real system, would lookup customer from order
            subject,
            message,
            event.getEventId(),
            event.getOrderId(),
            event.getPaymentId(),
            null
        );
    }
    
    private void handlePaymentFailure(PaymentEvent event) {
        String subject = "Payment Failed - Order #" + event.getOrderId();
        String message = String.format(
            "Your payment of $%.2f for order #%s has failed. Please try again or use a different payment method. Payment ID: %s",
            event.getAmount(),
            event.getOrderId(),
            event.getPaymentId()
        );
        
        notificationService.createAndSendNotification(
            NotificationType.PAYMENT_FAILURE,
            "customer-" + event.getOrderId(), // In real system, would lookup customer from order
            subject,
            message,
            event.getEventId(),
            event.getOrderId(),
            event.getPaymentId(),
            null
        );
    }
}
