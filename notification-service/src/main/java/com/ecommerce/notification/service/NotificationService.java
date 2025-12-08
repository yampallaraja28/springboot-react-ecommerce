package com.ecommerce.notification.service;

import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.entity.NotificationStatus;
import com.ecommerce.notification.entity.NotificationType;
import com.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final SmsService smsService;
    
    @Transactional
    public Notification createAndSendNotification(
            NotificationType type,
            String recipient,
            String subject,
            String message,
            String eventId,
            String orderId,
            String paymentId,
            String productId) {
        
        Notification notification = new Notification();
        notification.setType(type);
        notification.setRecipient(recipient);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setEventId(eventId);
        notification.setOrderId(orderId);
        notification.setPaymentId(paymentId);
        notification.setProductId(productId);
        
        notification = notificationRepository.save(notification);
        
        try {
            sendNotification(notification);
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            log.info("Successfully sent {} notification to {}", type, recipient);
        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            log.error("Failed to send {} notification to {}", type, recipient, e);
        }
        
        return notificationRepository.save(notification);
    }
    
    private void sendNotification(Notification notification) {
        switch (notification.getType()) {
            case ORDER_CONFIRMATION:
            case PAYMENT_SUCCESS:
            case PAYMENT_FAILURE:
                emailService.sendEmail(notification.getRecipient(), notification.getSubject(), notification.getMessage());
                smsService.sendSms(notification.getRecipient(), notification.getMessage());
                break;
            case INVENTORY_LOW_STOCK:
            case INVENTORY_UPDATE:
                emailService.sendEmail(notification.getRecipient(), notification.getSubject(), notification.getMessage());
                break;
        }
    }
    
    public List<Notification> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipient(recipient);
    }
    
    public List<Notification> getNotificationsByOrderId(String orderId) {
        return notificationRepository.findByOrderId(orderId);
    }
    
    public List<Notification> getNotificationsByEventId(String eventId) {
        return notificationRepository.findByEventId(eventId);
    }
}
