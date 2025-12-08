package com.ecommerce.order.controller;

import com.ecommerce.order.dto.AddToCartRequest;
import com.ecommerce.order.dto.CartDto;
import com.ecommerce.order.dto.UpdateCartItemRequest;
import com.ecommerce.order.service.CartService;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Validated
@Slf4j
public class CartController {
    
    private final CartService cartService;
    
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CartDto>> getCart(@PathVariable String customerId) {
        log.debug("GET /api/cart/{}", customerId);
        
        CartDto cart = cartService.getCart(customerId);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }
    
    @PostMapping("/{customerId}/items")
    public ResponseEntity<ApiResponse<CartDto>> addToCart(
            @PathVariable String customerId,
            @Valid @RequestBody AddToCartRequest request) {
        log.debug("POST /api/cart/{}/items", customerId);
        
        CartDto cart = cartService.addToCart(customerId, request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", cart));
    }
    
    @PutMapping("/{customerId}/items/{productId}")
    public ResponseEntity<ApiResponse<CartDto>> updateCartItem(
            @PathVariable String customerId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        log.debug("PUT /api/cart/{}/items/{}", customerId, productId);
        
        CartDto cart = cartService.updateCartItem(customerId, productId, request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success("Cart item updated", cart));
    }
    
    @DeleteMapping("/{customerId}/items/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @PathVariable String customerId,
            @PathVariable String productId) {
        log.debug("DELETE /api/cart/{}/items/{}", customerId, productId);
        
        cartService.removeFromCart(customerId, productId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", null));
    }
}