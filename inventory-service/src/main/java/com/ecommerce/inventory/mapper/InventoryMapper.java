package com.ecommerce.inventory.mapper;

import com.ecommerce.inventory.dto.InventoryDto;
import com.ecommerce.inventory.entity.Inventory;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {
    
    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }
        
        return new InventoryDto(
            inventory.getId(),
            inventory.getProductId(),
            inventory.getAvailableQuantity(),
            inventory.getReservedQuantity(),
            inventory.getTotalQuantity(),
            inventory.getLowStockThreshold(),
            inventory.isLowStock(),
            inventory.getUpdatedAt()
        );
    }
    
    public Inventory toEntity(InventoryDto dto) {
        if (dto == null) {
            return null;
        }
        
        Inventory inventory = new Inventory();
        inventory.setId(dto.getId());
        inventory.setProductId(dto.getProductId());
        inventory.setAvailableQuantity(dto.getAvailableQuantity());
        inventory.setReservedQuantity(dto.getReservedQuantity());
        inventory.setLowStockThreshold(dto.getLowStockThreshold());
        return inventory;
    }
}