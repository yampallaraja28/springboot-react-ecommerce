package com.ecommerce.order.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
public class CreateOrderRequest {
    @NotBlank(message = "Customer ID is required")
    private String customerId;
}