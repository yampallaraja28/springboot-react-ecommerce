package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeTry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * **Feature: ecommerce-microservices-platform, Property 1: Product catalog completeness**
 * **Validates: Requirements 1.1**
 * 
 * Property: For any product dataset, when requesting the product catalog, the response should 
 * contain all products with complete details (id, name, description, price, category).
 */
@net.jqwik.spring.JqwikSpringSupport
@SpringBootTest
class ProductServiceProductCatalogCompletenessPropertyTest {

    static PostgreSQLContainer<?> postgres;

    static {
        postgres = new PostgreSQLContainer<>("postgres:14-alpine")
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test")
                .withReuse(true);
        postgres.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeTry
    void cleanDatabase() {
        if (productRepository != null && categoryRepository != null) {
            productRepository.deleteAll();
            categoryRepository.deleteAll();
        }
    }

    @Property(tries = 100)
    void productCatalogCompleteness(@ForAll("productLists") List<Product> products) {
        // Given: A set of products in the database
        // First, ensure categories exist
        List<String> distinctCategoryIds = products.stream()
                .map(Product::getCategoryId)
                .distinct()
                .collect(Collectors.toList());
        
        for (String categoryId : distinctCategoryIds) {
            if (!categoryRepository.existsById(categoryId)) {
                Category category = new Category();
                category.setId(categoryId);
                category.setName("Category " + categoryId);
                category.setDescription("Test category");
                categoryRepository.save(category);
            }
        }
        
        // Save all products
        List<Product> savedProducts = productRepository.saveAll(products);

        // When: Requesting the product catalog
        List<ProductDto> catalogProducts = productService.getAllProducts();

        // Then: The catalog should contain all products
        assertThat(catalogProducts)
                .as("Catalog should contain all products")
                .hasSize(savedProducts.size());

        // And: Each product should have complete details
        for (ProductDto catalogProduct : catalogProducts) {
            // Verify all required fields are present and non-null
            assertThat(catalogProduct.getId())
                    .as("Product ID should be present")
                    .isNotNull()
                    .isNotBlank();

            assertThat(catalogProduct.getName())
                    .as("Product name should be present")
                    .isNotNull()
                    .isNotBlank();

            assertThat(catalogProduct.getDescription())
                    .as("Product description should be present")
                    .isNotNull()
                    .isNotBlank();

            assertThat(catalogProduct.getPrice())
                    .as("Product price should be present and positive")
                    .isNotNull()
                    .isPositive();

            assertThat(catalogProduct.getCategoryId())
                    .as("Product category should be present")
                    .isNotNull()
                    .isNotBlank();

            assertThat(catalogProduct.getCreatedAt())
                    .as("Product createdAt timestamp should be present")
                    .isNotNull();

            assertThat(catalogProduct.getUpdatedAt())
                    .as("Product updatedAt timestamp should be present")
                    .isNotNull();

            // Verify the product exists in the saved products
            assertThat(savedProducts)
                    .as("Catalog product should exist in saved products")
                    .extracting(Product::getId)
                    .contains(catalogProduct.getId());
        }

        // Verify all saved products are in the catalog
        List<String> catalogIds = catalogProducts.stream()
                .map(ProductDto::getId)
                .collect(Collectors.toList());

        for (Product savedProduct : savedProducts) {
            assertThat(catalogIds)
                    .as("Saved product should be in catalog")
                    .contains(savedProduct.getId());
        }
    }

    @Provide
    Arbitrary<List<Product>> productLists() {
        return Arbitraries.integers().between(0, 20)
                .flatMap(size -> products().list().ofSize(size));
    }

    @Provide
    Arbitrary<Product> products() {
        Arbitrary<String> names = Arbitraries.strings()
                .alpha()
                .ofMinLength(3)
                .ofMaxLength(50);

        Arbitrary<String> descriptions = Arbitraries.strings()
                .alpha()
                .numeric()
                .withChars(' ', ',', '.')
                .ofMinLength(10)
                .ofMaxLength(200);

        Arbitrary<BigDecimal> prices = Arbitraries.doubles()
                .between(0.01, 10000.0)
                .map(d -> BigDecimal.valueOf(d).setScale(2, BigDecimal.ROUND_HALF_UP));

        Arbitrary<String> categories = Arbitraries.of(
                "electronics", "kitchen", "furniture", "books", "clothing"
        );

        Arbitrary<String> imageUrls = Arbitraries.oneOf(
                Arbitraries.just((String) null),
                Arbitraries.strings()
                        .alpha()
                        .numeric()
                        .ofMinLength(10)
                        .ofMaxLength(50)
                        .map(s -> "https://example.com/" + s + ".jpg")
        );

        return Combinators.combine(names, descriptions, prices, categories, imageUrls)
                .as((name, description, price, category, imageUrl) -> {
                    Product product = new Product();
                    product.setName(name);
                    product.setDescription(description);
                    product.setPrice(price);
                    product.setCategoryId(category);
                    product.setImageUrl(imageUrl);
                    return product;
                });
    }
}
