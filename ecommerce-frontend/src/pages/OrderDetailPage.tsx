import React, { useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Button, Spinner, Badge } from '@ecommerce/ui-components';
import { useOrders } from '../hooks/useOrders';
import { useProducts } from '../hooks/useProducts';
import { OrderStatus } from '@ecommerce/shared-types';
import { formatCurrency, formatDate } from '@ecommerce/utils';

const OrderDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { currentOrder, loading, error, fetchOrder } = useOrders();
  const { getProductById } = useProducts();

  useEffect(() => {
    if (id) {
      fetchOrder(id);
    }
  }, [id, fetchOrder]);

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

  // Get status description
  const getStatusDescription = (status: OrderStatus): string => {
    switch (status) {
      case 'paid':
        return 'Your order has been successfully paid and is being processed.';
      case 'pending':
        return 'Your order is pending payment confirmation.';
      case 'failed':
        return 'Payment for this order has failed. Please try again.';
      case 'cancelled':
        return 'This order has been cancelled.';
      default:
        return '';
    }
  };

  if (loading && !currentOrder) {
    return (
      <div className="flex justify-center py-12">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error && !currentOrder) {
    return (
      <Card className="p-6 bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700">
        <p className="text-red-600 dark:text-red-200">{error.message}</p>
        <Button variant="secondary" className="mt-4" onClick={() => navigate('/orders')}>
          Back to Orders
        </Button>
      </Card>
    );
  }

  if (!currentOrder) {
    return (
      <Card className="p-6">
        <p className="text-amazon-medium-gray dark:text-amazon-light-gray">Order not found</p>
        <Button variant="secondary" className="mt-4" onClick={() => navigate('/orders')}>
          Back to Orders
        </Button>
      </Card>
    );
  }

  const order = currentOrder;

  return (
    <div className="space-y-6">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-sm text-amazon-medium-gray dark:text-amazon-light-gray" aria-label="Breadcrumb">
        <button
          onClick={() => navigate('/orders')}
          className="hover:text-amazon-orange transition-colors"
        >
          Orders
        </button>
        <span>/</span>
        <span className="text-amazon-dark-gray dark:text-amazon-light-gray font-medium">
          Order #{order.id.slice(0, 8)}
        </span>
      </nav>

      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
            Order Details
          </h1>
          <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
            Order ID: {order.id}
          </p>
        </div>
        <Badge variant={getStatusBadgeVariant(order.status)} className="text-lg px-4 py-2">
          {getStatusText(order.status)}
        </Badge>
      </div>

      {/* Status Description */}
      <Card className={`p-4 ${
        order.status === 'paid' ? 'bg-green-50 dark:bg-green-900 border-green-200 dark:border-green-700' :
        order.status === 'failed' ? 'bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700' :
        order.status === 'pending' ? 'bg-yellow-50 dark:bg-yellow-900 border-yellow-200 dark:border-yellow-700' :
        'bg-amazon-light-gray dark:bg-amazon-dark-blue'
      }`}>
        <p className={`${
          order.status === 'paid' ? 'text-green-700 dark:text-green-200' :
          order.status === 'failed' ? 'text-red-700 dark:text-red-200' :
          order.status === 'pending' ? 'text-yellow-700 dark:text-yellow-200' :
          'text-amazon-dark-gray dark:text-amazon-light-gray'
        }`}>
          {getStatusDescription(order.status)}
        </p>
      </Card>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Order Items */}
        <div className="lg:col-span-2 space-y-6">
          <Card className="overflow-hidden">
            <div className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue border-b border-amazon-medium-gray">
              <h2 className="text-lg font-semibold text-amazon-dark-gray dark:text-amazon-light-gray">
                Order Items ({order.items.length})
              </h2>
            </div>
            <div className="divide-y divide-amazon-light-gray dark:divide-amazon-medium-gray" role="list" aria-label="Order items">
              {order.items.map((item: any) => {
                const product = getProductById(item.productId);
                return (
                  <div
                    key={item.id}
                    className="p-4 flex gap-4 hover:bg-amazon-light-gray dark:hover:bg-amazon-dark-blue transition-colors"
                    role="listitem"
                  >
                    <div className="w-20 h-20 bg-amazon-light-gray dark:bg-amazon-dark-blue rounded flex-shrink-0">
                      {product?.imageUrl ? (
                        <img
                          src={product.imageUrl}
                          alt={product.name}
                          className="w-full h-full object-cover rounded"
                        />
                      ) : (
                        <div className="w-full h-full flex items-center justify-center text-amazon-medium-gray dark:text-amazon-light-gray text-xs">
                          No image
                        </div>
                      )}
                    </div>
                    <div className="flex-1">
                      <h3 className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray mb-1">
                        {product?.name || 'Unknown Product'}
                      </h3>
                      <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray mb-2">
                        Quantity: {item.quantity}
                      </p>
                      <p className="text-amazon-orange font-bold">
                        {formatCurrency(item.unitPrice)} each
                      </p>
                    </div>
                    <div className="text-right">
                      <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray mb-1">
                        Subtotal
                      </p>
                      <p className="text-lg font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
                        {formatCurrency(item.unitPrice * item.quantity)}
                      </p>
                    </div>
                  </div>
                );
              })}
            </div>
          </Card>

          {/* Order Timeline */}
          <Card className="p-6">
            <h2 className="text-lg font-semibold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
              Order Timeline
            </h2>
            <div className="space-y-4">
              <div className="flex gap-3">
                <div className="flex-shrink-0 w-8 h-8 rounded-full bg-amazon-orange flex items-center justify-center text-white font-bold">
                  1
                </div>
                <div>
                  <p className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                    Order Placed
                  </p>
                  <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                    {formatDate(order.createdAt)}
                  </p>
                </div>
              </div>
              {order.status === 'paid' && (
                <div className="flex gap-3">
                  <div className="flex-shrink-0 w-8 h-8 rounded-full bg-green-600 flex items-center justify-center text-white font-bold">
                    2
                  </div>
                  <div>
                    <p className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                      Payment Confirmed
                    </p>
                    <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                      {formatDate(order.updatedAt)}
                    </p>
                  </div>
                </div>
              )}
              {order.status === 'failed' && (
                <div className="flex gap-3">
                  <div className="flex-shrink-0 w-8 h-8 rounded-full bg-red-600 flex items-center justify-center text-white font-bold">
                    ✕
                  </div>
                  <div>
                    <p className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                      Payment Failed
                    </p>
                    <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                      {formatDate(order.updatedAt)}
                    </p>
                  </div>
                </div>
              )}
            </div>
          </Card>
        </div>

        {/* Order Summary */}
        <div className="lg:col-span-1">
          <div className="sticky top-4 space-y-4">
            <Card className="p-6">
              <h2 className="text-lg font-semibold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
                Order Summary
              </h2>
              <div className="space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                    Order Date:
                  </span>
                  <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                    {formatDate(order.createdAt)}
                  </span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                    Customer ID:
                  </span>
                  <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray font-mono text-xs">
                    {order.customerId.slice(0, 12)}...
                  </span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                    Items:
                  </span>
                  <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                    {order.items.length}
                  </span>
                </div>
                <div className="border-t border-amazon-medium-gray pt-3 flex justify-between">
                  <span className="font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
                    Total:
                  </span>
                  <span className="font-bold text-amazon-orange text-xl">
                    {formatCurrency(order.totalAmount)}
                  </span>
                </div>
              </div>
            </Card>

            {/* Actions */}
            <div className="space-y-2">
              <Button
                variant="secondary"
                className="w-full"
                onClick={() => navigate('/orders')}
              >
                Back to Orders
              </Button>
              <Button
                variant="secondary"
                className="w-full"
                onClick={() => navigate('/')}
              >
                Continue Shopping
              </Button>
            </div>

            {/* Help Card */}
            <Card className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
              <h3 className="font-semibold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
                Need Help?
              </h3>
              <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
                Contact our customer support for assistance with your order.
              </p>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
};

export default OrderDetailPage;
