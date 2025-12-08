import { apiClient } from '../client';
import { ApiResponse } from '../types';
import { Payment, PaymentRequest } from '@ecommerce/shared-types';

const PAYMENT_SERVICE_URL = process.env.REACT_APP_PAYMENT_SERVICE_URL || 'http://localhost:8084';

export const paymentApi = {
  processPayment: async (request: PaymentRequest): Promise<ApiResponse<Payment>> => {
    return apiClient.post<Payment>(`${PAYMENT_SERVICE_URL}/api/payments`, request);
  },

  getPayment: async (paymentId: string): Promise<ApiResponse<Payment>> => {
    return apiClient.get<Payment>(`${PAYMENT_SERVICE_URL}/api/payments/${paymentId}`);
  },

  getPaymentsByOrder: async (orderId: string): Promise<ApiResponse<Payment[]>> => {
    return apiClient.get<Payment[]>(`${PAYMENT_SERVICE_URL}/api/payments/order/${orderId}`);
  },
};
