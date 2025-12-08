import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, Button, Spinner, Badge } from '@ecommerce/ui-components';
import { useOrders } from '../hooks/useOrders';
import { useProducts } from '../hooks/useProducts';
import { OrderStatus, OrderItem } from '@ecommerce/shared-types';
import { formatCurrency, formatDate } from '@ecommerce/utils';

const OrdersPage: React.FC = () => {
  const navigate = useNavigate();
  const { orders, loading, error, fetchOrders } = useOrders();
  const { getProductById } = useProducts();
  const [sortBy, setSortBy] = useState<'date-desc' | 'date-asc' | 'total-desc' | 'total-asc'>('date-desc');

  useEffect(() => {
    fetchOrders();
  }, [fetchOrders]);

  // Sort orders
  const sortedOrders = React.useMemo(() => {
    const sorted = [...orders];
    switch (sortBy) {
      case 'date-desc':
        return sorted.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
      case 'date-asc':
        return sorted.sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime());
      case 'total-desc':
        return sorted.sort((a, b) => b.totalAmount - a.totalAmount);
      case 'total-asc':
        return sorted.sort((a, b) => a.totalAmount - b.totalAmount);
      default:
        return sorted;
    }
  }, [orders, sortBy]);

  // Get status badge variant
  const getStatusBadgeVariant = (status: OrderStatus): 'success' | 'warning' | 'error' | 'info' => {
    switch (status) {
      case 'paid':
        return 'success';
      case 'pending':
        return 'warning';
      case 'failed':
        return 'error';
      case 'cancelled':
        return 'info';
      default:
        return 'info';
    }
  };

  // Get status display text
  const getStatusText = (status: OrderStatus): string => {
    switch (status) {
      case 'paid':
        return 'Paid';
      case 'pending':
        return 'Pending';
      case 'failed':
        return 'Failed';
      case 'cancelled':
        return 'Cancelled';
      default:
        return status;
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center py-12">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error) {
    return (
      <Card className="p-6 bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700">
        <p className="text-red-600 dark:text-red-200">{error.message}</p>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
            Order History
          </h1>
          <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
            {orders.length} {orders.length === 1 ? 'order' : 'orders'} found
          </p>
        </div>

        {/* Sort Options */}
        {orders.length > 0 && (
          <div className="flex items-center gap-2">
            <span className="text-sm font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
              Sort by:
            </span>
            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as any)}
              className="px-3 py-2 border border-amazon-medium-gray rounded bg-white dark:bg-amazon-dark-blue text-amazon-dark-gray dark:text-amazon-light-gray focus:outline-none focus:ring-2 focus:ring-amazon-orange"
              aria-label="Sort orders"
            >
              <option value="date-desc">Date (Newest First)</option>
              <option value="date-asc">Date (Oldest First)</option>
              <option value="total-desc">Total (High to Low)</option>
              <option value="total-asc">Total (Low to High)</option>
            </select>
          </div>
        )}
      </div>

      {/* Empty State */}
      {orders.length === 0 && (
        <Card className="p-12 text-center">
          <div className="max-w-md mx-auto space-y-4">
            <div className="text-6xl text-amazon-medium-gray dark:text-amazon-light-gray mb-4">
              📦
            </div>
            <h2 className="text-2xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
              No orders yet
            </h2>
            <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
              Start shopping to see your orders here
            </p>
            <Button variant="primary" onClick={() => navigate('/')}>
              Start Shopping
            </Button>
          </div>
        </Card>
      )}

      {/* Orders List */}
      {orders.length > 0 && (
        <div className="space-y-4" role="list" aria-label="Order history">
          {sortedOrders.map((order) => (
            <Card
              key={order.id}
              className="p-6 hover:shadow-lg transition-shadow cursor-pointer"
              onClick={() => navigate(`/orders/${order.id}`)}
              role="listitem"
            >
              <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                {/* Order Info */}
                <div className="flex-1 space-y-2">
                  <div className="flex items-center gap-3 flex-wrap">
                    <h3 className="font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
                      Order #{order.id.slice(0, 8)}
                    </h3>
                    <Badge variant={getStatusBadgeVariant(order.status)}>
                      {getStatusText(order.status)}
                    </Badge>
                  </div>

                  <div className="flex items-center gap-4 text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                    <span>
                      Placed: {formatDate(order.createdAt)}
                    </span>
                    <span>•</span>
                    <span>
                      {order.items.length} {order.items.length === 1 ? 'item' : 'items'}
                    </span>
                  </div>

                  {/* Order Items Preview */}
                  <div className="flex items-center gap-2 flex-wrap">
                    {order.items.slice(0, 3).map((item: OrderItem) => {
                      const product = getProductById(item.productId);
                      return (
                        <span
                          key={item.id}
                          className="text-sm text-amazon-dark-gray dark:text-amazon-light-gray"
                        >
                          {product?.name || 'Unknown Product'}
                          {item.quantity > 1 && ` (×${item.quantity})`}
                        </span>
                      );
                    })}
                    {order.items.length > 3 && (
                      <span className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                        +{order.items.length - 3} more
                      </span>
                    )}
                  </div>
                </div>

                {/* Order Total and Action */}
                <div className="flex items-center gap-4">
                  <div className="text-right">
                    <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray mb-1">
                      Total
                    </p>
                    <p className="text-2xl font-bold text-amazon-orange">
                      {formatCurrency(order.totalAmount)}
                    </p>
                  </div>
                  <Button
                    variant="secondary"
                    size="sm"
                    onClick={(e) => {
                      e.stopPropagation();
                      navigate(`/orders/${order.id}`);
                    }}
                    aria-label={`View details for order ${order.id}`}
                  >
                    View Details
                  </Button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* Continue Shopping Button */}
      {orders.length > 0 && (
        <div className="flex justify-center">
          <Button variant="secondary" onClick={() => navigate('/')}>
            Continue Shopping
          </Button>
        </div>
      )}
    </div>
  );
};

export default OrdersPage;
