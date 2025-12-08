package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private ProductMapper productMapper;
    
    @InjectMocks
    private ProductService productService;
    
    private Product testProduct;
    private ProductDto testProductDto;
    
    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId("test-id");
        testProduct.setName("Test Product");
        testProduct.setDescription("Test Description");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setCategoryId("category-id");
        testProduct.setCreatedAt(LocalDateTime.now());
        testProduct.setUpdatedAt(LocalDateTime.now());
        
        testProductDto = new ProductDto();
        testProductDto.setId("test-id");
        testProductDto.setName("Test Product");
        testProductDto.setDescription("Test Description");
        testProductDto.setPrice(new BigDecimal("99.99"));
        testProductDto.setCategoryId("category-id");
        testProductDto.setCreatedAt(LocalDateTime.now());
        testProductDto.setUpdatedAt(LocalDateTime.now());
    }
    
    @Test
    void getAllProducts_ShouldReturnAllProducts() {
        // Given
        List<Product> products = List.of(testProduct);
        List<ProductDto> expectedDtos = List.of(testProductDto);
        
        when(productRepository.findAll()).thenReturn(products);
        when(productMapper.toDtoList(products)).thenReturn(expectedDtos);
        
        // When
        List<ProductDto> result = productService.getAllProducts();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testProductDto.getName(), result.get(0).getName());
        
        verify(productRepository).findAll();
        verify(productMapper).toDtoList(products);
    }
    
    @Test
    void getProductById_WhenProductExists_ShouldReturnProduct() {
        // Given
        when(productRepository.findById("test-id")).thenReturn(Optional.of(testProduct));
        when(productMapper.toDto(testProduct)).thenReturn(testProductDto);
        
        // When
        Optional<ProductDto> result = productService.getProductById("test-id");
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(testProductDto.getName(), result.get().getName());
        
        verify(productRepository).findById("test-id");
        verify(productMapper).toDto(testProduct);
    }
    
    @Test
    void getProductById_WhenProductNotExists_ShouldReturnEmpty() {
        // Given
        when(productRepository.findById("non-existent")).thenReturn(Optional.empty());
        
        // When
        Optional<ProductDto> result = productService.getProductById("non-existent");
        
        // Then
        assertFalse(result.isPresent());
        
        verify(productRepository).findById("non-existent");
        verify(productMapper, never()).toDto(any());
    }
    
    @Test
    void createProduct_ShouldCreateAndReturnProduct() {
        // Given
        Product productToSave = new Product();
        productToSave.setName(testProductDto.getName());
        productToSave.setDescription(testProductDto.getDescription());
        productToSave.setPrice(testProductDto.getPrice());
        productToSave.setCategoryId(testProductDto.getCategoryId());
        
        when(productMapper.toEntity(testProductDto)).thenReturn(productToSave);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productMapper.toDto(testProduct)).thenReturn(testProductDto);
        
        // When
        ProductDto result = productService.createProduct(testProductDto);
        
        // Then
        assertNotNull(result);
        assertEquals(testProductDto.getName(), result.getName());
        
        verify(productMapper).toEntity(testProductDto);
        verify(productRepository).save(any(Product.class));
        verify(productMapper).toDto(testProduct);
    }
}