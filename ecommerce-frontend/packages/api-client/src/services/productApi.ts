import { apiClient } from '../client';
import { ApiResponse, PaginatedResponse } from '../types';
import { Product, Category } from '@ecommerce/shared-types';

const PRODUCT_SERVICE_URL = process.env.REACT_APP_PRODUCT_SERVICE_URL || 'http://localhost:8081';

export const productApi = {
  getProducts: async (params?: {
    page?: number;
    pageSize?: number;
  }): Promise<ApiResponse<PaginatedResponse<Product>>> => {
    return apiClient.get<PaginatedResponse<Product>>(`${PRODUCT_SERVICE_URL}/api/products`, {
      params,
    });
  },

  getProduct: async (id: string): Promise<ApiResponse<Product>> => {
    return apiClient.get<Product>(`${PRODUCT_SERVICE_URL}/api/products/${id}`);
  },

  searchProducts: async (query: string): Promise<ApiResponse<Product[]>> => {
    return apiClient.get<Product[]>(`${PRODUCT_SERVICE_URL}/api/products/search`, {
      params: { q: query },
    });
  },

  getProductsByCategory: async (categoryId: string): Promise<ApiResponse<Product[]>> => {
    return apiClient.get<Product[]>(`${PRODUCT_SERVICE_URL}/api/products/category/${categoryId}`);
  },

  getCategories: async (): Promise<ApiResponse<Category[]>> => {
    return apiClient.get<Category[]>(`${PRODUCT_SERVICE_URL}/api/categories`);
  },
};
