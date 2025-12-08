package com.ecommerce.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    
    public void sendEmail(String recipient, String subject, String message) {
        // Simulate email sending
        log.info("=== EMAIL SENT ===");
        log.info("To: {}", recipient);
        log.info("Subject: {}", subject);
        log.info("Message: {}", message);
        log.info("==================");
        
        // In a real implementation, this would integrate with an email service provider
        // like SendGrid, AWS SES, or similar
    }
}
