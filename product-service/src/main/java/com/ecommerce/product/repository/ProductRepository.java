package com.ecommerce.product.repository;

import com.ecommerce.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    
    List<Product> findByCategoryId(String categoryId);
    
    Page<Product> findByCategoryId(String categoryId, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY " +
           "CASE " +
           "  WHEN LOWER(p.name) LIKE LOWER(CONCAT(:query, '%')) THEN 1 " +
           "  WHEN LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) THEN 2 " +
           "  WHEN LOWER(p.description) LIKE LOWER(CONCAT(:query, '%')) THEN 3 " +
           "  ELSE 4 " +
           "END, p.name ASC")
    Page<Product> findByNameOrDescriptionContainingIgnoreCase(
            @Param("query") String query, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE " +
           "p.categoryId = :categoryId AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY " +
           "CASE " +
           "  WHEN LOWER(p.name) LIKE LOWER(CONCAT(:query, '%')) THEN 1 " +
           "  WHEN LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) THEN 2 " +
           "  WHEN LOWER(p.description) LIKE LOWER(CONCAT(:query, '%')) THEN 3 " +
           "  ELSE 4 " +
           "END, p.name ASC")
    Page<Product> findByCategoryIdAndNameOrDescriptionContainingIgnoreCase(
            @Param("categoryId") String categoryId, 
            @Param("query") String query, 
            Pageable pageable);
}