package com.ecommerce.order.mapper;

import com.ecommerce.order.dto.CartDto;
import com.ecommerce.order.dto.CartItemDto;
import com.ecommerce.order.entity.Cart;
import com.ecommerce.order.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CartMapper {
    
    public CartDto toDto(Cart cart) {
        if (cart == null) {
            return null;
        }
        
        CartDto dto = new CartDto();
        dto.setId(cart.getId());
        dto.setCustomerId(cart.getCustomerId());
        dto.setTotalAmount(cart.getTotalAmount());
        dto.setCreatedAt(cart.getCreatedAt());
        dto.setUpdatedAt(cart.getUpdatedAt());
        
        if (cart.getItems() != null) {
            dto.setItems(cart.getItems().stream()
                .map(this::toItemDto)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    public CartItemDto toItemDto(CartItem item) {
        if (item == null) {
            return null;
        }
        
        CartItemDto dto = new CartItemDto();
        dto.setId(item.getId());
        dto.setProductId(item.getProductId());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getTotalPrice());
        dto.setAddedAt(item.getCreatedAt());
        
        return dto;
    }
}