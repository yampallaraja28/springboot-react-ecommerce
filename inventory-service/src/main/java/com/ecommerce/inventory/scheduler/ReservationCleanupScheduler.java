package com.ecommerce.inventory.scheduler;

import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationCleanupScheduler {
    
    private final InventoryService inventoryService;

    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void cleanupExpiredReservations() {
        log.debug("Running scheduled cleanup of expired reservations");
        try {
            inventoryService.cleanupExpiredReservations();
        } catch (Exception e) {
            log.error("Error during scheduled cleanup of expired reservations", e);
        }
    }
}