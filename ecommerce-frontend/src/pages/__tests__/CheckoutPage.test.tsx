import React from 'react';
import { render, screen, fireEvent, waitFor } from '../../test-utils';
import '@testing-library/jest-dom';
import CheckoutPage from '../CheckoutPage';
import * as paymentApi from '../../../packages/api-client/src/services/paymentApi';
import * as orderApi from '../../../packages/api-client/src/services/orderApi';
import * as useCartHook from '../../hooks/useCart';
import * as useProductsHook from '../../hooks/useProducts';

// Mock the APIs
jest.mock('../../../packages/api-client/src/services/paymentApi', () => ({
  processPayment: jest.fn(),
}));

jest.mock('../../../packages/api-client/src/services/orderApi', () => ({
  createOrder: jest.fn(),
}));

// Mock the hooks
jest.mock('../../hooks/useCart');
jest.mock('../../hooks/useProducts');

describe('CheckoutPage Component', () => {
  const mockCart = {
    id: 'cart-1',
    customerId: 'customer-1',
    items: [
      {
        id: 'item-1',
        productId: 'product-1',
        quantity: 2,
        addedAt: new Date(),
      },
    ],
    createdAt: new Date(),
    updatedAt: new Date(),
  };

  const mockProduct = {
    id: 'product-1',
    name: 'Test Product',
    description: 'Test Description',
    price: 29.99,
    categoryId: 'category-1',
    createdAt: new Date(),
    updatedAt: new Date(),
  };

  beforeEach(() => {
    jest.clearAllMocks();
    
    // Mock useCart hook
    (useCartHook.useCart as jest.Mock).mockReturnValue({
      cart: mockCart,
      loading: false,
      error: null,
      fetchCart: jest.fn(),
      addToCart: jest.fn(),
      updateCartItem: jest.fn(),
      removeFromCart: jest.fn(),
      clearCart: jest.fn(),
    });

    // Mock useProducts hook
    (useProductsHook.useProducts as jest.Mock).mockReturnValue({
      products: [mockProduct],
      loading: false,
      error: null,
      fetchProducts: jest.fn(),
      getProductById: jest.fn(() => mockProduct),
    });

    // Set default mock implementations for APIs
    (paymentApi.processPayment as jest.Mock).mockResolvedValue({
      data: { id: 'payment-1', status: 'success' }
    });

    (orderApi.createOrder as jest.Mock).mockResolvedValue({
      data: { id: 'order-1', customerId: 'customer-1', items: [], totalAmount: 59.98, status: 'pending' }
    });
  });

  describe('Form Rendering', () => {
    it('renders checkout form fields', () => {
      render(<CheckoutPage />);
      
      expect(screen.getByLabelText(/first name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/address/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /place order/i })).toBeInTheDocument();
    });

    it('displays cart summary', () => {
      render(<CheckoutPage />);
      expect(screen.getByText(/order summary/i)).toBeInTheDocument();
    });
  });

  describe('Form Validation', () => {
    it('shows error when name is empty', async () => {
      render(<CheckoutPage />);
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      await waitFor(() => {
        expect(screen.getByText(/first name is required/i)).toBeInTheDocument();
      });
    });

    it('shows error when email is invalid', async () => {
      render(<CheckoutPage />);
      
      const emailInput = screen.getByLabelText(/email/i);
      fireEvent.change(emailInput, { target: { value: 'invalid-email' } });
      fireEvent.blur(emailInput);
      
      await waitFor(() => {
        expect(screen.getByText(/valid email/i)).toBeInTheDocument();
      });
    });

    it('shows error when address is empty', async () => {
      render(<CheckoutPage />);
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      await waitFor(() => {
        expect(screen.getByText(/address is required/i)).toBeInTheDocument();
      });
    });

    it('clears errors when valid input is provided', async () => {
      render(<CheckoutPage />);
      
      const nameInput = screen.getByLabelText(/first name/i);
      const submitButton = screen.getByRole('button', { name: /place order/i });
      
      // Trigger error
      fireEvent.click(submitButton);
      await waitFor(() => {
        expect(screen.getByText(/first name is required/i)).toBeInTheDocument();
      });
      
      // Fix error
      fireEvent.change(nameInput, { target: { value: 'John' } });
      
      await waitFor(() => {
        expect(screen.queryByText(/first name is required/i)).not.toBeInTheDocument();
      });
    });
  });

  describe('Form Submission', () => {
    it('submits form with valid data', async () => {
      (paymentApi.processPayment as jest.Mock).mockResolvedValue({
        data: { id: 'payment-1', status: 'success' }
      });
      
      render(<CheckoutPage />);
      
      fireEvent.change(screen.getByLabelText(/name/i), { 
        target: { value: 'John Doe' } 
      });
      fireEvent.change(screen.getByLabelText(/email/i), { 
        target: { value: 'john@example.com' } 
      });
      fireEvent.change(screen.getByLabelText(/address/i), { 
        target: { value: '123 Main St' } 
      });
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      await waitFor(() => {
        expect(paymentApi.processPayment).toHaveBeenCalled();
      });
    });

    it('shows loading state during submission', async () => {
      (paymentApi.processPayment as jest.Mock).mockImplementation(
        () => new Promise(resolve => setTimeout(resolve, 100))
      );
      
      render(<CheckoutPage />);
      
      fireEvent.change(screen.getByLabelText(/name/i), { 
        target: { value: 'John Doe' } 
      });
      fireEvent.change(screen.getByLabelText(/email/i), { 
        target: { value: 'john@example.com' } 
      });
      fireEvent.change(screen.getByLabelText(/address/i), { 
        target: { value: '123 Main St' } 
      });
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      expect(screen.getByRole('button', { name: /processing/i })).toBeDisabled();
    });
  });

  describe('Error States', () => {
    it('displays error message when payment fails', async () => {
      (paymentApi.processPayment as jest.Mock).mockRejectedValue({
        message: 'Payment failed'
      });
      
      render(<CheckoutPage />);
      
      fireEvent.change(screen.getByLabelText(/name/i), { 
        target: { value: 'John Doe' } 
      });
      fireEvent.change(screen.getByLabelText(/email/i), { 
        target: { value: 'john@example.com' } 
      });
      fireEvent.change(screen.getByLabelText(/address/i), { 
        target: { value: '123 Main St' } 
      });
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      await waitFor(() => {
        expect(screen.getByText(/payment failed/i)).toBeInTheDocument();
      });
    });

    it('allows retry after error', async () => {
      (paymentApi.processPayment as jest.Mock)
        .mockRejectedValueOnce({ message: 'Payment failed' })
        .mockResolvedValueOnce({ data: { id: 'payment-1', status: 'success' } });
      
      render(<CheckoutPage />);
      
      fireEvent.change(screen.getByLabelText(/first name/i), { 
        target: { value: 'John' } 
      });
      fireEvent.change(screen.getByLabelText(/last name/i), { 
        target: { value: 'Doe' } 
      });
      fireEvent.change(screen.getByLabelText(/email/i), { 
        target: { value: 'john@example.com' } 
      });
      fireEvent.change(screen.getByLabelText(/address/i), { 
        target: { value: '123 Main St' } 
      });
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      
      // First attempt fails
      fireEvent.click(submitButton);
      await waitFor(() => {
        expect(screen.getByText(/payment failed/i)).toBeInTheDocument();
      });
      
      // Retry succeeds
      fireEvent.click(submitButton);
      await waitFor(() => {
        expect(paymentApi.processPayment).toHaveBeenCalledTimes(2);
      });
    });
  });

  describe('Accessibility', () => {
    it('has proper form labels', () => {
      render(<CheckoutPage />);
      
      expect(screen.getByLabelText(/first name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/address/i)).toBeInTheDocument();
    });

    it('associates error messages with inputs', async () => {
      render(<CheckoutPage />);
      
      const submitButton = screen.getByRole('button', { name: /place order/i });
      fireEvent.click(submitButton);
      
      await waitFor(() => {
        const nameInput = screen.getByLabelText(/first name/i);
        expect(nameInput).toHaveAttribute('aria-invalid', 'true');
      });
    });
  });
});
