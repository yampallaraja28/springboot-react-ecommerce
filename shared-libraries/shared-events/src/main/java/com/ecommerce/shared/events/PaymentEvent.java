package com.ecommerce.shared.events;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PaymentEvent extends BaseEvent {
    private String paymentId;
    private String orderId;
    private BigDecimal amount;
    private String status; // SUCCESS, FAILED
    private String paymentMethod;

    public PaymentEvent(String eventType, String paymentId, String orderId, BigDecimal amount, String status, String paymentMethod) {
        super(eventType);
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    public static PaymentEvent success(String paymentId, String orderId, BigDecimal amount, String paymentMethod) {
        return new PaymentEvent("PAYMENT_SUCCESS", paymentId, orderId, amount, "SUCCESS", paymentMethod);
    }

    public static PaymentEvent failure(String paymentId, String orderId, BigDecimal amount, String paymentMethod) {
        return new PaymentEvent("PAYMENT_FAILURE", paymentId, orderId, amount, "FAILED", paymentMethod);
    }
}