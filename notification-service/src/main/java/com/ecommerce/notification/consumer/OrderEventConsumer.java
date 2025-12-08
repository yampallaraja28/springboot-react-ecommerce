package com.ecommerce.notification.consumer;

import com.ecommerce.notification.entity.NotificationType;
import com.ecommerce.notification.service.NotificationService;
import com.ecommerce.shared.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {
    
    private final NotificationService notificationService;

    @KafkaListener(topics = "order-events", groupId = "notification-service")
    public void handleOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received order created event for order: {}", event.getOrderId());
            
            String subject = "Order Confirmation - Order #" + event.getOrderId();
            String message = String.format(
                "Your order #%s has been confirmed. Total amount: $%.2f. We'll notify you when it's ready for shipment.",
                event.getOrderId(),
                event.getTotalAmount()
            );
            
            notificationService.createAndSendNotification(
                NotificationType.ORDER_CONFIRMATION,
                event.getCustomerId(),
                subject,
                message,
                event.getEventId(),
                event.getOrderId(),
                null,
                null
            );
            
            log.info("Successfully processed order created event for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error processing order created event for order: {}", event.getOrderId(), e);
        }
    }
}
