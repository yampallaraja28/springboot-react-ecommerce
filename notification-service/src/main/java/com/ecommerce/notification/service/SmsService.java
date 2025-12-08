package com.ecommerce.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {
    
    public void sendSms(String recipient, String message) {
        // Simulate SMS sending
        log.info("=== SMS SENT ===");
        log.info("To: {}", recipient);
        log.info("Message: {}", message);
        log.info("================");
        
        // In a real implementation, this would integrate with an SMS service provider
        // like Twilio, AWS SNS, or similar
    }
}
