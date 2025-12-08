package com.ecommerce.shared.test.builders;

import com.ecommerce.shared.events.InventoryEvent;

import java.time.LocalDateTime;

/**
 * Builder for creating test InventoryEvent instances.
 */
public class InventoryEventBuilder extends TestDataBuilder<InventoryEvent> {

    private String productId;
    private Integer availableQuantity;
    private Integer reservedQuantity;
    private String eventType;
    private LocalDateTime timestamp;

    public InventoryEventBuilder() {
        this.productId = randomId();
        this.availableQuantity = randomInt(0, 100);
        this.reservedQuantity = randomInt(0, 20);
        this.eventType = "UPDATED";
        this.timestamp = now();
    }

    public InventoryEventBuilder withProductId(String productId) {
        this.productId = productId;
        return this;
    }

    public InventoryEventBuilder withAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
        return this;
    }

    public InventoryEventBuilder withReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
        return this;
    }

    public InventoryEventBuilder withEventType(String eventType) {
        this.eventType = eventType;
        return this;
    }

    public InventoryEventBuilder withLowStock() {
        this.availableQuantity = randomInt(0, 5);
        this.eventType = "LOW_STOCK";
        return this;
    }

    public InventoryEventBuilder withTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    @Override
    public InventoryEvent build() {
        InventoryEvent event = new InventoryEvent();
        event.setProductId(productId);
        event.setAvailableQuantity(availableQuantity);
        event.setReservedQuantity(reservedQuantity);
        event.setEventType(eventType);
        event.setTimestamp(timestamp);
        return event;
    }

    public static InventoryEventBuilder anInventoryEvent() {
        return new InventoryEventBuilder();
    }
}
