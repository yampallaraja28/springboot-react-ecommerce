import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { SearchBar } from '../SearchBar';

describe('SearchBar Component', () => {
  describe('Rendering', () => {
    it('renders search input', () => {
      render(<SearchBar onSearch={() => {}} />);
      expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument();
    });

    it('renders with custom placeholder', () => {
      render(<SearchBar onSearch={() => {}} placeholder="Find products..." />);
      expect(screen.getByPlaceholderText('Find products...')).toBeInTheDocument();
    });

    it('displays initial value', () => {
      render(<SearchBar onSearch={() => {}} value="initial search" />);
      const input = screen.getByRole('textbox') as HTMLInputElement;
      expect(input.value).toBe('initial search');
    });
  });

  describe('User Interactions', () => {
    it('calls onSearch when user types', async () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: 'laptop' } });
      
      await waitFor(() => {
        expect(handleSearch).toHaveBeenCalledWith('laptop');
      }, { timeout: 500 });
    });

    it('calls onSearch when search button is clicked', () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: 'phone' } });
      
      const searchButton = screen.getByRole('button', { name: /search/i });
      fireEvent.click(searchButton);
      
      expect(handleSearch).toHaveBeenCalledWith('phone');
    });

    it('calls onSearch when Enter key is pressed', () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: 'tablet' } });
      fireEvent.keyDown(input, { key: 'Enter', code: 'Enter' });
      
      expect(handleSearch).toHaveBeenCalledWith('tablet');
    });

    it('clears search when clear button is clicked', () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} value="test" />);
      
      const clearButton = screen.getByRole('button', { name: /clear/i });
      fireEvent.click(clearButton);
      
      expect(handleSearch).toHaveBeenCalledWith('');
    });
  });

  describe('Form Validation', () => {
    it('trims whitespace from search query', async () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: '  laptop  ' } });
      
      await waitFor(() => {
        expect(handleSearch).toHaveBeenCalledWith('laptop');
      });
    });

    it('does not search with empty string after trimming', () => {
      const handleSearch = jest.fn();
      render(<SearchBar onSearch={handleSearch} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: '   ' } });
      fireEvent.keyDown(input, { key: 'Enter' });
      
      expect(handleSearch).not.toHaveBeenCalled();
    });
  });

  describe('Accessibility', () => {
    it('has proper ARIA labels', () => {
      render(<SearchBar onSearch={() => {}} />);
      const input = screen.getByRole('textbox');
      expect(input).toHaveAttribute('aria-label', expect.stringMatching(/search/i));
    });

    it('search button is keyboard accessible', () => {
      render(<SearchBar onSearch={() => {}} />);
      const searchButton = screen.getByRole('button', { name: /search/i });
      searchButton.focus();
      expect(searchButton).toHaveFocus();
    });
  });
});
