import { waitFor } from '@testing-library/react';

/**
 * Helper utilities for testing
 */

/**
 * Wait for an element to be removed from the document
 */
export const waitForElementToBeRemoved = async (
  callback: () => HTMLElement | null,
  options = { timeout: 3000 }
) => {
  await waitFor(() => {
    const element = callback();
    if (element) {
      throw new Error('Element is still in the document');
    }
  }, options);
};

/**
 * Mock fetch response helper
 */
export const mockFetchResponse = (data: any, status = 200) => {
  return Promise.resolve({
    ok: status >= 200 && status < 300,
    status,
    json: async () => data,
    text: async () => JSON.stringify(data),
  } as Response);
};

/**
 * Mock fetch error helper
 */
export const mockFetchError = (message: string, status = 500) => {
  return Promise.reject({
    message,
    status,
  });
};

/**
 * Create a spy on console methods to suppress expected errors in tests
 */
export const suppressConsoleError = () => {
  const originalError = console.error;
  beforeAll(() => {
    console.error = jest.fn();
  });
  afterAll(() => {
    console.error = originalError;
  });
};

/**
 * Create a spy on console methods to suppress expected warnings in tests
 */
export const suppressConsoleWarn = () => {
  const originalWarn = console.warn;
  beforeAll(() => {
    console.warn = jest.fn();
  });
  afterAll(() => {
    console.warn = originalWarn;
  });
};

/**
 * Delay helper for testing async behavior
 */
export const delay = (ms: number) =>
  new Promise((resolve) => setTimeout(resolve, ms));

/**
 * Create a mock implementation of localStorage
 */
export const createMockLocalStorage = () => {
  let store: Record<string, string> = {};

  return {
    getItem: (key: string) => store[key] || null,
    setItem: (key: string, value: string) => {
      store[key] = value.toString();
    },
    removeItem: (key: string) => {
      delete store[key];
    },
    clear: () => {
      store = {};
    },
    get length() {
      return Object.keys(store).length;
    },
    key: (index: number) => {
      const keys = Object.keys(store);
      return keys[index] || null;
    },
  };
};
