import { renderHook, act } from '@testing-library/react';
import { ReactNode } from 'react';
import * as fc from 'fast-check';
import { useCart } from '../hooks/useCart';
import { CartProvider } from '../context/CartContext';
import { UserProvider } from '../context/UserContext';
import { cartApi } from '@ecommerce/api-client';
import { Cart, AddToCartRequest, UpdateCartItemRequest } from '@ecommerce/shared-types';

// **Feature: ecommerce-microservices-platform, Property 24: Cart management functionality**
// **Validates: Requirements 6.2**

// Mock the cart API
jest.mock('@ecommerce/api-client', () => ({
  cartApi: {
    getCart: jest.fn(),
    addToCart: jest.fn(),
    updateCartItem: jest.fn(),
    removeFromCart: jest.fn(),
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

// Wrapper component for hooks
const wrapper = ({ children }: { children: ReactNode }) => (
  <UserProvider>
    <CartProvider>{children}</CartProvider>
  </UserProvider>
);

// Custom arbitraries for fast-check
const cartItemArbitrary = fc.record({
  id: fc.uuid(),
  productId: fc.uuid(),
  quantity: fc.integer({ min: 1, max: 10 }),
  addedAt: fc.date().map((d) => d.toISOString()),
});

const cartArbitrary = fc.record({
  id: fc.uuid(),
  customerId: fc.uuid(),
  items: fc.array(cartItemArbitrary, { minLength: 0, maxLength: 5 }),
  createdAt: fc.date().map((d) => d.toISOString()),
  updatedAt: fc.date().map((d) => d.toISOString()),
});

const addToCartRequestArbitrary = fc.record({
  productId: fc.uuid(),
  quantity: fc.integer({ min: 1, max: 10 }),
});

const updateCartItemRequestArbitrary = fc.record({
  quantity: fc.integer({ min: 1, max: 10 }),
});

describe('Cart Management Functionality Property Tests', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorageMock.clear();
    // Set up a mock user
    localStorageMock.setItem(
      'user',
      JSON.stringify({ id: 'test-user-id', name: 'Test User', email: 'test@example.com' })
    );
  });

  test('Property 24.1: Adding an item to cart should result in cart containing that item', async () => {
    await fc.assert(
      fc.asyncProperty(cartArbitrary, addToCartRequestArbitrary, async (initialCart, addRequest) => {
        // Mock API responses
        const updatedCart: Cart = {
          ...initialCart,
          items: [
            ...initialCart.items,
            {
              id: 'new-item-id',
              productId: addRequest.productId,
              quantity: addRequest.quantity,
              addedAt: new Date().toISOString(),
            },
          ],
          updatedAt: new Date().toISOString(),
        };

        (cartApi.getCart as jest.Mock).mockResolvedValue({ data: initialCart });
        (cartApi.addToCart as jest.Mock).mockResolvedValue({ data: updatedCart });

        const { result } = renderHook(() => useCart(), { wrapper });

        // Fetch initial cart
        await act(async () => {
          await result.current.fetchCart();
        });

        // Add item to cart
        await act(async () => {
          await result.current.addToCart(addRequest);
        });

        // Verify the cart contains the added item
        expect(result.current.cart).not.toBeNull();
        expect(result.current.cart?.items).toHaveLength(initialCart.items.length + 1);
        
        const addedItem = result.current.cart?.items.find(
          (item) => item.productId === addRequest.productId
        );
        expect(addedItem).toBeDefined();
        expect(addedItem?.quantity).toBe(addRequest.quantity);
      }),
      { numRuns: 100 }
    );
  });

  test('Property 24.2: Updating cart item quantity should modify the cart state correctly', async () => {
    await fc.assert(
      fc.asyncProperty(
        cartArbitrary.filter((cart) => cart.items.length > 0),
        updateCartItemRequestArbitrary,
        async (initialCart, updateRequest) => {
          // Pick a random item to update
          const itemToUpdate = initialCart.items[0];
          
          const updatedCart: Cart = {
            ...initialCart,
            items: initialCart.items.map((item) =>
              item.id === itemToUpdate.id
                ? { ...item, quantity: updateRequest.quantity }
                : item
            ),
            updatedAt: new Date().toISOString(),
          };

          (cartApi.getCart as jest.Mock).mockResolvedValue({ data: initialCart });
          (cartApi.updateCartItem as jest.Mock).mockResolvedValue({ data: updatedCart });

          const { result } = renderHook(() => useCart(), { wrapper });

          // Fetch initial cart
          await act(async () => {
            await result.current.fetchCart();
          });

          // Update cart item
          await act(async () => {
            await result.current.updateCartItem(itemToUpdate.id, updateRequest);
          });

          // Verify the cart item was updated
          expect(result.current.cart).not.toBeNull();
          const updatedItem = result.current.cart?.items.find(
            (item) => item.id === itemToUpdate.id
          );
          expect(updatedItem).toBeDefined();
          expect(updatedItem?.quantity).toBe(updateRequest.quantity);
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 24.3: Removing an item from cart should result in cart not containing that item', async () => {
    await fc.assert(
      fc.asyncProperty(
        cartArbitrary.filter((cart) => cart.items.length > 0),
        async (initialCart) => {
          // Pick a random item to remove
          const itemToRemove = initialCart.items[0];
          
          const updatedCart: Cart = {
            ...initialCart,
            items: initialCart.items.filter((item) => item.id !== itemToRemove.id),
            updatedAt: new Date().toISOString(),
          };

          (cartApi.getCart as jest.Mock).mockResolvedValue({ data: initialCart });
          (cartApi.removeFromCart as jest.Mock).mockResolvedValue({ data: updatedCart });

          const { result } = renderHook(() => useCart(), { wrapper });

          // Fetch initial cart
          await act(async () => {
            await result.current.fetchCart();
          });

          // Remove item from cart
          await act(async () => {
            await result.current.removeFromCart(itemToRemove.id);
          });

          // Verify the item was removed
          expect(result.current.cart).not.toBeNull();
          expect(result.current.cart?.items).toHaveLength(initialCart.items.length - 1);
          
          const removedItem = result.current.cart?.items.find(
            (item) => item.id === itemToRemove.id
          );
          expect(removedItem).toBeUndefined();
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 24.4: Cart item count should equal sum of all item quantities', async () => {
    await fc.assert(
      fc.asyncProperty(cartArbitrary, async (cart) => {
        (cartApi.getCart as jest.Mock).mockResolvedValue({ data: cart });

        const { result } = renderHook(() => useCart(), { wrapper });

        // Fetch cart
        await act(async () => {
          await result.current.fetchCart();
        });

        // Calculate expected count
        const expectedCount = cart.items.reduce((total, item) => total + item.quantity, 0);

        // Verify cart item count
        expect(result.current.getCartItemCount()).toBe(expectedCount);
      }),
      { numRuns: 100 }
    );
  });

  test('Property 24.5: Clearing cart should result in empty items array', async () => {
    await fc.assert(
      fc.asyncProperty(cartArbitrary, async (initialCart) => {
        (cartApi.getCart as jest.Mock).mockResolvedValue({ data: initialCart });

        const { result } = renderHook(() => useCart(), { wrapper });

        // Fetch initial cart
        await act(async () => {
          await result.current.fetchCart();
        });

        // Clear cart
        act(() => {
          result.current.clearCart();
        });

        // Verify cart is cleared
        expect(result.current.cart).not.toBeNull();
        expect(result.current.cart?.items).toHaveLength(0);
      }),
      { numRuns: 100 }
    );
  });
});
