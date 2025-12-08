package com.ecommerce.notification.consumer;

import com.ecommerce.notification.entity.NotificationType;
import com.ecommerce.notification.service.NotificationService;
import com.ecommerce.shared.events.InventoryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventConsumer {
    
    private final NotificationService notificationService;

    @KafkaListener(topics = "inventory-events", groupId = "notification-service")
    public void handleInventoryEvent(InventoryEvent event) {
        try {
            log.info("Received inventory event: {} for product: {}", event.getEventType(), event.getProductId());
            
            if ("INVENTORY_UPDATED".equals(event.getEventType())) {
                handleInventoryUpdated(event);
            } else if ("INVENTORY_LOW_STOCK".equals(event.getEventType())) {
                handleLowStock(event);
            }
            
            log.info("Successfully processed inventory event for product: {}", event.getProductId());
        } catch (Exception e) {
            log.error("Error processing inventory event for product: {}", event.getProductId(), e);
        }
    }
    
    private void handleInventoryUpdated(InventoryEvent event) {
        String subject = "Inventory Updated - Product " + event.getProductId();
        String message = String.format(
            "Inventory for product %s has been updated. Available: %d, Reserved: %d",
            event.getProductId(),
            event.getAvailableQuantity(),
            event.getReservedQuantity()
        );
        
        notificationService.createAndSendNotification(
            NotificationType.INVENTORY_UPDATE,
            "admin@ecommerce.com", // Admin notification
            subject,
            message,
            event.getEventId(),
            event.getOrderId(),
            null,
            event.getProductId()
        );
    }
    
    private void handleLowStock(InventoryEvent event) {
        String subject = "Low Stock Alert - Product " + event.getProductId();
        String message = String.format(
            "ALERT: Product %s is running low on stock. Available: %d, Reserved: %d. Please restock soon.",
            event.getProductId(),
            event.getAvailableQuantity(),
            event.getReservedQuantity()
        );
        
        notificationService.createAndSendNotification(
            NotificationType.INVENTORY_LOW_STOCK,
            "admin@ecommerce.com", // Admin notification
            subject,
            message,
            event.getEventId(),
            event.getOrderId(),
            null,
            event.getProductId()
        );
    }
}
