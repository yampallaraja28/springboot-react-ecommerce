import { renderHook, act } from '@testing-library/react';
import { ReactNode } from 'react';
import * as fc from 'fast-check';
import { useCart } from '../hooks/useCart';
import { useProducts } from '../hooks/useProducts';
import { useOrders } from '../hooks/useOrders';
import { CartProvider } from '../context/CartContext';
import { ProductsProvider } from '../context/ProductsContext';
import { UserProvider } from '../context/UserContext';
import { cartApi, productApi, orderApi } from '@ecommerce/api-client';
import { ApiError } from '@ecommerce/api-client';

// **Feature: ecommerce-microservices-platform, Property 26: API error handling consistency**
// **Validates: Requirements 6.5**

// Mock the APIs
jest.mock('@ecommerce/api-client', () => ({
  cartApi: {
    getCart: jest.fn(),
    addToCart: jest.fn(),
    updateCartItem: jest.fn(),
    removeFromCart: jest.fn(),
  },
  productApi: {
    getProducts: jest.fn(),
    getProduct: jest.fn(),
    searchProducts: jest.fn(),
    getProductsByCategory: jest.fn(),
    getCategories: jest.fn(),
  },
  orderApi: {
    getOrders: jest.fn(),
    getOrder: jest.fn(),
    createOrder: jest.fn(),
  },
}));

// Mock localStorage
const localStorageMock = (() => {
  let store: Record<string, string> = {};
  return {
    getItem: (key: string) => store[key] || null,
    setItem: (key: string, value: string) => {
      store[key] = value;
    },
    removeItem: (key: string) => {
      delete store[key];
    },
    clear: () => {
      store = {};
    },
  };
})();

Object.defineProperty(window, 'localStorage', {
  value: localStorageMock,
});

// Wrapper components for hooks
const cartWrapper = ({ children }: { children: ReactNode }) => (
  <UserProvider>
    <CartProvider>{children}</CartProvider>
  </UserProvider>
);

const productsWrapper = ({ children }: { children: ReactNode }) => (
  <ProductsProvider>{children}</ProductsProvider>
);

const ordersWrapper = ({ children }: { children: ReactNode }) => (
  <UserProvider>{children}</UserProvider>
);

// Custom arbitraries for API errors
const apiErrorArbitrary = fc.record({
  message: fc.string({ minLength: 1, maxLength: 100 }),
  status: fc.integer({ min: 400, max: 599 }),
  errors: fc.option(
    fc.dictionary(
      fc.string({ minLength: 1, maxLength: 20 }),
      fc.array(fc.string({ minLength: 1, maxLength: 50 }), { minLength: 1, maxLength: 3 })
    ),
    { nil: undefined }
  ),
});

