package com.ecommerce.product.config;

import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            initializeCategories();
        }
        
        if (productRepository.count() == 0) {
            initializeProducts();
        }
    }
    
    private void initializeCategories() {
        log.info("Initializing categories...");
        
        List<Category> categories = List.of(
                new Category(null, "Electronics", "Electronic devices and gadgets", null),
                new Category(null, "Clothing", "Apparel and fashion items", null),
                new Category(null, "Books", "Books and educational materials", null),
                new Category(null, "Home & Garden", "Home improvement and garden supplies", null),
                new Category(null, "Sports", "Sports equipment and accessories", null)
        );
        
        categoryRepository.saveAll(categories);
        log.info("Initialized {} categories", categories.size());
    }
    
    private void initializeProducts() {
        log.info("Initializing products...");
        
        List<Category> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            log.warn("No categories found, skipping product initialization");
            return;
        }
        
        String electronicsId = categories.stream()
                .filter(c -> "Electronics".equals(c.getName()))
                .findFirst()
                .map(Category::getId)
                .orElse(categories.get(0).getId());
        
        String clothingId = categories.stream()
                .filter(c -> "Clothing".equals(c.getName()))
                .findFirst()
                .map(Category::getId)
                .orElse(categories.get(0).getId());
        
        String booksId = categories.stream()
                .filter(c -> "Books".equals(c.getName()))
                .findFirst()
                .map(Category::getId)
                .orElse(categories.get(0).getId());
        
        List<Product> products = List.of(
                new Product(null, "iPhone 15 Pro", "Latest Apple smartphone with advanced camera system", 
                           new BigDecimal("999.99"), electronicsId, null, null, null),
                new Product(null, "Samsung Galaxy S24", "Premium Android smartphone with AI features", 
                           new BigDecimal("899.99"), electronicsId, null, null, null),
                new Product(null, "MacBook Air M3", "Lightweight laptop with Apple M3 chip", 
                           new BigDecimal("1299.99"), electronicsId, null, null, null),
                new Product(null, "Dell XPS 13", "Ultra-portable Windows laptop", 
                           new BigDecimal("1099.99"), electronicsId, null, null, null),
                new Product(null, "Sony WH-1000XM5", "Noise-canceling wireless headphones", 
                           new BigDecimal("399.99"), electronicsId, null, null, null),
                
                new Product(null, "Levi's 501 Jeans", "Classic straight-leg denim jeans", 
                           new BigDecimal("79.99"), clothingId, null, null, null),
                new Product(null, "Nike Air Max 270", "Comfortable running shoes", 
                           new BigDecimal("149.99"), clothingId, null, null, null),
                new Product(null, "Adidas Ultraboost 22", "High-performance running shoes", 
                           new BigDecimal("179.99"), clothingId, null, null, null),
                new Product(null, "Patagonia Fleece Jacket", "Warm and sustainable outdoor jacket", 
                           new BigDecimal("129.99"), clothingId, null, null, null),
                
                new Product(null, "Clean Code", "A Handbook of Agile Software Craftsmanship by Robert Martin", 
                           new BigDecimal("39.99"), booksId, null, null, null),
                new Product(null, "Design Patterns", "Elements of Reusable Object-Oriented Software", 
                           new BigDecimal("54.99"), booksId, null, null, null),
                new Product(null, "Spring Boot in Action", "Comprehensive guide to Spring Boot development", 
                           new BigDecimal("49.99"), booksId, null, null, null)
        );
        
        productRepository.saveAll(products);
        log.info("Initialized {} products", products.size());
    }
}