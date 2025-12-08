package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String> {
    
    Optional<Inventory> findByProductId(String productId);
    
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity <= i.lowStockThreshold AND i.lowStockThreshold IS NOT NULL")
    List<Inventory> findLowStockItems();
    
    @Query("SELECT i FROM Inventory i WHERE i.productId IN :productIds")
    List<Inventory> findByProductIds(@Param("productIds") List<String> productIds);
}