import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import '@testing-library/jest-dom';
import { Input } from '../Input';

describe('Input Component', () => {
  describe('Rendering', () => {
    it('renders with placeholder', () => {
      render(<Input placeholder="Enter text" />);
      expect(screen.getByPlaceholderText('Enter text')).toBeInTheDocument();
    });

    it('renders with label', () => {
      render(<Input label="Username" />);
      expect(screen.getByText('Username')).toBeInTheDocument();
    });

    it('renders with error message', () => {
      render(<Input error="This field is required" />);
      expect(screen.getByText('This field is required')).toBeInTheDocument();
    });

    it('displays error styling when error prop is provided', () => {
      render(<Input error="Error message" />);
      const input = screen.getByRole('textbox');
      expect(input.className).toContain('border-red-500');
    });
  });

  describe('User Interactions', () => {
    it('calls onChange handler when value changes', () => {
      const handleChange = jest.fn();
      render(<Input onChange={handleChange} />);
      
      const input = screen.getByRole('textbox');
      fireEvent.change(input, { target: { value: 'test' } });
      
      expect(handleChange).toHaveBeenCalled();
    });

    it('updates value when controlled', () => {
      const { rerender } = render(<Input value="initial" onChange={() => {}} />);
      const input = screen.getByRole('textbox') as HTMLInputElement;
      expect(input.value).toBe('initial');
      
      rerender(<Input value="updated" onChange={() => {}} />);
      expect(input.value).toBe('updated');
    });

    it('respects disabled state', () => {
      render(<Input disabled />);
      const input = screen.getByRole('textbox');
      expect(input).toBeDisabled();
    });
  });

  describe('Form Validation', () => {
    it('shows required indicator when required', () => {
      render(<Input label="Email" required />);
      expect(screen.getByText(/\*/)).toBeInTheDocument();
    });

    it('accepts different input types', () => {
      const { rerender } = render(<Input type="email" />);
      let input = screen.getByRole('textbox') as HTMLInputElement;
      expect(input.type).toBe('email');
      
      rerender(<Input type="password" />);
      input = screen.getByLabelText('', { selector: 'input' }) as HTMLInputElement;
      expect(input.type).toBe('password');
    });
  });

  describe('Accessibility', () => {
    it('associates label with input', () => {
      render(<Input label="Email Address" id="email" />);
      const input = screen.getByLabelText('Email Address');
      expect(input).toBeInTheDocument();
    });

    it('provides error message to screen readers', () => {
      render(<Input error="Invalid email" aria-describedby="error" />);
      expect(screen.getByText('Invalid email')).toBeInTheDocument();
    });
  });
});
