# Test Utilities

This directory contains comprehensive testing utilities for the e-commerce frontend application.

## Overview

The test utilities provide:
- Custom render functions with all necessary providers
- Property-based testing arbitraries using fast-check
- Mock data factories for unit tests
- Helper functions for common testing scenarios

## Usage

### Custom Render Function

Use the custom render function to automatically wrap components with all necessary providers:

```typescript
import { render, screen } from '../test-utils';
import MyComponent from './MyComponent';

test('renders component', () => {
  render(<MyComponent />);
  expect(screen.getByText('Hello')).toBeInTheDocument();
});
```

### Property-Based Testing

Use arbitraries for property-based testing with fast-check:

```typescript
import * as fc from 'fast-check';
import { productArbitrary } from '../test-utils/arbitraries';

test('property: product price is always positive', () => {
  fc.assert(
    fc.property(productArbitrary, (product) => {
      expect(product.price).toBeGreaterThan(0);
    }),
    { numRuns: 100 }
  );
});
```

### Mock Data Factories

Use factories to create mock data with sensible defaults:

```typescript
import { createMockProduct, createMockCart } from '../test-utils/factories';

test('adds product to cart', () => {
  const product = createMockProduct({ name: 'Custom Product' });
  const cart = createMockCart({ items: [] });
  // ... test logic
});
```

### Helper Functions

Use helper functions for common testing scenarios:

```typescript
import { mockFetchResponse, delay } from '../test-utils/helpers';

test('fetches data successfully', async () => {
  global.fetch = jest.fn().mockImplementation(() =>
    mockFetchResponse({ data: 'test' })
  );
  // ... test logic
});
```

## Files

- `index.tsx` - Custom render function with providers
- `arbitraries.ts` - fast-check arbitraries for property-based testing
- `factories.ts` - Mock data factories for unit tests
- `helpers.ts` - Helper utilities for common testing scenarios
- `README.md` - This file

## Best Practices

1. Always use the custom render function from test-utils instead of @testing-library/react
2. Use property-based testing for universal properties (e.g., "all products have positive prices")
3. Use unit tests with factories for specific scenarios and edge cases
4. Run property-based tests with at least 100 iterations
5. Keep test data realistic and representative of production data
