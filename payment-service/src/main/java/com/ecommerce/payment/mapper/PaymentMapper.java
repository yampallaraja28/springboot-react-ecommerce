package com.ecommerce.payment.mapper;

import com.ecommerce.payment.dto.PaymentDto;
import com.ecommerce.payment.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {
    
    public PaymentDto toDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        
        return new PaymentDto(
            payment.getId(),
            payment.getOrderId(),
            payment.getAmount(),
            payment.getStatus(),
            payment.getPaymentMethod(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }
}
