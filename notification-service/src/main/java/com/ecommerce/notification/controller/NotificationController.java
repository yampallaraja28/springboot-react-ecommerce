package com.ecommerce.notification.controller;

import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.service.NotificationService;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @GetMapping("/recipient/{recipient}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByRecipient(
            @PathVariable String recipient) {
        List<Notification> notifications = notificationService.getNotificationsByRecipient(recipient);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByOrderId(
            @PathVariable String orderId) {
        List<Notification> notifications = notificationService.getNotificationsByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationsByEventId(
            @PathVariable String eventId) {
        List<Notification> notifications = notificationService.getNotificationsByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
}
