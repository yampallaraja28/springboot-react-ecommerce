package com.ecommerce.shared.events;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderCreatedEvent extends BaseEvent {
    private String orderId;
    private String customerId;
    private BigDecimal totalAmount;
    private List<OrderItem> items;

    public OrderCreatedEvent(String orderId, String customerId, BigDecimal totalAmount, List<OrderItem> items) {
        super("ORDER_CREATED");
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.items = items;
    }

    @Data
    @NoArgsConstructor
    public static class OrderItem {
        private String productId;
        private Integer quantity;
        private BigDecimal unitPrice;

        public OrderItem(String productId, Integer quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }
}