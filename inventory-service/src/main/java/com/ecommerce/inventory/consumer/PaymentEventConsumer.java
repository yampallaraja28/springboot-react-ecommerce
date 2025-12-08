package com.ecommerce.inventory.consumer;

import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.shared.events.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {
    
    private final InventoryService inventoryService;

    @KafkaListener(topics = "payment-events", groupId = "inventory-service")
    public void handlePaymentEvent(PaymentEvent event) {
        try {
            log.info("Received payment event for order: {}, status: {}", event.getOrderId(), event.getStatus());
            
            if ("SUCCESS".equals(event.getStatus())) {
                inventoryService.confirmReservation(event.getOrderId());
                log.info("Confirmed inventory reservation for successful payment, order: {}", event.getOrderId());
            } else if ("FAILED".equals(event.getStatus())) {
                inventoryService.releaseReservation(event.getOrderId());
                log.info("Released inventory reservation for failed payment, order: {}", event.getOrderId());
            }
        } catch (Exception e) {
            log.error("Error processing payment event for order: {}", event.getOrderId(), e);
            // In a production system, you might want to send this to a dead letter queue
            // or implement retry logic
        }
    }
}