import React from 'react';
import { Card } from '../atoms/Card';
import { Button } from '../atoms/Button';

export interface CartSummaryProps {
  subtotal: number;
  tax: number;
  shipping: number;
  total: number;
  onCheckout?: () => void;
  className?: string;
}

export const CartSummary: React.FC<CartSummaryProps> = ({
  subtotal,
  tax,
  shipping,
  total,
  onCheckout,
  className = '',
}) => {
  return (
    <Card className={`p-6 ${className}`} role="region" aria-label="Order summary">
      <h2 className="text-xl font-bold mb-4 dark:text-amazon-light-gray">Order Summary</h2>
      <div className="space-y-2 mb-4" role="list" aria-label="Order cost breakdown">
        <div className="flex justify-between" role="listitem">
          <span className="text-amazon-medium-gray dark:text-amazon-light-gray">Subtotal:</span>
          <span className="font-medium dark:text-amazon-light-gray" aria-label={`Subtotal: $${subtotal.toFixed(2)}`}>${subtotal.toFixed(2)}</span>
        </div>
        <div className="flex justify-between" role="listitem">
          <span className="text-amazon-medium-gray dark:text-amazon-light-gray">Tax:</span>
          <span className="font-medium dark:text-amazon-light-gray" aria-label={`Tax: $${tax.toFixed(2)}`}>${tax.toFixed(2)}</span>
        </div>
        <div className="flex justify-between" role="listitem">
          <span className="text-amazon-medium-gray dark:text-amazon-light-gray">Shipping:</span>
          <span className="font-medium dark:text-amazon-light-gray" aria-label={`Shipping: $${shipping.toFixed(2)}`}>${shipping.toFixed(2)}</span>
        </div>
        <div className="border-t border-amazon-light-gray dark:border-amazon-medium-gray pt-2 mt-2" role="listitem">
          <div className="flex justify-between text-lg font-bold">
            <span className="dark:text-amazon-light-gray">Total:</span>
            <span className="text-amazon-orange" aria-label={`Total: $${total.toFixed(2)}`}>${total.toFixed(2)}</span>
          </div>
        </div>
      </div>
      <Button variant="primary" className="w-full" onClick={onCheckout} aria-label="Proceed to checkout">
        Proceed to Checkout
      </Button>
    </Card>
  );
};
