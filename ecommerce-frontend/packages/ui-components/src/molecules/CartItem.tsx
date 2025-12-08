import React, { memo, useCallback } from 'react';
import { Button } from '../atoms/Button';

export interface CartItemProps {
  id: string;
  name: string;
  price: number;
  quantity: number;
  imageUrl?: string;
  onUpdateQuantity?: (id: string, quantity: number) => void;
  onRemove?: (id: string) => void;
}

// Memoized CartItem to prevent unnecessary re-renders in cart lists
const CartItemComponent: React.FC<CartItemProps> = ({
  id,
  name,
  price,
  quantity,
  imageUrl,
  onUpdateQuantity,
  onRemove,
}) => {
  // Memoize handlers to prevent unnecessary re-renders
  const handleDecrease = useCallback(() => {
    onUpdateQuantity?.(id, Math.max(1, quantity - 1));
  }, [onUpdateQuantity, id, quantity]);

  const handleIncrease = useCallback(() => {
    onUpdateQuantity?.(id, quantity + 1);
  }, [onUpdateQuantity, id, quantity]);

  const handleRemove = useCallback(() => {
    onRemove?.(id);
  }, [onRemove, id]);

  return (
    <div className="flex gap-4 p-4 border-b border-amazon-light-gray dark:border-amazon-medium-gray" role="article" aria-label={`Cart item: ${name}`}>
      <div className="w-24 h-24 bg-amazon-light-gray dark:bg-amazon-dark-blue rounded flex-shrink-0">
        {imageUrl ? (
          <img src={imageUrl} alt={name} className="w-full h-full object-cover rounded" />
        ) : (
          <div className="w-full h-full flex items-center justify-center text-amazon-medium-gray dark:text-amazon-light-gray text-xs" aria-label="No product image">
            No image
          </div>
        )}
      </div>
      <div className="flex-1">
        <h3 className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray mb-1">{name}</h3>
        <p className="text-amazon-orange font-bold mb-2" aria-label={`Price: ${price.toFixed(2)}`}>
          ${price.toFixed(2)}
        </p>
        <div className="flex items-center gap-2" role="group" aria-label="Quantity controls">
          <Button
            variant="secondary"
            size="sm"
            onClick={handleDecrease}
            aria-label="Decrease quantity"
          >
            -
          </Button>
          <span className="px-3 py-1 border border-amazon-medium-gray dark:border-amazon-light-gray dark:text-amazon-light-gray rounded" aria-label={`Quantity: ${quantity}`}>
            {quantity}
          </span>
          <Button
            variant="secondary"
            size="sm"
            onClick={handleIncrease}
            aria-label="Increase quantity"
          >
            +
          </Button>
          <Button
            variant="secondary"
            size="sm"
            className="ml-auto"
            onClick={handleRemove}
            aria-label={`Remove ${name} from cart`}
          >
            Remove
          </Button>
        </div>
      </div>
    </div>
  );
};

export const CartItem = memo(CartItemComponent);
