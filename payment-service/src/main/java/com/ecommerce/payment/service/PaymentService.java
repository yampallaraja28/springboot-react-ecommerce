package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentDto;
import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.shared.events.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Random random = new Random();
    
    private static final String PAYMENT_TOPIC = "payment-events";
    private static final double SUCCESS_PROBABILITY = 0.7; // 70% success rate
    
    @Transactional
    public PaymentDto processPayment(PaymentRequest request) {
        log.info("Processing payment for order: {}", request.getOrderId());
        
        // Create payment record with PROCESSING status
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus(PaymentStatus.PROCESSING);
        payment.setPaymentMethod(request.getPaymentMethod());
        
        payment = paymentRepository.save(payment);
        
        // Simulate payment processing delay
        simulateProcessingDelay();
        
        // Randomly determine success or failure
        boolean isSuccess = random.nextDouble() < SUCCESS_PROBABILITY;
        
        // Update payment status
        payment.setStatus(isSuccess ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        payment = paymentRepository.save(payment);
        
        // Publish payment event to Kafka
        publishPaymentEvent(payment, isSuccess);
        
        log.info("Payment {} for order {}: {}", 
            payment.getId(), 
            payment.getOrderId(), 
            payment.getStatus());
        
        return paymentMapper.toDto(payment);
    }
    
    public PaymentDto getPaymentById(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        return paymentMapper.toDto(payment);
    }
    
    public List<PaymentDto> getPaymentsByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
            .stream()
            .map(paymentMapper::toDto)
            .collect(Collectors.toList());
    }
    
    private void simulateProcessingDelay() {
        try {
            // Simulate realistic payment processing delay (100-500ms)
            Thread.sleep(100 + random.nextInt(400));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Payment processing delay interrupted", e);
        }
    }
    
    private void publishPaymentEvent(Payment payment, boolean isSuccess) {
        PaymentEvent event;
        
        if (isSuccess) {
            event = PaymentEvent.success(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getPaymentMethod()
            );
        } else {
            event = PaymentEvent.failure(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getPaymentMethod()
            );
        }
        
        kafkaTemplate.send(PAYMENT_TOPIC, payment.getOrderId(), event);
        log.info("Published payment event: {} for order: {}", event.getEventType(), payment.getOrderId());
    }
}
