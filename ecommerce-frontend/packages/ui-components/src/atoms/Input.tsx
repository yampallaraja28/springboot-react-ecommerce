import React from 'react';

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  helperText?: string;
}

export const Input: React.FC<InputProps> = ({
  label,
  error,
  helperText,
  className = '',
  id,
  ...props
}) => {
  const inputId = id || `input-${Math.random().toString(36).substr(2, 9)}`;

  const errorId = error ? `${inputId}-error` : undefined;
  const helperId = helperText ? `${inputId}-helper` : undefined;

  return (
    <div className="w-full">
      {label && (
        <label htmlFor={inputId} className="block text-sm font-medium text-amazon-dark-gray dark:text-amazon-light-gray mb-1">
          {label}
        </label>
      )}
      <input
        id={inputId}
        className={`w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 transition-all dark:bg-amazon-dark-blue dark:text-amazon-light-gray ${
          error
            ? 'border-amazon-error-red focus:ring-amazon-error-red'
            : 'border-amazon-medium-gray focus:ring-amazon-orange focus:border-transparent dark:border-amazon-medium-gray'
        } ${className}`}
        aria-invalid={!!error}
        aria-describedby={errorId || helperId}
        {...props}
      />
      {error && (
        <p id={errorId} className="mt-1 text-sm text-amazon-error-red" role="alert">
          {error}
        </p>
      )}
      {helperText && !error && (
        <p id={helperId} className="mt-1 text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
          {helperText}
        </p>
      )}
    </div>
  );
};
