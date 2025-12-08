package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    
    private String id;
    
    @NotBlank(message = "Category name is required")
    private String name;
    
    private String description;
    private LocalDateTime createdAt;
}