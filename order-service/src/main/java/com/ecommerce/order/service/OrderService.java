package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.entity.Cart;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.CartRepository;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.shared.events.OrderCreatedEvent;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Transactional
    public OrderDto createOrder(String customerId) {
        log.debug("Creating order for customer: {}", customerId);
        
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
            .orElseThrow(() -> new BusinessException("Cart not found for customer: " + customerId));
        
        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot create order from empty cart");
        }
        
        // Create order from cart
        Order order = new Order(customerId, cart.getTotalAmount());
        order.setId(UUID.randomUUID().toString());
        
        // Convert cart items to order items
        List<OrderItem> orderItems = cart.getItems().stream()
            .map(cartItem -> {
                OrderItem orderItem = new OrderItem(
                    cartItem.getProductId(),
                    cartItem.getQuantity(),
                    cartItem.getUnitPrice()
                );
                orderItem.setId(UUID.randomUUID().toString());
                return orderItem;
            })
            .collect(Collectors.toList());
        
        orderItems.forEach(order::addItem);
        
        order = orderRepository.save(order);
        
        // Clear the cart after order creation
        cartService.clearCart(customerId);
        
        // Publish order created event
        publishOrderCreatedEvent(order);
        
        log.debug("Order created successfully with ID: {}", order.getId());
        return orderMapper.toDto(order);
    }
    
    @Transactional(readOnly = true)
    public List<OrderDto> getOrderHistory(String customerId) {
        log.debug("Getting order history for customer: {}", customerId);
        
        List<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return orderMapper.toDtoList(orders);
    }
    
    @Transactional(readOnly = true)
    public OrderDto getOrderById(String orderId) {
        log.debug("Getting order by ID: {}", orderId);
        
        Order order = orderRepository.findByIdWithItems(orderId);
        if (order == null) {
            throw new BusinessException("Order not found with ID: " + orderId);
        }
        
        return orderMapper.toDto(order);
    }
    
    @Transactional
    public void updateOrderStatus(String orderId, OrderStatus status) {
        log.debug("Updating order status for order: {}, status: {}", orderId, status);
        
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new BusinessException("Order not found with ID: " + orderId));
        
        order.updateStatus(status);
        orderRepository.save(order);
        
        log.debug("Order status updated successfully");
    }
    
    private void publishOrderCreatedEvent(Order order) {
        try {
            List<OrderCreatedEvent.OrderItem> eventItems = order.getItems().stream()
                .map(item -> new OrderCreatedEvent.OrderItem(
                    item.getProductId(),
                    item.getQuantity(),
                    item.getUnitPrice()
                ))
                .collect(Collectors.toList());
            
            OrderCreatedEvent event = new OrderCreatedEvent(
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                eventItems
            );
            
            kafkaTemplate.send("order.created", order.getId(), event);
            log.debug("Order created event published for order: {}", order.getId());
            
        } catch (Exception e) {
            log.error("Failed to publish order created event for order: {}", order.getId(), e);
            // Don't fail the transaction, just log the error
        }
    }
}