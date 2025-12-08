import React from 'react';
import { Card } from '../atoms/Card';
import { Badge } from '../atoms/Badge';

export interface Order {
  id: string;
  date: string;
  total: number;
  status: 'pending' | 'paid' | 'failed' | 'cancelled';
  itemCount: number;
}

export interface OrderHistoryProps {
  orders: Order[];
  onOrderClick?: (orderId: string) => void;
  className?: string;
}

export const OrderHistory: React.FC<OrderHistoryProps> = ({
  orders,
  onOrderClick,
  className = '',
}) => {
  const getStatusVariant = (status: Order['status']) => {
    switch (status) {
      case 'paid':
        return 'success';
      case 'pending':
        return 'warning';
      case 'failed':
      case 'cancelled':
        return 'error';
      default:
        return 'info';
    }
  };

  if (orders.length === 0) {
    return (
      <div className="text-center py-12 text-amazon-medium-gray dark:text-amazon-light-gray" role="status" aria-live="polite">
        No orders found
      </div>
    );
  }

  return (
    <div className={`space-y-4 ${className}`} role="list" aria-label="Order history">
      {orders.map((order) => (
        <Card
          key={order.id}
          hoverable
          onClick={() => onOrderClick?.(order.id)}
          className="p-4"
        >
          <div className="flex justify-between items-start mb-2">
            <div>
              <h3 className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">Order #{order.id}</h3>
              <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray" aria-label={`Order date: ${order.date}`}>{order.date}</p>
            </div>
            <Badge variant={getStatusVariant(order.status)} aria-label={`Order status: ${order.status}`}>
              {order.status.toUpperCase()}
            </Badge>
          </div>
          <div className="flex justify-between items-center">
            <span className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
              {order.itemCount} {order.itemCount === 1 ? 'item' : 'items'}
            </span>
            <span className="font-bold text-amazon-orange" aria-label={`Order total: $${order.total.toFixed(2)}`}>
              ${order.total.toFixed(2)}
            </span>
          </div>
        </Card>
      ))}
    </div>
  );
};
