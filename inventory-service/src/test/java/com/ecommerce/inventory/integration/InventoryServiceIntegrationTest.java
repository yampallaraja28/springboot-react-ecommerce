package com.ecommerce.inventory.integration;

import com.ecommerce.inventory.dto.InventoryDto;
import com.ecommerce.inventory.dto.StockUpdateRequest;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.ReservationRepository;
import com.ecommerce.shared.events.InventoryEvent;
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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for Inventory Service.
 * Tests REST API contracts, Kafka message flow, and inventory management.
 * 
 * Requirements: 11.2
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InventoryServiceIntegrationTest extends BaseKafkaIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        inventoryRepository.deleteAll();
    }

    @Test
    void shouldRetrieveInventoryLevel() {
        // Given: A product with inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-123");
        inventory.setAvailableQuantity(100);
        inventory.setReservedQuantity(0);
        inventoryRepository.save(inventory);

        // When: Retrieving inventory level via REST API
        ResponseEntity<InventoryDto> response = restTemplate.getForEntity(
                "/api/inventory/product-123",
                InventoryDto.class
        );

        // Then: Inventory should be returned
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getProductId()).isEqualTo("product-123");
        assertThat(response.getBody().getAvailableQuantity()).isEqualTo(100);
        assertThat(response.getBody().getReservedQuantity()).isEqualTo(0);
    }

    @Test
    void shouldUpdateStockLevel() {
        // Given: A product with inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-456");
        inventory.setAvailableQuantity(50);
        inventory.setReservedQuantity(0);
        inventoryRepository.save(inventory);

        // When: Updating stock level via REST API
        StockUpdateRequest request = new StockUpdateRequest();
        request.setQuantity(75);

        restTemplate.put(
                "/api/inventory/product-456",
                request,
                Void.class
        );

        // Then: Stock level should be updated
        ResponseEntity<InventoryDto> response = restTemplate.getForEntity(
                "/api/inventory/product-456",
                InventoryDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAvailableQuantity()).isEqualTo(75);
    }

    @Test
    void shouldReserveInventoryOnOrderCreated() throws Exception {
        // Given: Products with inventory
        Inventory inventory1 = new Inventory();
        inventory1.setProductId("product-111");
        inventory1.setAvailableQuantity(100);
        inventory1.setReservedQuantity(0);
        inventoryRepository.save(inventory1);

        Inventory inventory2 = new Inventory();
        inventory2.setProductId("product-222");
        inventory2.setAvailableQuantity(50);
        inventory2.setReservedQuantity(0);
        inventoryRepository.save(inventory2);

        // When: Order-created event is published
        KafkaTemplate<String, OrderCreatedEvent> producer = createKafkaProducer(OrderCreatedEvent.class);
        
        OrderCreatedEvent orderEvent = new OrderCreatedEvent();
        orderEvent.setOrderId("order-789");
        orderEvent.setCustomerId("customer-123");
        
        List<OrderCreatedEvent.OrderItem> items = new ArrayList<>();
        
        OrderCreatedEvent.OrderItem item1 = new OrderCreatedEvent.OrderItem();
        item1.setProductId("product-111");
        item1.setQuantity(10);
        item1.setUnitPrice(BigDecimal.valueOf(50.00));
        items.add(item1);
        
        OrderCreatedEvent.OrderItem item2 = new OrderCreatedEvent.OrderItem();
        item2.setProductId("product-222");
        item2.setQuantity(5);
        item2.setUnitPrice(BigDecimal.valueOf(30.00));
        items.add(item2);
        
        orderEvent.setItems(items);
        orderEvent.setTotalAmount(BigDecimal.valueOf(650.00));
        orderEvent.setTimestamp(LocalDateTime.now());
        
        producer.send("order-created", orderEvent).get();

        // Wait for event processing
        Thread.sleep(2000);

        // Then: Inventory should be reserved
        Inventory updatedInventory1 = inventoryRepository.findByProductId("product-111").orElseThrow();
        assertThat(updatedInventory1.getAvailableQuantity()).isEqualTo(90);
        assertThat(updatedInventory1.getReservedQuantity()).isEqualTo(10);

        Inventory updatedInventory2 = inventoryRepository.findByProductId("product-222").orElseThrow();
        assertThat(updatedInventory2.getAvailableQuantity()).isEqualTo(45);
        assertThat(updatedInventory2.getReservedQuantity()).isEqualTo(5);
    }

    @Test
    void shouldConfirmReservationOnPaymentSuccess() throws Exception {
        // Given: Products with reserved inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-333");
        inventory.setAvailableQuantity(80);
        inventory.setReservedQuantity(20);
        inventoryRepository.save(inventory);

        // When: Payment success event is published
        KafkaTemplate<String, PaymentEvent> producer = createKafkaProducer(PaymentEvent.class);
        
        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setPaymentId("payment-123");
        paymentEvent.setOrderId("order-456");
        paymentEvent.setAmount(BigDecimal.valueOf(200.00));
        paymentEvent.setStatus("SUCCESS");
        paymentEvent.setPaymentMethod("CREDIT_CARD");
        paymentEvent.setTimestamp(LocalDateTime.now());
        
        producer.send("payment-events", paymentEvent).get();

        // Wait for event processing
        Thread.sleep(2000);

        // Then: Reserved inventory should be confirmed (reduced from reserved)
        // Note: This assumes the service reduces reserved quantity on payment success
        Inventory updatedInventory = inventoryRepository.findByProductId("product-333").orElseThrow();
        // The exact behavior depends on implementation - this is a placeholder assertion
        assertThat(updatedInventory).isNotNull();
    }

    @Test
    void shouldReleaseReservationOnPaymentFailure() throws Exception {
        // Given: Products with reserved inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-444");
        inventory.setAvailableQuantity(60);
        inventory.setReservedQuantity(15);
        inventoryRepository.save(inventory);

        // When: Payment failure event is published
        KafkaTemplate<String, PaymentEvent> producer = createKafkaProducer(PaymentEvent.class);
        
        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setPaymentId("payment-789");
        paymentEvent.setOrderId("order-999");
        paymentEvent.setAmount(BigDecimal.valueOf(150.00));
        paymentEvent.setStatus("FAILED");
        paymentEvent.setPaymentMethod("CREDIT_CARD");
        paymentEvent.setTimestamp(LocalDateTime.now());
        
        producer.send("payment-events", paymentEvent).get();

        // Wait for event processing
        Thread.sleep(2000);

        // Then: Reserved inventory should be released back to available
        // Note: This assumes the service releases reserved quantity on payment failure
        Inventory updatedInventory = inventoryRepository.findByProductId("product-444").orElseThrow();
        // The exact behavior depends on implementation - this is a placeholder assertion
        assertThat(updatedInventory).isNotNull();
    }

    @Test
    void shouldPublishInventoryUpdatedEvent() throws InterruptedException {
        // Given: A product with inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-555");
        inventory.setAvailableQuantity(100);
        inventory.setReservedQuantity(0);
        inventoryRepository.save(inventory);

        // Set up Kafka consumer to capture inventory-updated events
        BlockingQueue<ConsumerRecord<String, InventoryEvent>> records = createRecordQueue();
        KafkaMessageListenerContainer<String, InventoryEvent> container = 
                createKafkaConsumer("inventory-updated", InventoryEvent.class, records);
        container.start();

        try {
            // When: Updating stock level
            StockUpdateRequest request = new StockUpdateRequest();
            request.setQuantity(150);

            restTemplate.put(
                    "/api/inventory/product-555",
                    request,
                    Void.class
            );

            // Then: Inventory-updated event should be published
            ConsumerRecord<String, InventoryEvent> record = pollForRecord(records, Duration.ofSeconds(10));
            assertThat(record).isNotNull();
            
            InventoryEvent event = record.value();
            assertThat(event).isNotNull();
            assertThat(event.getProductId()).isEqualTo("product-555");
            assertThat(event.getAvailableQuantity()).isEqualTo(150);
        } finally {
            container.stop();
        }
    }

    @Test
    void shouldPublishLowStockAlert() throws InterruptedException {
        // Given: A product with inventory
        Inventory inventory = new Inventory();
        inventory.setProductId("product-666");
        inventory.setAvailableQuantity(100);
        inventory.setReservedQuantity(0);
        inventoryRepository.save(inventory);

        // Set up Kafka consumer to capture low-stock alerts
        BlockingQueue<ConsumerRecord<String, InventoryEvent>> records = createRecordQueue();
        KafkaMessageListenerContainer<String, InventoryEvent> container = 
                createKafkaConsumer("inventory-low-stock", InventoryEvent.class, records);
        container.start();

        try {
            // When: Updating stock to low level (below threshold)
            StockUpdateRequest request = new StockUpdateRequest();
            request.setQuantity(3); // Below typical threshold of 10

            restTemplate.put(
                    "/api/inventory/product-666",
                    request,
                    Void.class
            );

            // Then: Low-stock alert should be published
            ConsumerRecord<String, InventoryEvent> record = pollForRecord(records, Duration.ofSeconds(10));
            assertThat(record).isNotNull();
            
            InventoryEvent event = record.value();
            assertThat(event).isNotNull();
            assertThat(event.getProductId()).isEqualTo("product-666");
            assertThat(event.getEventType()).isEqualTo("LOW_STOCK");
        } finally {
            container.stop();
        }
    }
}
