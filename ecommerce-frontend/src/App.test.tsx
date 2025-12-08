import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import App from './App';

test('renders app without crashing', async () => {
  render(<App />);
  // Wait for lazy-loaded components to resolve
  const headerElement = await screen.findByText(/E-commerce/i);
  expect(headerElement).toBeInTheDocument();
});
