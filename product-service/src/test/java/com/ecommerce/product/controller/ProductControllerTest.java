package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

@WebMvcTest(value = ProductController.class, 
    excludeAutoConfiguration = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ProductService productService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void getAllProducts_ShouldReturnProductsPage() throws Exception {
        // Given
        ProductDto productDto = createTestProductDto();
        Page<ProductDto> productsPage = new PageImpl<>(List.of(productDto), PageRequest.of(0, 20), 1);
        
        when(productService.getAllProducts(any())).thenReturn(productsPage);
        
        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].name").value("Test Product"));
    }
    
    @Test
    void getProductById_WhenProductExists_ShouldReturnProduct() throws Exception {
        // Given
        ProductDto productDto = createTestProductDto();
        when(productService.getProductByIdOrThrow("test-id")).thenReturn(productDto);
        
        // When & Then
        mockMvc.perform(get("/api/products/test-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Test Product"))
                .andExpect(jsonPath("$.data.price").value(99.99));
    }
    
    @Test
    void createProduct_WithValidData_ShouldCreateProduct() throws Exception {
        // Given
        ProductDto inputDto = createTestProductDto();
        inputDto.setId(null); // New product shouldn't have ID
        
        ProductDto createdDto = createTestProductDto();
        when(productService.createProduct(any(ProductDto.class))).thenReturn(createdDto);
        
        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Test Product"));
    }
    
    @Test
    void searchProducts_WithQuery_ShouldReturnFilteredResults() throws Exception {
        // Given
        ProductDto productDto = createTestProductDto();
        Page<ProductDto> searchResults = new PageImpl<>(List.of(productDto), PageRequest.of(0, 20), 1);
        
        when(productService.searchProducts(any())).thenReturn(searchResults);
        
        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("q", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());
    }
    
    private ProductDto createTestProductDto() {
        ProductDto dto = new ProductDto();
        dto.setId("test-id");
        dto.setName("Test Product");
        dto.setDescription("Test Description");
        dto.setPrice(new BigDecimal("99.99"));
        dto.setCategoryId("category-id");
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }
}