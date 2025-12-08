package com.ecommerce.shared.events;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class InventoryEvent extends BaseEvent {
    private String productId;
    private Integer availableQuantity;
    private Integer reservedQuantity;
    private String orderId; // For reservation events

    public InventoryEvent(String eventType, String productId, Integer availableQuantity, Integer reservedQuantity) {
        super(eventType);
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
    }

    public InventoryEvent(String eventType, String productId, Integer availableQuantity, Integer reservedQuantity, String orderId) {
        super(eventType);
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.orderId = orderId;
    }

    public static InventoryEvent updated(String productId, Integer availableQuantity, Integer reservedQuantity) {
        return new InventoryEvent("INVENTORY_UPDATED", productId, availableQuantity, reservedQuantity);
    }

    public static InventoryEvent lowStock(String productId, Integer availableQuantity, Integer reservedQuantity) {
        return new InventoryEvent("INVENTORY_LOW_STOCK", productId, availableQuantity, reservedQuantity);
    }

    public static InventoryEvent reserved(String productId, Integer availableQuantity, Integer reservedQuantity, String orderId) {
        return new InventoryEvent("INVENTORY_RESERVED", productId, availableQuantity, reservedQuantity, orderId);
    }

    public static InventoryEvent released(String productId, Integer availableQuantity, Integer reservedQuantity, String orderId) {
        return new InventoryEvent("INVENTORY_RELEASED", productId, availableQuantity, reservedQuantity, orderId);
    }
}