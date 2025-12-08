package com.ecommerce.order.controller;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
@Slf4j
public class OrderController {
    
    private final OrderService orderService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<OrderDto>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.debug("POST /api/orders");
        
        OrderDto order = orderService.createOrder(request.getCustomerId());
        return ResponseEntity.ok(ApiResponse.success("Order created successfully", order));
    }
    
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getOrderHistory(@PathVariable String customerId) {
        log.debug("GET /api/orders/{}", customerId);
        
        List<OrderDto> orders = orderService.getOrderHistory(customerId);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
    
    @GetMapping("/details/{orderId}")
    public ResponseEntity<ApiResponse<OrderDto>> getOrderById(@PathVariable String orderId) {
        log.debug("GET /api/orders/details/{}", orderId);
        
        OrderDto order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }
}