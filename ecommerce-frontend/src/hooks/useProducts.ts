import { useCallback, useMemo } from 'react';
import { useProductsContext } from '../context/ProductsContext';
import { productApi } from '@ecommerce/api-client';
import { Product } from '@ecommerce/shared-types';

export function useProducts() {
  const { state, dispatch } = useProductsContext();

  // Fetch all products
  const fetchProducts = useCallback(async (params?: { page?: number; pageSize?: number }) => {
    dispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await productApi.getProducts(params);
      dispatch({ type: 'SET_PRODUCTS', payload: response.data.data });
    } catch (error: any) {
      dispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to fetch products' });
    }
  }, [dispatch]);

  // Fetch single product
  const fetchProduct = useCallback(async (id: string) => {
    dispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await productApi.getProduct(id);
      dispatch({ type: 'SET_PRODUCT', payload: response.data });
      return response.data;
    } catch (error: any) {
      dispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to fetch product' });
      throw error;
    }
  }, [dispatch]);

  // Search products
  const searchProducts = useCallback(async (query: string) => {
    dispatch({ type: 'SET_SEARCH_QUERY', payload: query });
    dispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await productApi.searchProducts(query);
      dispatch({ type: 'SET_PRODUCTS', payload: response.data });
    } catch (error: any) {
      dispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to search products' });
    }
  }, [dispatch]);

  // Fetch products by category
  const fetchProductsByCategory = useCallback(async (categoryId: string) => {
    dispatch({ type: 'SET_SELECTED_CATEGORY', payload: categoryId });
    dispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await productApi.getProductsByCategory(categoryId);
      dispatch({ type: 'SET_PRODUCTS', payload: response.data });
    } catch (error: any) {
      dispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to fetch products by category' });
    }
  }, [dispatch]);

  // Fetch categories
  const fetchCategories = useCallback(async () => {
    dispatch({ type: 'SET_LOADING', payload: true });

    try {
      const response = await productApi.getCategories();
      dispatch({ type: 'SET_CATEGORIES', payload: response.data });
    } catch (error: any) {
      dispatch({ type: 'SET_ERROR', payload: error.message || 'Failed to fetch categories' });
    }
  }, [dispatch]);

  // Clear selected category
  const clearCategory = useCallback(() => {
    dispatch({ type: 'SET_SELECTED_CATEGORY', payload: null });
  }, [dispatch]);

  // Clear search query
  const clearSearch = useCallback(() => {
    dispatch({ type: 'SET_SEARCH_QUERY', payload: '' });
  }, [dispatch]);

  // Get product by ID from normalized state
  const getProductById = useCallback((id: string): Product | undefined => {
    return state.products.byId[id];
  }, [state.products.byId]);

  // Get all products as array
  const products = useMemo(() => {
    return state.products.allIds.map((id) => state.products.byId[id]);
  }, [state.products]);

  return {
    products,
    categories: state.categories,
    selectedCategory: state.selectedCategory,
    searchQuery: state.searchQuery,
    loading: state.loading,
    error: state.error,
    fetchProducts,
    fetchProduct,
    searchProducts,
    fetchProductsByCategory,
    fetchCategories,
    clearCategory,
    clearSearch,
    getProductById,
  };
}
