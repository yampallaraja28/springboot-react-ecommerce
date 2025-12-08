import React, { memo, useCallback } from 'react';
import { Card } from '../atoms/Card';
import { Button } from '../atoms/Button';

export interface ProductCardProps {
  id: string;
  name: string;
  price: number;
  imageUrl?: string;
  onAddToCart?: (id: string) => void;
  onClick?: (id: string) => void;
}

// Memoized ProductCard to prevent unnecessary re-renders
// This is especially important in product grids with many items
const ProductCardComponent: React.FC<ProductCardProps> = ({
  id,
  name,
  price,
  imageUrl,
  onAddToCart,
  onClick,
}) => {
  // Memoize click handlers to prevent unnecessary re-renders
  const handleCardClick = useCallback(() => {
    onClick?.(id);
  }, [onClick, id]);

  const handleAddToCart = useCallback((e: React.MouseEvent) => {
    e.stopPropagation();
    onAddToCart?.(id);
  }, [onAddToCart, id]);

  return (
    <Card hoverable onClick={handleCardClick} className="p-4">
      <div className="aspect-square bg-amazon-light-gray dark:bg-amazon-dark-blue rounded mb-3 flex items-center justify-center">
        {imageUrl ? (
          <img src={imageUrl} alt={name} className="w-full h-full object-cover rounded" />
        ) : (
          <span className="text-amazon-medium-gray dark:text-amazon-light-gray" aria-label="No product image available">No image</span>
        )}
      </div>
      <h3 className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray mb-2 line-clamp-2">{name}</h3>
      <p className="text-amazon-orange font-bold text-lg mb-3" aria-label={`Price: ${price.toFixed(2)}`}>
        ${price.toFixed(2)}
      </p>
      <Button
        variant="primary"
        size="sm"
        className="w-full"
        onClick={handleAddToCart}
        aria-label={`Add ${name} to cart`}
      >
        Add to Cart
      </Button>
    </Card>
  );
};

export const ProductCard = memo(ProductCardComponent);
