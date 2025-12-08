package com.ecommerce.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;
    
    @NotNull(message = "Available quantity is required")
    @PositiveOrZero(message = "Available quantity must be zero or positive")
    private Integer availableQuantity;
    
    @PositiveOrZero(message = "Low stock threshold must be zero or positive")
    private Integer lowStockThreshold;
}