package com.ecommerce.order.consumer;

import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.shared.events.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {
    
    private final OrderService orderService;
    
    @KafkaListener(topics = "payment.success", groupId = "order-service")
    public void handlePaymentSuccess(PaymentEvent paymentEvent) {
        log.debug("Received payment success event for order: {}", paymentEvent.getOrderId());
        
        try {
            orderService.updateOrderStatus(paymentEvent.getOrderId(), OrderStatus.PAID);
            log.debug("Order status updated to PAID for order: {}", paymentEvent.getOrderId());
        } catch (Exception e) {
            log.error("Failed to update order status for payment success event: {}", 
                paymentEvent.getOrderId(), e);
        }
    }
    
    @KafkaListener(topics = "payment.failure", groupId = "order-service")
    public void handlePaymentFailure(PaymentEvent paymentEvent) {
        log.debug("Received payment failure event for order: {}", paymentEvent.getOrderId());
        
        try {
            orderService.updateOrderStatus(paymentEvent.getOrderId(), OrderStatus.FAILED);
            log.debug("Order status updated to FAILED for order: {}", paymentEvent.getOrderId());
        } catch (Exception e) {
            log.error("Failed to update order status for payment failure event: {}", 
                paymentEvent.getOrderId(), e);
        }
    }
}