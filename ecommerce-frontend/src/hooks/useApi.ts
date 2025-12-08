import { useState, useCallback, useRef, useEffect } from 'react';
import { ApiError } from '@ecommerce/api-client';

interface UseApiState<T> {
  data: T | null;
  loading: boolean;
  error: ApiError | null;
}

interface UseApiOptions {
  cacheTime?: number; // Cache duration in milliseconds
  onSuccess?: (data: any) => void;
  onError?: (error: ApiError) => void;
}

interface CacheEntry<T> {
  data: T;
  timestamp: number;
}

// Global cache for API responses
const cache = new Map<string, CacheEntry<any>>();

export function useApi<T>(
  apiFunction: (...args: any[]) => Promise<{ data: T }>,
  options: UseApiOptions = {}
) {
  const { cacheTime = 5 * 60 * 1000, onSuccess, onError } = options; // Default 5 minutes cache

  const [state, setState] = useState<UseApiState<T>>({
    data: null,
    loading: false,
    error: null,
  });

  const abortControllerRef = useRef<AbortController | null>(null);

  // Generate cache key from function and arguments
  const getCacheKey = useCallback((args: any[]) => {
    return `${apiFunction.name}-${JSON.stringify(args)}`;
  }, [apiFunction]);

  // Check if cached data is still valid
  const getCachedData = useCallback((key: string): T | null => {
    const cached = cache.get(key);
    if (cached && Date.now() - cached.timestamp < cacheTime) {
      return cached.data;
    }
    return null;
  }, [cacheTime]);

  // Execute API call
  const execute = useCallback(async (...args: any[]) => {
    const cacheKey = getCacheKey(args);
    
    // Check cache first
    const cachedData = getCachedData(cacheKey);
    if (cachedData) {
      setState({
        data: cachedData,
        loading: false,
        error: null,
      });
      onSuccess?.(cachedData);
      return cachedData;
    }

    // Cancel previous request if exists
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
    }

    // Create new abort controller
    abortControllerRef.current = new AbortController();

    setState((prev) => ({
      ...prev,
      loading: true,
      error: null,
    }));

    try {
      const response = await apiFunction(...args);
      const data = response.data;

      // Cache the response
      cache.set(cacheKey, {
        data,
        timestamp: Date.now(),
      });

      setState({
        data,
        loading: false,
        error: null,
      });

      onSuccess?.(data);
      return data;
    } catch (error) {
      const apiError = error as ApiError;
      
      setState({
        data: null,
        loading: false,
        error: apiError,
      });

      onError?.(apiError);
      throw apiError;
    }
  }, [apiFunction, getCacheKey, getCachedData, onSuccess, onError]);

  // Reset state
  const reset = useCallback(() => {
    setState({
      data: null,
      loading: false,
      error: null,
    });
  }, []);

  // Clear cache for this API call
  const clearCache = useCallback((...args: any[]) => {
    const cacheKey = getCacheKey(args);
    cache.delete(cacheKey);
  }, [getCacheKey]);

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      if (abortControllerRef.current) {
        abortControllerRef.current.abort();
      }
    };
  }, []);

  return {
    ...state,
    execute,
    reset,
    clearCache,
  };
}
