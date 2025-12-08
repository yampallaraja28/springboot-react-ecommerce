import React, { useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { CartItem, CartSummary, Button, Card, Spinner } from '@ecommerce/ui-components';
import { useCart } from '../hooks/useCart';
import { useProducts } from '../hooks/useProducts';

const CartPage: React.FC = () => {
  const navigate = useNavigate();
  const { cart, loading, error, updateCartItem, removeFromCart, clearCart } = useCart();
  const { getProductById } = useProducts();

  // Calculate cart totals
  const cartTotals = useMemo(() => {
    if (!cart || !cart.items || cart.items.length === 0) {
      return {
        subtotal: 0,
        tax: 0,
        shipping: 0,
        total: 0,
      };
    }

    const subtotal = cart.items.reduce((sum, item) => {
      const product = getProductById(item.productId);
      const price = product?.price || 0;
      return sum + price * item.quantity;
    }, 0);

    const tax = subtotal * 0.08; // 8% tax
    const shipping = subtotal > 50 ? 0 : 5.99; // Free shipping over $50
    const total = subtotal + tax + shipping;

    return {
      subtotal,
      tax,
      shipping,
      total,
    };
  }, [cart, getProductById]);

  const handleUpdateQuantity = (itemId: string, quantity: number) => {
    if (quantity < 1) {
      handleRemoveItem(itemId);
    } else {
      updateCartItem(itemId, { quantity });
    }
  };

  const handleRemoveItem = (itemId: string) => {
    removeFromCart(itemId);
  };

  const handleClearCart = () => {
    if (window.confirm('Are you sure you want to clear your cart?')) {
      clearCart();
    }
  };

  const handleCheckout = () => {
    navigate('/checkout');
  };

  const handleContinueShopping = () => {
    navigate('/');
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
        <p className="text-red-600 dark:text-red-200">{error}</p>
      </Card>
    );
  }

  const isEmpty = !cart || !cart.items || cart.items.length === 0;

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
            Shopping Cart
          </h1>
          {!isEmpty && (
            <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
              {cart.items.length} {cart.items.length === 1 ? 'item' : 'items'} in your cart
            </p>
          )}
        </div>
        {!isEmpty && (
          <Button variant="secondary" size="sm" onClick={handleClearCart}>
            Clear Cart
          </Button>
        )}
      </div>

      {/* Empty Cart State */}
      {isEmpty && (
        <Card className="p-12 text-center">
          <div className="max-w-md mx-auto space-y-4">
            <div className="text-6xl text-amazon-medium-gray dark:text-amazon-light-gray mb-4">
              🛒
            </div>
            <h2 className="text-2xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
              Your cart is empty
            </h2>
            <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
              Add some products to your cart to get started
            </p>
            <Button variant="primary" onClick={handleContinueShopping}>
              Continue Shopping
            </Button>
          </div>
        </Card>
      )}

      {/* Cart with Items */}
      {!isEmpty && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Cart Items */}
          <div className="lg:col-span-2">
            <Card className="overflow-hidden">
              <div className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue border-b border-amazon-medium-gray">
                <h2 className="text-lg font-semibold text-amazon-dark-gray dark:text-amazon-light-gray">
                  Cart Items
                </h2>
              </div>
              <div role="list" aria-label="Shopping cart items">
                {cart.items.map((item) => {
                  const product = getProductById(item.productId);
                  if (!product) return null;

                  return (
                    <CartItem
                      key={item.id}
                      id={item.id}
                      name={product.name}
                      price={product.price}
                      quantity={item.quantity}
                      imageUrl={product.imageUrl}
                      onUpdateQuantity={handleUpdateQuantity}
                      onRemove={handleRemoveItem}
                    />
                  );
                })}
              </div>
            </Card>

            {/* Continue Shopping Button */}
            <div className="mt-4">
              <Button variant="secondary" onClick={handleContinueShopping}>
                ← Continue Shopping
              </Button>
            </div>
          </div>

          {/* Cart Summary */}
          <div className="lg:col-span-1">
            <div className="sticky top-4">
              <CartSummary
                subtotal={cartTotals.subtotal}
                tax={cartTotals.tax}
                shipping={cartTotals.shipping}
                total={cartTotals.total}
                onCheckout={handleCheckout}
              />

              {/* Shipping Info */}
              <Card className="p-4 mt-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
                <div className="space-y-2 text-sm">
                  <div className="flex items-start gap-2">
                    <span className="text-green-600 dark:text-green-400">✓</span>
                    <p className="text-amazon-dark-gray dark:text-amazon-light-gray">
                      {cartTotals.subtotal > 50
                        ? 'Free shipping on this order'
                        : `Add $${(50 - cartTotals.subtotal).toFixed(2)} more for free shipping`}
                    </p>
                  </div>
                  <div className="flex items-start gap-2">
                    <span className="text-green-600 dark:text-green-400">✓</span>
                    <p className="text-amazon-dark-gray dark:text-amazon-light-gray">
                      Secure checkout
                    </p>
                  </div>
                  <div className="flex items-start gap-2">
                    <span className="text-green-600 dark:text-green-400">✓</span>
                    <p className="text-amazon-dark-gray dark:text-amazon-light-gray">
                      Easy returns within 30 days
                    </p>
                  </div>
                </div>
              </Card>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CartPage;
