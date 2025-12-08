package com.ecommerce.order.entity;

import com.ecommerce.shared.dto.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Cart extends BaseEntity {
    
    @Column(name = "customer_id", nullable = false, unique = true)
    private String customerId;
    
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CartItem> items = new ArrayList<>();
    
    public Cart(String customerId) {
        this.customerId = customerId;
        this.setCreatedAt(LocalDateTime.now());
        this.setUpdatedAt(LocalDateTime.now());
    }
    
    public void addItem(CartItem item) {
        // Check if item already exists, if so update quantity
        CartItem existingItem = items.stream()
            .filter(ci -> ci.getProductId().equals(item.getProductId()))
            .findFirst()
            .orElse(null);
            
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
            existingItem.setUpdatedAt(LocalDateTime.now());
        } else {
            items.add(item);
            item.setCart(this);
        }
        this.setUpdatedAt(LocalDateTime.now());
    }
    
    public void removeItem(String productId) {
        items.removeIf(item -> item.getProductId().equals(productId));
        this.setUpdatedAt(LocalDateTime.now());
    }
    
    public void updateItemQuantity(String productId, Integer quantity) {
        CartItem item = items.stream()
            .filter(ci -> ci.getProductId().equals(productId))
            .findFirst()
            .orElse(null);
            
        if (item != null) {
            if (quantity <= 0) {
                removeItem(productId);
            } else {
                item.setQuantity(quantity);
                item.setUpdatedAt(LocalDateTime.now());
                this.setUpdatedAt(LocalDateTime.now());
            }
        }
    }
    
    public BigDecimal getTotalAmount() {
        return items.stream()
            .map(CartItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public void clear() {
        items.clear();
        this.setUpdatedAt(LocalDateTime.now());
    }
}