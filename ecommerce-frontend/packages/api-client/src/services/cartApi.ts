import { apiClient } from '../client';
import { ApiResponse } from '../types';
import { Cart, AddToCartRequest, UpdateCartItemRequest } from '@ecommerce/shared-types';

const ORDER_SERVICE_URL = process.env.REACT_APP_ORDER_SERVICE_URL || 'http://localhost:8082';

export const cartApi = {
  getCart: async (customerId: string): Promise<ApiResponse<Cart>> => {
    return apiClient.get<Cart>(`${ORDER_SERVICE_URL}/api/cart/${customerId}`);
  },

  addToCart: async (
    customerId: string,
    request: AddToCartRequest
  ): Promise<ApiResponse<Cart>> => {
    return apiClient.post<Cart>(`${ORDER_SERVICE_URL}/api/cart/${customerId}/items`, request);
  },

  updateCartItem: async (
    customerId: string,
    itemId: string,
    request: UpdateCartItemRequest
  ): Promise<ApiResponse<Cart>> => {
    return apiClient.put<Cart>(
      `${ORDER_SERVICE_URL}/api/cart/${customerId}/items/${itemId}`,
      request
    );
  },

  removeFromCart: async (customerId: string, itemId: string): Promise<ApiResponse<Cart>> => {
    return apiClient.delete<Cart>(`${ORDER_SERVICE_URL}/api/cart/${customerId}/items/${itemId}`);
  },
};
