import React, { memo } from 'react';
import { ProductCard, ProductCardProps } from '../molecules/ProductCard';

export interface ProductGridProps {
  products: ProductCardProps[];
  className?: string;
}

// Memoized ProductGrid to prevent re-rendering when products haven't changed
const ProductGridComponent: React.FC<ProductGridProps> = ({ products, className = '' }) => {
  if (products.length === 0) {
    return (
      <div className="text-center py-12 text-amazon-medium-gray dark:text-amazon-light-gray" role="status" aria-live="polite">
        No products found
      </div>
    );
  }

  return (
    <div 
      className={`grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 ${className}`}
      role="list"
      aria-label="Product grid"
    >
      {products.map((product) => (
        <div key={product.id} role="listitem">
          <ProductCard {...product} />
        </div>
      ))}
    </div>
  );
};

export const ProductGrid = memo(ProductGridComponent);
