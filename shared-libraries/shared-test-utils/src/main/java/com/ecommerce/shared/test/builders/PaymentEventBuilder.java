package com.ecommerce.shared.test.builders;

import com.ecommerce.shared.events.PaymentEvent;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Builder for creating test PaymentEvent instances.
 */
public class PaymentEventBuilder extends TestDataBuilder<PaymentEvent> {

    private String paymentId;
    private String orderId;
    private BigDecimal amount;
    private String status;
    private String paymentMethod;
    private LocalDateTime timestamp;

    public PaymentEventBuilder() {
        this.paymentId = randomId();
        this.orderId = randomId();
        this.amount = randomPrice(10.0, 1000.0);
        this.status = "SUCCESS";
        this.paymentMethod = "CREDIT_CARD";
        this.timestamp = now();
    }

    public PaymentEventBuilder withPaymentId(String paymentId) {
        this.paymentId = paymentId;
        return this;
    }

    public PaymentEventBuilder withOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public PaymentEventBuilder withAmount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public PaymentEventBuilder withStatus(String status) {
        this.status = status;
        return this;
    }

    public PaymentEventBuilder withSuccess() {
        this.status = "SUCCESS";
        return this;
    }

    public PaymentEventBuilder withFailure() {
        this.status = "FAILED";
        return this;
    }

    public PaymentEventBuilder withPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public PaymentEventBuilder withTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    @Override
    public PaymentEvent build() {
        PaymentEvent event = new PaymentEvent();
        event.setPaymentId(paymentId);
        event.setOrderId(orderId);
        event.setAmount(amount);
        event.setStatus(status);
        event.setPaymentMethod(paymentMethod);
        event.setTimestamp(timestamp);
        return event;
    }

    public static PaymentEventBuilder aPaymentEvent() {
        return new PaymentEventBuilder();
    }
}
