import { useCallback } from 'react';
import { useCartContext } from '../context/CartContext';
import { useUserContext } from '../context/UserContext';
import { cartApi } from '@ecommerce/api-client';
import { AddToCartRequest, UpdateCartItemRequest } from '@ecommerce/shared-types';

export function useCart() {
  const { state: cartState, dispatch: cartDispatch } = useCartContext();
  const { state: userState } = useUserContext();

  // Fetch cart for current user
  const fetchCart = useCallback(async () => {
    if (!userState.user) {
      cartDispatch({ type: 'SET_ERROR', payload: 'User not authenticated' });
      return;
    }

    cartDispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await cartApi.getCart(userState.user.id);
      cartDispatch({ type: 'SET_CART', payload: response.data });
    } catch (error: any) {
      cartDispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to fetch cart' });
    }
  }, [userState.user, cartDispatch]);

  // Add item to cart
  const addToCart = useCallback(async (request: AddToCartRequest) => {
    if (!userState.user) {
      cartDispatch({ type: 'SET_ERROR', payload: 'User not authenticated' });
      return;
    }

    cartDispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await cartApi.addToCart(userState.user.id, request);
      cartDispatch({ type: 'SET_CART', payload: response.data });
    } catch (error: any) {
      cartDispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to add item to cart' });
      throw error;
    }
  }, [userState.user, cartDispatch]);

  // Update cart item quantity
  const updateCartItem = useCallback(async (itemId: string, request: UpdateCartItemRequest) => {
    if (!userState.user) {
      cartDispatch({ type: 'SET_ERROR', payload: 'User not authenticated' });
      return;
    }

    cartDispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await cartApi.updateCartItem(userState.user.id, itemId, request);
      cartDispatch({ type: 'SET_CART', payload: response.data });
    } catch (error: any) {
      cartDispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to update cart item' });
      throw error;
    }
  }, [userState.user, cartDispatch]);

  // Remove item from cart
  const removeFromCart = useCallback(async (itemId: string) => {
    if (!userState.user) {
      cartDispatch({ type: 'SET_ERROR', payload: 'User not authenticated' });
      return;
    }

    cartDispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await cartApi.removeFromCart(userState.user.id, itemId);
      cartDispatch({ type: 'SET_CART', payload: response.data });
    } catch (error: any) {
      cartDispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to remove item from cart' });
      throw error;
    }
  }, [userState.user, cartDispatch]);

  // Clear cart
  const clearCart = useCallback(() => {
    cartDispatch({ type: 'CLEAR_CART' });
  }, [cartDispatch]);

  // Get cart item count
  const getCartItemCount = useCallback(() => {
    if (!cartState.cart) return 0;
    return cartState.cart.items.reduce((total, item) => total + item.quantity, 0);
  }, [cartState.cart]);

  return {
    cart: cartState.cart,
    loading: cartState.loading,
    error: cartState.error,
    fetchCart,
    addToCart,
    updateCartItem,
    removeFromCart,
    clearCart,
    getCartItemCount,
  };
}
