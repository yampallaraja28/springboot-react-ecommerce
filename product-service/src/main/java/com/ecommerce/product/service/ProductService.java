package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.dto.ProductSearchRequest;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    
    public List<ProductDto> getAllProducts() {
        log.debug("Fetching all products");
        List<Product> products = productRepository.findAll();
        return productMapper.toDtoList(products);
    }
    
    public Page<ProductDto> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products with pagination: {}", pageable);
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(productMapper::toDto);
    }
    
    public Optional<ProductDto> getProductById(String id) {
        log.debug("Fetching product by id: {}", id);
        return productRepository.findById(id)
                .map(productMapper::toDto);
    }
    
    public ProductDto getProductByIdOrThrow(String id) {
        return getProductById(id)
                .orElseThrow(() -> new BusinessException("Product not found with id: " + id, "PRODUCT_NOT_FOUND"));
    }
    
    public List<ProductDto> getProductsByCategory(String categoryId) {
        log.debug("Fetching products by category: {}", categoryId);
        List<Product> products = productRepository.findByCategoryId(categoryId);
        return productMapper.toDtoList(products);
    }
    
    public Page<ProductDto> getProductsByCategory(String categoryId, Pageable pageable) {
        log.debug("Fetching products by category: {} with pagination: {}", categoryId, pageable);
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        return products.map(productMapper::toDto);
    }
    
    public Page<ProductDto> searchProducts(ProductSearchRequest searchRequest) {
        log.debug("Searching products with request: {}", searchRequest);
        
        Page<Product> products;
        
        if (searchRequest.getQuery() != null && !searchRequest.getQuery().trim().isEmpty()) {
            // For search queries, use unsorted pageable since we have custom ranking in the query
            Pageable unsortedPageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize());
            
            if (searchRequest.getCategoryId() != null && !searchRequest.getCategoryId().trim().isEmpty()) {
                // Search within specific category with ranking
                products = productRepository.findByCategoryIdAndNameOrDescriptionContainingIgnoreCase(
                        searchRequest.getCategoryId(), searchRequest.getQuery().trim(), unsortedPageable);
            } else {
                // Search across all products with ranking
                products = productRepository.findByNameOrDescriptionContainingIgnoreCase(
                        searchRequest.getQuery().trim(), unsortedPageable);
            }
        } else {
            // For non-search operations, use regular sorting
            Pageable pageable = createPageable(searchRequest);
            
            if (searchRequest.getCategoryId() != null && !searchRequest.getCategoryId().trim().isEmpty()) {
                // Filter by category only
                products = productRepository.findByCategoryId(searchRequest.getCategoryId(), pageable);
            } else {
                // No filters, return all products
                products = productRepository.findAll(pageable);
            }
        }
        
        return products.map(productMapper::toDto);
    }
    
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        log.debug("Creating new product: {}", productDto.getName());
        
        Product product = productMapper.toEntity(productDto);
        product.setId(null); // Ensure new product gets generated ID
        
        Product savedProduct = productRepository.save(product);
        log.info("Created product with id: {}", savedProduct.getId());
        
        return productMapper.toDto(savedProduct);
    }
    
    @Transactional
    public ProductDto updateProduct(String id, ProductDto productDto) {
        log.debug("Updating product with id: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Product not found with id: " + id, "PRODUCT_NOT_FOUND"));
        
        // Update fields
        existingProduct.setName(productDto.getName());
        existingProduct.setDescription(productDto.getDescription());
        existingProduct.setPrice(productDto.getPrice());
        existingProduct.setCategoryId(productDto.getCategoryId());
        existingProduct.setImageUrl(productDto.getImageUrl());
        
        Product savedProduct = productRepository.save(existingProduct);
        log.info("Updated product with id: {}", savedProduct.getId());
        
        return productMapper.toDto(savedProduct);
    }
    
    @Transactional
    public void deleteProduct(String id) {
        log.debug("Deleting product with id: {}", id);
        
        if (!productRepository.existsById(id)) {
            throw new BusinessException("Product not found with id: " + id, "PRODUCT_NOT_FOUND");
        }
        
        productRepository.deleteById(id);
        log.info("Deleted product with id: {}", id);
    }
    
    private Pageable createPageable(ProductSearchRequest searchRequest) {
        Sort sort = Sort.by(
                "desc".equalsIgnoreCase(searchRequest.getSortDirection()) 
                        ? Sort.Direction.DESC 
                        : Sort.Direction.ASC,
                searchRequest.getSortBy()
        );
        
        return PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);
    }
}