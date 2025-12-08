package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchRequest {
    
    private String query;
    private String categoryId;
    private int page = 0;
    private int size = 20;
    private String sortBy = "name";
    private String sortDirection = "asc";
}