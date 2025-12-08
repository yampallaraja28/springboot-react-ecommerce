import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ProductCard } from '../ProductCard';

const mockProduct = {
  id: '1',
  name: 'Test Product',
  description: 'A great test product',
  price: 99.99,
  categoryId: 'cat-1',
  imageUrl: 'https://example.com/image.jpg',
  createdAt: new Date('2024-01-01'),
  updatedAt: new Date('2024-01-01'),
};

describe('ProductCard Component', () => {
  describe('Rendering', () => {
    it('renders product name', () => {
      render(<ProductCard product={mockProduct} />);
      expect(screen.getByText('Test Product')).toBeInTheDocument();
    });

    it('renders product price formatted correctly', () => {
      render(<ProductCard product={mockProduct} />);
      expect(screen.getByText('$99.99')).toBeInTheDocument();
    });

    it('renders product image with correct alt text', () => {
      render(<ProductCard product={mockProduct} />);
      const image = screen.getByAltText('Test Product');
      expect(image).toBeInTheDocument();
      expect(image).toHaveAttribute('src', mockProduct.imageUrl);
    });

    it('renders fallback image when imageUrl is not provided', () => {
      const productWithoutImage = { ...mockProduct, imageUrl: undefined };
      render(<ProductCard product={productWithoutImage} />);
      const image = screen.getByAltText('Test Product');
      expect(image).toHaveAttribute('src', expect.stringContaining('placeholder'));
    });
  });

  describe('User Interactions', () => {
    it('calls onClick when card is clicked', () => {
      const handleClick = jest.fn();
      render(<ProductCard product={mockProduct} onClick={handleClick} />);
      
      fireEvent.click(screen.getByText('Test Product'));
      expect(handleClick).toHaveBeenCalledWith(mockProduct);
    });

    it('calls onAddToCart when add to cart button is clicked', () => {
      const handleAddToCart = jest.fn();
      render(<ProductCard product={mockProduct} onAddToCart={handleAddToCart} />);
      
      const addButton = screen.getByRole('button', { name: /add to cart/i });
      fireEvent.click(addButton);
      
      expect(handleAddToCart).toHaveBeenCalledWith(mockProduct);
    });

    it('does not propagate click to card when add to cart is clicked', () => {
      const handleClick = jest.fn();
      const handleAddToCart = jest.fn();
      render(
        <ProductCard 
          product={mockProduct} 
          onClick={handleClick}
          onAddToCart={handleAddToCart}
        />
      );
      
      const addButton = screen.getByRole('button', { name: /add to cart/i });
      fireEvent.click(addButton);
      
      expect(handleAddToCart).toHaveBeenCalled();
      expect(handleClick).not.toHaveBeenCalled();
    });
  });

  describe('Responsive Design', () => {
    it('applies responsive classes', () => {
      const { container } = render(<ProductCard product={mockProduct} />);
      const card = container.firstChild as HTMLElement;
      expect(card.className).toMatch(/rounded/);
    });
  });

  describe('Accessibility', () => {
    it('has proper semantic structure', () => {
      render(<ProductCard product={mockProduct} />);
      expect(screen.getByRole('button', { name: /add to cart/i })).toBeInTheDocument();
    });

    it('provides meaningful alt text for images', () => {
      render(<ProductCard product={mockProduct} />);
      const image = screen.getByAltText('Test Product');
      expect(image).toBeInTheDocument();
    });
  });
});
