package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {
    
    List<Reservation> findByOrderId(String orderId);
    
    List<Reservation> findByProductId(String productId);
    
    @Query("SELECT r FROM Reservation r WHERE r.expiresAt < :now")
    List<Reservation> findExpiredReservations(@Param("now") LocalDateTime now);
    
    @Query("SELECT SUM(r.quantity) FROM Reservation r WHERE r.productId = :productId")
    Integer getTotalReservedQuantityForProduct(@Param("productId") String productId);
}