import React from 'react';

export interface BadgeProps extends React.HTMLAttributes<HTMLSpanElement> {
  children: React.ReactNode;
  variant?: 'success' | 'warning' | 'error' | 'info';
  className?: string;
}

export const Badge: React.FC<BadgeProps> = ({ children, variant = 'info', className = '', ...rest }) => {
  const variantClasses = {
    success: 'bg-amazon-success-green text-white',
    warning: 'bg-amazon-warning-orange text-white',
    error: 'bg-amazon-error-red text-white',
    info: 'bg-amazon-blue text-white',
  };

  return (
    <span
      className={`inline-block px-2 py-1 text-xs font-medium rounded ${variantClasses[variant]} ${className}`}
      {...rest}
    >
      {children}
    </span>
  );
};
