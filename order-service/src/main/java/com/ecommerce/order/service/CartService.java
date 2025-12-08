package com.ecommerce.order.service;

import com.ecommerce.order.dto.AddToCartRequest;
import com.ecommerce.order.dto.CartDto;
import com.ecommerce.order.entity.Cart;
import com.ecommerce.order.entity.CartItem;
import com.ecommerce.order.mapper.CartMapper;
import com.ecommerce.order.repository.CartRepository;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {
    
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    
    @Transactional(readOnly = true)
    public CartDto getCart(String customerId) {
        log.debug("Getting cart for customer: {}", customerId);
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElse(null);
            
        return cartMapper.toDto(cart);
    }
    
    @Transactional
    public CartDto addToCart(String customerId, AddToCartRequest request) {
        log.debug("Adding item to cart for customer: {}, product: {}, quantity: {}", 
            customerId, request.getProductId(), request.getQuantity());
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElseGet(() -> createNewCart(customerId));
        
        CartItem cartItem = new CartItem(request.getProductId(), request.getQuantity(), request.getUnitPrice());
        cartItem.setId(UUID.randomUUID().toString());
        
        cart.addItem(cartItem);
        cart = cartRepository.save(cart);
        
        log.debug("Item added to cart successfully");
        return cartMapper.toDto(cart);
    }
    
    @Transactional
    public CartDto updateCartItem(String customerId, String productId, Integer quantity) {
        log.debug("Updating cart item for customer: {}, product: {}, quantity: {}", 
            customerId, productId, quantity);
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElseThrow(() -> new BusinessException("Cart not found for customer: " + customerId));
        
        cart.updateItemQuantity(productId, quantity);
        cart = cartRepository.save(cart);
        
        log.debug("Cart item updated successfully");
        return cartMapper.toDto(cart);
    }
    
    @Transactional
    public void removeFromCart(String customerId, String productId) {
        log.debug("Removing item from cart for customer: {}, product: {}", customerId, productId);
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElseThrow(() -> new BusinessException("Cart not found for customer: " + customerId));
        
        cart.removeItem(productId);
        cartRepository.save(cart);
        
        log.debug("Item removed from cart successfully");
    }
    
    @Transactional
    public void clearCart(String customerId) {
        log.debug("Clearing cart for customer: {}", customerId);
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElse(null);
            
        if (cart != null) {
            cart.clear();
            cartRepository.save(cart);
            log.debug("Cart cleared successfully");
        }
    }
    
    private Cart createNewCart(String customerId) {
        Cart cart = new Cart(customerId);
        cart.setId(UUID.randomUUID().toString());
        return cart;
    }
}