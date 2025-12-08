import { apiClient } from '../client';
import { ApiResponse } from '../types';
import { Order, CreateOrderRequest } from '@ecommerce/shared-types';

const ORDER_SERVICE_URL = process.env.REACT_APP_ORDER_SERVICE_URL || 'http://localhost:8082';

export const orderApi = {
  createOrder: async (request: CreateOrderRequest): Promise<ApiResponse<Order>> => {
    return apiClient.post<Order>(`${ORDER_SERVICE_URL}/api/orders`, request);
  },

  getOrders: async (customerId: string): Promise<ApiResponse<Order[]>> => {
    return apiClient.get<Order[]>(`${ORDER_SERVICE_URL}/api/orders/${customerId}`);
  },

  getOrder: async (orderId: string): Promise<ApiResponse<Order>> => {
    return apiClient.get<Order>(`${ORDER_SERVICE_URL}/api/orders/${orderId}`);
  },
};
