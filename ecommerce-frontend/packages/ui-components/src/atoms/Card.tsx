import React from 'react';

export interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  children: React.ReactNode;
  className?: string;
  onClick?: () => void;
  hoverable?: boolean;
}

export const Card: React.FC<CardProps> = ({
  children,
  className = '',
  onClick,
  hoverable = false,
  ...rest
}) => {
  const baseClasses = 'bg-white dark:bg-amazon-blue rounded-md shadow-card dark:shadow-lg transition-all duration-200';
  const hoverClasses = hoverable || onClick ? 'hover:shadow-card-hover cursor-pointer' : '';
  const interactiveProps = onClick ? {
    role: 'button',
    tabIndex: 0,
    onKeyDown: (e: React.KeyboardEvent) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        onClick();
      }
    }
  } : {};

  return (
    <div 
      className={`${baseClasses} ${hoverClasses} ${className}`} 
      onClick={onClick}
      {...interactiveProps}
      {...rest}
    >
      {children}
    </div>
  );
};
