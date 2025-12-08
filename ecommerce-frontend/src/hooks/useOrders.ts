import { useState, useCallback } from 'react';
import { useUserContext } from '../context/UserContext';
import { orderApi } from '@ecommerce/api-client';
import { Order, CreateOrderRequest } from '@ecommerce/shared-types';
import { ApiError } from '@ecommerce/api-client';

interface UseOrdersState {
  orders: Order[];
  currentOrder: Order | null;
  loading: boolean;
  error: ApiError | null;
}

export function useOrders() {
  const { state: userState } = useUserContext();
  const [state, setState] = useState<UseOrdersState>({
    orders: [],
    currentOrder: null,
    loading: false,
    error: null,
  });

  // Fetch all orders for current user
  const fetchOrders = useCallback(async () => {
    if (!userState.user) {
      setState((prev) => ({
        ...prev,
        error: { message: 'User not authenticated', status: 401 },
      }));
      return;
    }

    setState((prev) => ({ ...prev, loading: true, error: null }));

    try {
      const response = await orderApi.getOrders(userState.user.id);
      setState({
        orders: response.data,
        currentOrder: null,
        loading: false,
        error: null,
      });
    } catch (error: any) {
      setState((prev) => ({
        ...prev,
        loading: false,
        error: error as ApiError,
      }));
    }
  }, [userState.user]);

  // Fetch single order
  const fetchOrder = useCallback(async (orderId: string) => {
    setState((prev) => ({ ...prev, loading: true, error: null }));

    try {
      const response = await orderApi.getOrder(orderId);
      setState((prev) => ({
        ...prev,
        currentOrder: response.data,
        loading: false,
        error: null,
      }));
      return response.data;
    } catch (error: any) {
      setState((prev) => ({
        ...prev,
        loading: false,
        error: error as ApiError,
      }));
      throw error;
    }
  }, []);

  // Create new order
  const createOrder = useCallback(async (request: CreateOrderRequest) => {
    if (!userState.user) {
      setState((prev) => ({
        ...prev,
        error: { message: 'User not authenticated', status: 401 },
      }));
      return;
    }

    setState((prev) => ({ ...prev, loading: true, error: null }));

    try {
      const response = await orderApi.createOrder(request);
      setState((prev) => ({
        ...prev,
        currentOrder: response.data,
        loading: false,
        error: null,
      }));
      return response.data;
    } catch (error: any) {
      setState((prev) => ({
        ...prev,
        loading: false,
        error: error as ApiError,
      }));
      throw error;
    }
  }, [userState.user]);

  // Clear current order
  const clearCurrentOrder = useCallback(() => {
    setState((prev) => ({
      ...prev,
      currentOrder: null,
    }));
  }, []);

  return {
    orders: state.orders,
    currentOrder: state.currentOrder,
    loading: state.loading,
    error: state.error,
    fetchOrders,
    fetchOrder,
    createOrder,
    clearCurrentOrder,
  };
}
