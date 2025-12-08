package com.ecommerce.shared.test.builders;

import com.ecommerce.shared.events.OrderCreatedEvent;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder for creating test OrderCreatedEvent instances.
 */
public class OrderEventBuilder extends TestDataBuilder<OrderCreatedEvent> {

    private String orderId;
    private String customerId;
    private List<OrderCreatedEvent.OrderItem> items;
    private BigDecimal totalAmount;
    private LocalDateTime timestamp;

    public OrderEventBuilder() {
        this.orderId = randomId();
        this.customerId = randomString("customer");
        this.items = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.timestamp = now();
    }

    public OrderEventBuilder withOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public OrderEventBuilder withCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public OrderEventBuilder withItem(String productId, int quantity, BigDecimal unitPrice) {
        OrderCreatedEvent.OrderItem item = new OrderCreatedEvent.OrderItem();
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        this.items.add(item);
        this.totalAmount = this.totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        return this;
    }

    public OrderEventBuilder withRandomItems(int count) {
        for (int i = 0; i < count; i++) {
            String productId = randomString("product");
            int quantity = randomInt(1, 5);
            BigDecimal unitPrice = randomPrice(10.0, 500.0);
            withItem(productId, quantity, unitPrice);
        }
        return this;
    }

    public OrderEventBuilder withTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    public OrderEventBuilder withTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    @Override
    public OrderCreatedEvent build() {
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(orderId);
        event.setCustomerId(customerId);
        event.setItems(items);
        event.setTotalAmount(totalAmount);
        event.setTimestamp(timestamp);
        return event;
    }

    public static OrderEventBuilder anOrderEvent() {
        return new OrderEventBuilder();
    }
}