describe('API Error Handling Consistency Property Tests', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorageMock.clear();
    // Set up a mock user
    localStorageMock.setItem(
      'user',
      JSON.stringify({ id: 'test-user-id', name: 'Test User', email: 'test@example.com' })
    );
  });

  test('Property 26.1: Cart API errors should set error state and maintain stable UI state', async () => {
    await fc.assert(
      fc.asyncProperty(apiErrorArbitrary, async (apiError) => {
        // Mock API to reject with error
        (cartApi.getCart as jest.Mock).mockRejectedValue(apiError);

        const { result } = renderHook(() => useCart(), { wrapper: cartWrapper });

        // Attempt to fetch cart
        await act(async () => {
          try {
            await result.current.fetchCart();
          } catch (error) {
            // Expected to throw
          }
        });

        // Verify error state is set
        expect(result.current.error).toBe(apiError.message || 'Failed to fetch cart');
        expect(result.current.loading).toBe(false);
        // Cart should remain null or unchanged
        expect(result.current.cart).toBeNull();
      }),
      { numRuns: 100 }
    );
  });

  test('Property 26.2: Product API errors should set error state and maintain stable UI state', async () => {
    await fc.assert(
      fc.asyncProperty(apiErrorArbitrary, async (apiError) => {
        // Mock API to reject with error
        (productApi.getProducts as jest.Mock).mockRejectedValue(apiError);

        const { result } = renderHook(() => useProducts(), { wrapper: productsWrapper });

        // Attempt to fetch products
        await act(async () => {
          try {
            await result.current.fetchProducts();
          } catch (error) {
            // Expected to throw
          }
        });

        // Verify error state is set
        expect(result.current.error).toBe(apiError.message || 'Failed to fetch products');
        expect(result.current.loading).toBe(false);
        // Products should remain empty
        expect(result.current.products).toHaveLength(0);
      }),
      { numRuns: 100 }
    );
  });

  test('Property 26.3: Order API errors should set error state and maintain stable UI state', async () => {
    await fc.assert(
      fc.asyncProperty(apiErrorArbitrary, async (apiError) => {
        // Mock API to reject with error
        (orderApi.getOrders as jest.Mock).mockRejectedValue(apiError);

        const { result } = renderHook(() => useOrders(), { wrapper: ordersWrapper });

        // Attempt to fetch orders
        await act(async () => {
          try {
            await result.current.fetchOrders();
          } catch (error) {
            // Expected to throw
          }
        });

        // Verify error state is set
        expect(result.current.error).toBeDefined();
        expect(result.current.error?.message).toBeDefined();
        expect(result.current.loading).toBe(false);
        // Orders should remain empty
        expect(result.current.orders).toHaveLength(0);
      }),
      { numRuns: 100 }
    );
  });

  test('Property 26.4: Multiple consecutive API errors should not corrupt state', async () => {
    await fc.assert(
      fc.asyncProperty(
        fc.array(apiErrorArbitrary, { minLength: 2, maxLength: 5 }),
        async (apiErrors) => {
          const { result } = renderHook(() => useCart(), { wrapper: cartWrapper });

          // Make multiple failing API calls
          for (const apiError of apiErrors) {
            (cartApi.getCart as jest.Mock).mockRejectedValue(apiError);

            await act(async () => {
              try {
                await result.current.fetchCart();
              } catch (error) {
                // Expected to throw
              }
            });

            // After each error, state should be consistent
            expect(result.current.loading).toBe(false);
            expect(result.current.error).toBeDefined();
            expect(result.current.cart).toBeNull();
          }

          // Final state should reflect the last error
          const lastError = apiErrors[apiErrors.length - 1];
          expect(result.current.error).toBe(lastError.message || 'Failed to fetch cart');
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 26.5: API errors with different status codes should all be handled consistently', async () => {
    await fc.assert(
      fc.asyncProperty(
        fc.integer({ min: 400, max: 599 }),
        fc.string({ minLength: 1, maxLength: 100 }),
        async (statusCode, errorMessage) => {
          const apiError: ApiError = {
            message: errorMessage,
            status: statusCode,
          };

          (productApi.searchProducts as jest.Mock).mockRejectedValue(apiError);

          const { result } = renderHook(() => useProducts(), { wrapper: productsWrapper });

          // Attempt to search products
          await act(async () => {
            try {
              await result.current.searchProducts('test query');
            } catch (error) {
              // Expected to throw
            }
          });

          // Verify error is handled consistently regardless of status code
          expect(result.current.error).toBe(errorMessage || 'Failed to search products');
          expect(result.current.loading).toBe(false);
          expect(result.current.products).toHaveLength(0);
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 26.6: Successful API call after error should clear error state', async () => {
    await fc.assert(
      fc.asyncProperty(apiErrorArbitrary, async (apiError) => {
        const { result } = renderHook(() => useProducts(), { wrapper: productsWrapper });

        // First call fails
        (productApi.getCategories as jest.Mock).mockRejectedValue(apiError);

        await act(async () => {
          try {
            await result.current.fetchCategories();
          } catch (error) {
            // Expected to throw
          }
        });

        // Verify error state
        expect(result.current.error).toBeDefined();

        // Second call succeeds
        (productApi.getCategories as jest.Mock).mockResolvedValue({
          data: [{ id: '1', name: 'Category 1', description: 'Test', createdAt: new Date().toISOString() }],
        });

        await act(async () => {
          await result.current.fetchCategories();
        });

        // Verify error is cleared
        expect(result.current.error).toBeNull();
        expect(result.current.loading).toBe(false);
        expect(result.current.categories).toHaveLength(1);
      }),
      { numRuns: 100 }
    );
  });
});
