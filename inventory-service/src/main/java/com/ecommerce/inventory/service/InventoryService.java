package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryDto;
import com.ecommerce.inventory.dto.ReservationRequest;
import com.ecommerce.inventory.dto.StockUpdateRequest;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.entity.Reservation;
import com.ecommerce.inventory.mapper.InventoryMapper;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.ReservationRepository;
import com.ecommerce.shared.events.InventoryEvent;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    
    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;
    private final InventoryMapper inventoryMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String INVENTORY_TOPIC = "inventory-events";

    public InventoryDto getInventoryByProductId(String productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
            .orElseThrow(() -> new BusinessException("Inventory not found for product: " + productId));
        return inventoryMapper.toDto(inventory);
    }

    @Transactional
    public InventoryDto updateStock(StockUpdateRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(request.getProductId())
            .orElse(createNewInventory(request.getProductId()));
        
        Integer oldAvailableQuantity = inventory.getAvailableQuantity();
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setLowStockThreshold(request.getLowStockThreshold());
        
        inventory = inventoryRepository.save(inventory);
        
        // Publish inventory updated event
        publishInventoryUpdatedEvent(inventory);
        
        // Check for low stock alert
        if (inventory.isLowStock()) {
            publishLowStockAlert(inventory);
        }
        
        log.info("Updated inventory for product {}: {} -> {}", 
            request.getProductId(), oldAvailableQuantity, request.getAvailableQuantity());
        
        return inventoryMapper.toDto(inventory);
    }

    @Transactional
    public void reserveInventory(ReservationRequest request) {
        log.info("Reserving inventory for order: {}", request.getOrderId());
        
        for (ReservationRequest.ReservationItem item : request.getItems()) {
            Inventory inventory = inventoryRepository.findByProductId(item.getProductId())
                .orElseThrow(() -> new BusinessException("Product not found: " + item.getProductId()));
            
            if (inventory.getAvailableQuantity() < item.getQuantity()) {
                throw new BusinessException("Insufficient stock for product: " + item.getProductId() + 
                    ". Available: " + inventory.getAvailableQuantity() + ", Requested: " + item.getQuantity());
            }
            
            // Update inventory
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() - item.getQuantity());
            inventory.setReservedQuantity(inventory.getReservedQuantity() + item.getQuantity());
            inventoryRepository.save(inventory);
            
            // Create reservation
            Reservation reservation = new Reservation();
            reservation.setId(UUID.randomUUID().toString());
            reservation.setOrderId(request.getOrderId());
            reservation.setProductId(item.getProductId());
            reservation.setQuantity(item.getQuantity());
            reservationRepository.save(reservation);
            
            // Publish events
            publishInventoryReservedEvent(inventory, request.getOrderId());
            publishInventoryUpdatedEvent(inventory);
            
            if (inventory.isLowStock()) {
                publishLowStockAlert(inventory);
            }
        }
        
        log.info("Successfully reserved inventory for order: {}", request.getOrderId());
    }

    @Transactional
    public void confirmReservation(String orderId) {
        log.info("Confirming reservation for order: {}", orderId);
        
        List<Reservation> reservations = reservationRepository.findByOrderId(orderId);
        if (reservations.isEmpty()) {
            log.warn("No reservations found for order: {}", orderId);
            return;
        }
        
        for (Reservation reservation : reservations) {
            Inventory inventory = inventoryRepository.findByProductId(reservation.getProductId())
                .orElseThrow(() -> new BusinessException("Inventory not found for product: " + reservation.getProductId()));
            
            // Reduce reserved quantity (stock is already reduced from available)
            inventory.setReservedQuantity(inventory.getReservedQuantity() - reservation.getQuantity());
            inventoryRepository.save(inventory);
            
            // Remove reservation
            reservationRepository.delete(reservation);
            
            publishInventoryUpdatedEvent(inventory);
        }
        
        log.info("Successfully confirmed reservation for order: {}", orderId);
    }

    @Transactional
    public void releaseReservation(String orderId) {
        log.info("Releasing reservation for order: {}", orderId);
        
        List<Reservation> reservations = reservationRepository.findByOrderId(orderId);
        if (reservations.isEmpty()) {
            log.warn("No reservations found for order: {}", orderId);
            return;
        }
        
        for (Reservation reservation : reservations) {
            Inventory inventory = inventoryRepository.findByProductId(reservation.getProductId())
                .orElseThrow(() -> new BusinessException("Inventory not found for product: " + reservation.getProductId()));
            
            // Return stock to available and reduce reserved
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() + reservation.getQuantity());
            inventory.setReservedQuantity(inventory.getReservedQuantity() - reservation.getQuantity());
            inventoryRepository.save(inventory);
            
            // Remove reservation
            reservationRepository.delete(reservation);
            
            publishInventoryReleasedEvent(inventory, orderId);
            publishInventoryUpdatedEvent(inventory);
        }
        
        log.info("Successfully released reservation for order: {}", orderId);
    }

    @Transactional
    public void cleanupExpiredReservations() {
        List<Reservation> expiredReservations = reservationRepository.findExpiredReservations(LocalDateTime.now());
        
        for (Reservation reservation : expiredReservations) {
            log.info("Cleaning up expired reservation for order: {}, product: {}", 
                reservation.getOrderId(), reservation.getProductId());
            releaseReservation(reservation.getOrderId());
        }
    }

    private Inventory createNewInventory(String productId) {
        Inventory inventory = new Inventory();
        inventory.setId(UUID.randomUUID().toString());
        inventory.setProductId(productId);
        inventory.setAvailableQuantity(0);
        inventory.setReservedQuantity(0);
        return inventory;
    }

    private void publishInventoryUpdatedEvent(Inventory inventory) {
        InventoryEvent event = InventoryEvent.updated(
            inventory.getProductId(),
            inventory.getAvailableQuantity(),
            inventory.getReservedQuantity()
        );
        kafkaTemplate.send(INVENTORY_TOPIC, event);
        log.debug("Published inventory updated event for product: {}", inventory.getProductId());
    }

    private void publishLowStockAlert(Inventory inventory) {
        InventoryEvent event = InventoryEvent.lowStock(
            inventory.getProductId(),
            inventory.getAvailableQuantity(),
            inventory.getReservedQuantity()
        );
        kafkaTemplate.send(INVENTORY_TOPIC, event);
        log.info("Published low stock alert for product: {}", inventory.getProductId());
    }

    private void publishInventoryReservedEvent(Inventory inventory, String orderId) {
        InventoryEvent event = InventoryEvent.reserved(
            inventory.getProductId(),
            inventory.getAvailableQuantity(),
            inventory.getReservedQuantity(),
            orderId
        );
        kafkaTemplate.send(INVENTORY_TOPIC, event);
        log.debug("Published inventory reserved event for product: {}, order: {}", 
            inventory.getProductId(), orderId);
    }

    private void publishInventoryReleasedEvent(Inventory inventory, String orderId) {
        InventoryEvent event = InventoryEvent.released(
            inventory.getProductId(),
            inventory.getAvailableQuantity(),
            inventory.getReservedQuantity(),
            orderId
        );
        kafkaTemplate.send(INVENTORY_TOPIC, event);
        log.debug("Published inventory released event for product: {}, order: {}", 
            inventory.getProductId(), orderId);
    }
}