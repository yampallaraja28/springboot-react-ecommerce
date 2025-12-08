package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryDto;
import com.ecommerce.inventory.dto.ReservationRequest;
import com.ecommerce.inventory.dto.StockUpdateRequest;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {
    
    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryDto>> getInventory(@PathVariable String productId) {
        try {
            InventoryDto inventory = inventoryService.getInventoryByProductId(productId);
            return ResponseEntity.ok(ApiResponse.success(inventory));
        } catch (Exception e) {
            log.error("Error getting inventory for product: {}", productId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryDto>> updateStock(
            @PathVariable String productId,
            @Valid @RequestBody StockUpdateRequest request) {
        try {
            // Ensure the product ID in the path matches the request
            request.setProductId(productId);
            InventoryDto updatedInventory = inventoryService.updateStock(request);
            return ResponseEntity.ok(ApiResponse.success("Stock updated successfully", updatedInventory));
        } catch (Exception e) {
            log.error("Error updating stock for product: {}", productId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<String>> reserveInventory(@Valid @RequestBody ReservationRequest request) {
        try {
            inventoryService.reserveInventory(request);
            return ResponseEntity.ok(ApiResponse.success("Inventory reserved successfully", "Reserved for order: " + request.getOrderId()));
        } catch (Exception e) {
            log.error("Error reserving inventory for order: {}", request.getOrderId(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/release/{orderId}")
    public ResponseEntity<ApiResponse<String>> releaseReservation(@PathVariable String orderId) {
        try {
            inventoryService.releaseReservation(orderId);
            return ResponseEntity.ok(ApiResponse.success("Reservation released successfully", "Released for order: " + orderId));
        } catch (Exception e) {
            log.error("Error releasing reservation for order: {}", orderId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/cleanup-expired")
    public ResponseEntity<ApiResponse<String>> cleanupExpiredReservations() {
        try {
            inventoryService.cleanupExpiredReservations();
            return ResponseEntity.ok(ApiResponse.success("Expired reservations cleaned up successfully"));
        } catch (Exception e) {
            log.error("Error cleaning up expired reservations", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}