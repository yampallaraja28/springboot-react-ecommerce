package com.ecommerce.notification.repository;

import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByRecipient(String recipient);
    List<Notification> findByType(NotificationType type);
    List<Notification> findByOrderId(String orderId);
    List<Notification> findByEventId(String eventId);
}
