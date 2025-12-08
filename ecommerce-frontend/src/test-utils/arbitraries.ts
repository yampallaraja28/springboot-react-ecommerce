import * as fc from 'fast-check';

/**
 * Custom arbitraries for property-based testing with fast-check
 * These generators create random test data for our domain models
 */

// Product arbitrary
export const productArbitrary = fc.record({
  id: fc.uuid(),
  name: fc.string({ minLength: 1, maxLength: 100 }),
  description: fc.string({ minLength: 10, maxLength: 500 }),
  price: fc.double({ min: 0.01, max: 10000, noNaN: true }),
  categoryId: fc.uuid(),
  imageUrl: fc.option(fc.webUrl(), { nil: undefined }),
  createdAt: fc.date(),
  updatedAt: fc.date(),
});

// Cart item arbitrary
export const cartItemArbitrary = fc.record({
  id: fc.uuid(),
  productId: fc.uuid(),
  quantity: fc.integer({ min: 1, max: 100 }),
  addedAt: fc.date(),
});

// Cart arbitrary
export const cartArbitrary = fc.record({
  id: fc.uuid(),
  customerId: fc.uuid(),
  items: fc.array(cartItemArbitrary, { minLength: 0, maxLength: 20 }),
  createdAt: fc.date(),
  updatedAt: fc.date(),
});

// Order item arbitrary
export const orderItemArbitrary = fc.record({
  id: fc.uuid(),
  productId: fc.uuid(),
  quantity: fc.integer({ min: 1, max: 100 }),
  unitPrice: fc.double({ min: 0.01, max: 10000, noNaN: true }),
});

// Order status arbitrary
export const orderStatusArbitrary = fc.constantFrom(
  'pending',
  'paid',
  'failed',
  'cancelled'
);

// Order arbitrary
export const orderArbitrary = fc.record({
  id: fc.uuid(),
  customerId: fc.uuid(),
  items: fc.array(orderItemArbitrary, { minLength: 1, maxLength: 20 }),
  totalAmount: fc.double({ min: 0.01, max: 100000, noNaN: true }),
  status: orderStatusArbitrary,
  createdAt: fc.date(),
  updatedAt: fc.date(),
});

// API error arbitrary
export const apiErrorArbitrary = fc.record({
  message: fc.string({ minLength: 1, maxLength: 200 }),
  status: fc.integer({ min: 400, max: 599 }),
  code: fc.option(fc.string(), { nil: undefined }),
});

// Non-empty string arbitrary (useful for validation tests)
export const nonEmptyStringArbitrary = fc.string({ minLength: 1 });

// Positive integer arbitrary
export const positiveIntegerArbitrary = fc.integer({ min: 1 });

// Valid email arbitrary
export const emailArbitrary = fc.emailAddress();

// Valid price arbitrary (positive with 2 decimal places)
export const priceArbitrary = fc
  .double({ min: 0.01, max: 10000, noNaN: true })
  .map((n) => Math.round(n * 100) / 100);
