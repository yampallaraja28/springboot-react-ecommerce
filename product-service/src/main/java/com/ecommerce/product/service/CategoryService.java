package com.ecommerce.product.service;

import com.ecommerce.product.dto.CategoryDto;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.mapper.CategoryMapper;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    
    public List<CategoryDto> getAllCategories() {
        log.debug("Fetching all categories");
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toDtoList(categories);
    }
    
    public Optional<CategoryDto> getCategoryById(String id) {
        log.debug("Fetching category by id: {}", id);
        return categoryRepository.findById(id)
                .map(categoryMapper::toDto);
    }
    
    public CategoryDto getCategoryByIdOrThrow(String id) {
        return getCategoryById(id)
                .orElseThrow(() -> new BusinessException("Category not found with id: " + id, "CATEGORY_NOT_FOUND"));
    }
    
    public Optional<CategoryDto> getCategoryByName(String name) {
        log.debug("Fetching category by name: {}", name);
        return categoryRepository.findByName(name)
                .map(categoryMapper::toDto);
    }
    
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        log.debug("Creating new category: {}", categoryDto.getName());
        
        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new BusinessException("Category already exists with name: " + categoryDto.getName(), "CATEGORY_ALREADY_EXISTS");
        }
        
        Category category = categoryMapper.toEntity(categoryDto);
        category.setId(null); // Ensure new category gets generated ID
        
        Category savedCategory = categoryRepository.save(category);
        log.info("Created category with id: {}", savedCategory.getId());
        
        return categoryMapper.toDto(savedCategory);
    }
    
    @Transactional
    public CategoryDto updateCategory(String id, CategoryDto categoryDto) {
        log.debug("Updating category with id: {}", id);
        
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Category not found with id: " + id, "CATEGORY_NOT_FOUND"));
        
        // Check if name is being changed and if new name already exists
        if (!existingCategory.getName().equals(categoryDto.getName()) && 
            categoryRepository.existsByName(categoryDto.getName())) {
            throw new BusinessException("Category already exists with name: " + categoryDto.getName(), "CATEGORY_ALREADY_EXISTS");
        }
        
        // Update fields
        existingCategory.setName(categoryDto.getName());
        existingCategory.setDescription(categoryDto.getDescription());
        
        Category savedCategory = categoryRepository.save(existingCategory);
        log.info("Updated category with id: {}", savedCategory.getId());
        
        return categoryMapper.toDto(savedCategory);
    }
    
    @Transactional
    public void deleteCategory(String id) {
        log.debug("Deleting category with id: {}", id);
        
        if (!categoryRepository.existsById(id)) {
            throw new BusinessException("Category not found with id: " + id, "CATEGORY_NOT_FOUND");
        }
        
        categoryRepository.deleteById(id);
        log.info("Deleted category with id: {}", id);
    }
}