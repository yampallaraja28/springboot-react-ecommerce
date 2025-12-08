/**
 * Test data factories for creating mock objects in unit tests
 * These provide sensible defaults while allowing customization
 */

export const createMockProduct = (overrides = {}) => ({
  id: '1',
  name: 'Test Product',
  description: 'Test product description',
  price: 99.99,
  categoryId: 'cat-1',
  imageUrl: 'https://example.com/image.jpg',
  createdAt: new Date('2024-01-01'),
  updatedAt: new Date('2024-01-01'),
  ...overrides,
});

export const createMockCartItem = (overrides = {}) => ({
  id: '1',
  productId: 'prod-1',
  quantity: 1,
  addedAt: new Date('2024-01-01'),
  ...overrides,
});

export const createMockCart = (overrides = {}) => ({
  id: 'cart-1',
  customerId: 'customer-1',
  items: [],
  createdAt: new Date('2024-01-01'),
  updatedAt: new Date('2024-01-01'),
  ...overrides,
});

export const createMockOrderItem = (overrides = {}) => ({
  id: '1',
  productId: 'prod-1',
  quantity: 1,
  unitPrice: 99.99,
  ...overrides,
});

export const createMockOrder = (overrides = {}) => ({
  id: 'order-1',
  customerId: 'customer-1',
  items: [createMockOrderItem()],
  totalAmount: 99.99,
  status: 'pending' as const,
  createdAt: new Date('2024-01-01'),
  updatedAt: new Date('2024-01-01'),
  ...overrides,
});

export const createMockApiError = (overrides = {}) => ({
  message: 'An error occurred',
  status: 500,
  code: 'INTERNAL_ERROR',
  ...overrides,
});
