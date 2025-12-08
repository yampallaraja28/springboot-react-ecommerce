package com.ecommerce.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.ecommerce.order", "com.ecommerce.shared"})
@EnableJpaRepositories(basePackages = "com.ecommerce.order.repository")
@EntityScan(basePackages = {"com.ecommerce.order.entity", "com.ecommerce.shared.dto"})
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}