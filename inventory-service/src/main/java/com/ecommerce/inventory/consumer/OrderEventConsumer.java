package com.ecommerce.inventory.consumer;

import com.ecommerce.inventory.dto.ReservationRequest;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.shared.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {
    
    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-service")
    public void handleOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received order created event for order: {}", event.getOrderId());
            
            List<ReservationRequest.ReservationItem> items = event.getItems().stream()
                .map(item -> new ReservationRequest.ReservationItem(
                    item.getProductId(),
                    item.getQuantity()
                ))
                .collect(Collectors.toList());
            
            ReservationRequest reservationRequest = new ReservationRequest(event.getOrderId(), items);
            inventoryService.reserveInventory(reservationRequest);
            
            log.info("Successfully processed order created event for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error processing order created event for order: {}", event.getOrderId(), e);
            // In a production system, you might want to send this to a dead letter queue
            // or implement retry logic
        }
    }
}