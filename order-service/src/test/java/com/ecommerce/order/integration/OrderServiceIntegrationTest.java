package com.ecommerce.order.integration;

import com.ecommerce.order.dto.AddToCartRequest;
import com.ecommerce.order.dto.CartDto;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.CartRepository;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.shared.events.OrderCreatedEvent;
import com.ecommerce.shared.events.PaymentEvent;
import com.ecommerce.shared.test.BaseKafkaIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for Order Service.
 * Tests REST API contracts and Kafka message flow end-to-end.
 * 
 * Requirements: 11.2
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderServiceIntegrationTest extends BaseKafkaIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        cartRepository.deleteAll();
    }

    @Test
    void shouldCreateCartAndAddItems() {
        // Given: A customer wants to add items to cart
        String customerId = "customer-123";
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId("product-456");
        request.setQuantity(2);

        // When: Adding item to cart via REST API
        ResponseEntity<CartDto> response = restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                request,
                CartDto.class
        );

        // Then: Cart should be created with the item
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCustomerId()).isEqualTo(customerId);
        assertThat(response.getBody().getItems()).hasSize(1);
        assertThat(response.getBody().getItems().get(0).getProductId()).isEqualTo("product-456");
        assertThat(response.getBody().getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldCreateOrderAndPublishKafkaEvent() throws InterruptedException {
        // Given: A customer with items in cart
        String customerId = "customer-789";
        
        // Add items to cart
        AddToCartRequest cartRequest = new AddToCartRequest();
        cartRequest.setProductId("product-111");
        cartRequest.setQuantity(3);
        restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                cartRequest,
                CartDto.class
        );

        // Set up Kafka consumer to capture order-created events
        BlockingQueue<ConsumerRecord<String, OrderCreatedEvent>> records = createRecordQueue();
        KafkaMessageListenerContainer<String, OrderCreatedEvent> container = 
                createKafkaConsumer("order-created", OrderCreatedEvent.class, records);
        container.start();

        try {
            // When: Creating an order
            CreateOrderRequest orderRequest = new CreateOrderRequest();
            orderRequest.setCustomerId(customerId);

            ResponseEntity<OrderDto> response = restTemplate.postForEntity(
                    "/api/orders",
                    orderRequest,
                    OrderDto.class
            );

            // Then: Order should be created successfully
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getCustomerId()).isEqualTo(customerId);
            assertThat(response.getBody().getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.getBody().getItems()).hasSize(1);

            // And: Order-created event should be published to Kafka
            ConsumerRecord<String, OrderCreatedEvent> record = pollForRecord(records, Duration.ofSeconds(10));
            assertThat(record).isNotNull();
            
            OrderCreatedEvent event = record.value();
            assertThat(event).isNotNull();
            assertThat(event.getOrderId()).isEqualTo(response.getBody().getId());
            assertThat(event.getCustomerId()).isEqualTo(customerId);
            assertThat(event.getItems()).hasSize(1);
            assertThat(event.getItems().get(0).getProductId()).isEqualTo("product-111");
            assertThat(event.getItems().get(0).getQuantity()).isEqualTo(3);
        } finally {
            container.stop();
        }
    }

    @Test
    void shouldUpdateOrderStatusOnPaymentSuccessEvent() throws Exception {
        // Given: An existing order
        String customerId = "customer-999";
        
        // Create cart and order
        AddToCartRequest cartRequest = new AddToCartRequest();
        cartRequest.setProductId("product-222");
        cartRequest.setQuantity(1);
        restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                cartRequest,
                CartDto.class
        );

        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setCustomerId(customerId);
        ResponseEntity<OrderDto> orderResponse = restTemplate.postForEntity(
                "/api/orders",
                orderRequest,
                OrderDto.class
        );
        
        String orderId = orderResponse.getBody().getId();

        // When: Payment success event is published
        KafkaTemplate<String, PaymentEvent> producer = createKafkaProducer(PaymentEvent.class);
        
        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setPaymentId("payment-123");
        paymentEvent.setOrderId(orderId);
        paymentEvent.setAmount(BigDecimal.valueOf(100.00));
        paymentEvent.setStatus("SUCCESS");
        paymentEvent.setPaymentMethod("CREDIT_CARD");
        paymentEvent.setTimestamp(LocalDateTime.now());
        
        producer.send("payment-events", paymentEvent).get();

        // Wait for event processing
        Thread.sleep(2000);

        // Then: Order status should be updated to PAID
        ResponseEntity<OrderDto> updatedOrderResponse = restTemplate.getForEntity(
                "/api/orders/" + orderId,
                OrderDto.class
        );

        assertThat(updatedOrderResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedOrderResponse.getBody()).isNotNull();
        assertThat(updatedOrderResponse.getBody().getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldUpdateOrderStatusOnPaymentFailureEvent() throws Exception {
        // Given: An existing order
        String customerId = "customer-888";
        
        // Create cart and order
        AddToCartRequest cartRequest = new AddToCartRequest();
        cartRequest.setProductId("product-333");
        cartRequest.setQuantity(1);
        restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                cartRequest,
                CartDto.class
        );

        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setCustomerId(customerId);
        ResponseEntity<OrderDto> orderResponse = restTemplate.postForEntity(
                "/api/orders",
                orderRequest,
                OrderDto.class
        );
        
        String orderId = orderResponse.getBody().getId();

        // When: Payment failure event is published
        KafkaTemplate<String, PaymentEvent> producer = createKafkaProducer(PaymentEvent.class);
        
        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setPaymentId("payment-456");
        paymentEvent.setOrderId(orderId);
        paymentEvent.setAmount(BigDecimal.valueOf(100.00));
        paymentEvent.setStatus("FAILED");
        paymentEvent.setPaymentMethod("CREDIT_CARD");
        paymentEvent.setTimestamp(LocalDateTime.now());
        
        producer.send("payment-events", paymentEvent).get();

        // Wait for event processing
        Thread.sleep(2000);

        // Then: Order status should be updated to FAILED
        ResponseEntity<OrderDto> updatedOrderResponse = restTemplate.getForEntity(
                "/api/orders/" + orderId,
                OrderDto.class
        );

        assertThat(updatedOrderResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedOrderResponse.getBody()).isNotNull();
        assertThat(updatedOrderResponse.getBody().getStatus()).isEqualTo(OrderStatus.FAILED);
    }

    @Test
    void shouldRetrieveOrderHistory() {
        // Given: A customer with multiple orders
        String customerId = "customer-777";
        
        // Create first order
        AddToCartRequest cartRequest1 = new AddToCartRequest();
        cartRequest1.setProductId("product-444");
        cartRequest1.setQuantity(1);
        restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                cartRequest1,
                CartDto.class
        );
        
        CreateOrderRequest orderRequest1 = new CreateOrderRequest();
        orderRequest1.setCustomerId(customerId);
        restTemplate.postForEntity("/api/orders", orderRequest1, OrderDto.class);

        // Create second order
        AddToCartRequest cartRequest2 = new AddToCartRequest();
        cartRequest2.setProductId("product-555");
        cartRequest2.setQuantity(2);
        restTemplate.postForEntity(
                "/api/cart/" + customerId + "/items",
                cartRequest2,
                CartDto.class
        );
        
        CreateOrderRequest orderRequest2 = new CreateOrderRequest();
        orderRequest2.setCustomerId(customerId);
        restTemplate.postForEntity("/api/orders", orderRequest2, OrderDto.class);

        // When: Retrieving order history
        ResponseEntity<OrderDto[]> response = restTemplate.getForEntity(
                "/api/orders/customer/" + customerId,
                OrderDto[].class
        );

        // Then: All orders should be returned
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()[0].getCustomerId()).isEqualTo(customerId);
        assertThat(response.getBody()[1].getCustomerId()).isEqualTo(customerId);
    }
}
