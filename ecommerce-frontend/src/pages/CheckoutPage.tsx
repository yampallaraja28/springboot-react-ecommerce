import React, { useState, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, Button, Input, Spinner } from '@ecommerce/ui-components';
import { useCart } from '../hooks/useCart';
import { useProducts } from '../hooks/useProducts';
import { orderApi, paymentApi } from '@ecommerce/api-client';
import { CreateOrderRequest, PaymentRequest } from '@ecommerce/shared-types';

interface CheckoutFormData {
  // Customer Information
  email: string;
  firstName: string;
  lastName: string;
  phone: string;

  // Shipping Address
  address: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;

  // Payment Information
  cardNumber: string;
  cardName: string;
  expiryDate: string;
  cvv: string;
}

interface FormErrors {
  [key: string]: string;
}

const CheckoutPage: React.FC = () => {
  const navigate = useNavigate();
  const { cart, clearCart } = useCart();
  const { getProductById } = useProducts();

  const [formData, setFormData] = useState<CheckoutFormData>({
    email: '',
    firstName: '',
    lastName: '',
    phone: '',
    address: '',
    city: '',
    state: '',
    zipCode: '',
    country: 'United States',
    cardNumber: '',
    cardName: '',
    expiryDate: '',
    cvv: '',
  });

  const [errors, setErrors] = useState<FormErrors>({});
  const [processing, setProcessing] = useState(false);
  const [orderSuccess, setOrderSuccess] = useState(false);
  const [orderError, setOrderError] = useState<string | null>(null);
  const [orderId, setOrderId] = useState<string | null>(null);

  // Calculate cart totals
  const cartTotals = useMemo(() => {
    if (!cart || !cart.items || cart.items.length === 0) {
      return { subtotal: 0, tax: 0, shipping: 0, total: 0 };
    }

    const subtotal = cart.items.reduce((sum, item) => {
      const product = getProductById(item.productId);
      const price = product?.price || 0;
      return sum + price * item.quantity;
    }, 0);

    const tax = subtotal * 0.08;
    const shipping = subtotal > 50 ? 0 : 5.99;
    const total = subtotal + tax + shipping;

    return { subtotal, tax, shipping, total };
  }, [cart, getProductById]);

  // Validate form
  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};

    // Email validation
    if (!formData.email) {
      newErrors.email = 'Email is required';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
      newErrors.email = 'Invalid email format';
    }

    // Name validation
    if (!formData.firstName.trim()) newErrors.firstName = 'First name is required';
    if (!formData.lastName.trim()) newErrors.lastName = 'Last name is required';

    // Phone validation
    if (!formData.phone) {
      newErrors.phone = 'Phone is required';
    } else if (!/^\d{10}$/.test(formData.phone.replace(/\D/g, ''))) {
      newErrors.phone = 'Invalid phone number (10 digits required)';
    }

    // Address validation
    if (!formData.address.trim()) newErrors.address = 'Address is required';
    if (!formData.city.trim()) newErrors.city = 'City is required';
    if (!formData.state.trim()) newErrors.state = 'State is required';
    if (!formData.zipCode) {
      newErrors.zipCode = 'ZIP code is required';
    } else if (!/^\d{5}$/.test(formData.zipCode)) {
      newErrors.zipCode = 'Invalid ZIP code (5 digits required)';
    }

    // Payment validation
    if (!formData.cardNumber) {
      newErrors.cardNumber = 'Card number is required';
    } else if (!/^\d{16}$/.test(formData.cardNumber.replace(/\s/g, ''))) {
      newErrors.cardNumber = 'Invalid card number (16 digits required)';
    }

    if (!formData.cardName.trim()) newErrors.cardName = 'Cardholder name is required';

    if (!formData.expiryDate) {
      newErrors.expiryDate = 'Expiry date is required';
    } else if (!/^\d{2}\/\d{2}$/.test(formData.expiryDate)) {
      newErrors.expiryDate = 'Invalid format (MM/YY)';
    }

    if (!formData.cvv) {
      newErrors.cvv = 'CVV is required';
    } else if (!/^\d{3,4}$/.test(formData.cvv)) {
      newErrors.cvv = 'Invalid CVV (3-4 digits)';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  // Handle input change
  const handleInputChange = (field: keyof CheckoutFormData, value: string) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    // Clear error for this field
    if (errors[field]) {
      setErrors((prev) => {
        const newErrors = { ...prev };
        delete newErrors[field];
        return newErrors;
      });
    }
  };

  // Handle form submission
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!cart || !cart.items || cart.items.length === 0) {
      setOrderError('Your cart is empty');
      return;
    }

    if (!validateForm()) {
      return;
    }

    setProcessing(true);
    setOrderError(null);

    try {
      // Create order
      const orderRequest: CreateOrderRequest = {
        customerId: formData.email, // Using email as customer ID for demo
        items: cart.items.map((item) => {
          const product = getProductById(item.productId);
          return {
            productId: item.productId,
            quantity: item.quantity,
            unitPrice: product?.price || 0,
          };
        }),
      };

      const orderResponse = await orderApi.createOrder(orderRequest);
      const order = orderResponse.data;
      setOrderId(order.id);

      // Process payment
      const paymentRequest: PaymentRequest = {
        orderId: order.id,
        amount: cartTotals.total,
        paymentMethod: 'credit_card',
      };

      const paymentResponse = await paymentApi.processPayment(paymentRequest);
      const payment = paymentResponse.data;

      // Check payment status
      if (payment.status === 'success') {
        setOrderSuccess(true);
        clearCart();
      } else if (payment.status === 'failed') {
        setOrderError('Payment failed. Please try again with a different payment method.');
      } else {
        setOrderError('Payment is being processed. Please check your order status.');
      }
    } catch (error: any) {
      console.error('Checkout error:', error);
      setOrderError(error.message || 'An error occurred during checkout. Please try again.');
    } finally {
      setProcessing(false);
    }
  };

  // Redirect if cart is empty
  if (!cart || !cart.items || cart.items.length === 0) {
    return (
      <Card className="p-12 text-center">
        <div className="max-w-md mx-auto space-y-4">
          <h2 className="text-2xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
            Your cart is empty
          </h2>
          <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
            Add some products to your cart before checking out
          </p>
          <Button variant="primary" onClick={() => navigate('/')}>
            Continue Shopping
          </Button>
        </div>
      </Card>
    );
  }

  // Order success state
  if (orderSuccess && orderId) {
    return (
      <Card className="p-12 text-center">
        <div className="max-w-md mx-auto space-y-4">
          <div className="text-6xl text-green-600 dark:text-green-400 mb-4">✓</div>
          <h2 className="text-2xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
            Order Placed Successfully!
          </h2>
          <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
            Your order has been confirmed and is being processed.
          </p>
          <Card className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
            <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray mb-1">
              Order ID
            </p>
            <p className="font-mono font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
              {orderId}
            </p>
          </Card>
          <div className="flex gap-3 justify-center">
            <Button variant="primary" onClick={() => navigate(`/orders/${orderId}`)}>
              View Order Details
            </Button>
            <Button variant="secondary" onClick={() => navigate('/')}>
              Continue Shopping
            </Button>
          </div>
        </div>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
          Checkout
        </h1>
        <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
          Complete your purchase
        </p>
      </div>

      {/* Error Message */}
      {orderError && (
        <Card className="p-4 bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700">
          <p className="text-red-600 dark:text-red-200">{orderError}</p>
        </Card>
      )}

      <form onSubmit={handleSubmit}>
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Checkout Form */}
          <div className="lg:col-span-2 space-y-6">
            {/* Customer Information */}
            <Card className="p-6">
              <h2 className="text-xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
                Customer Information
              </h2>
              <div className="space-y-4">
                <div>
                  <Input
                    type="email"
                    label="Email"
                    value={formData.email}
                    onChange={(e) => handleInputChange('email', e.target.value)}
                    error={errors.email}
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <Input
                    type="text"
                    label="First Name"
                    value={formData.firstName}
                    onChange={(e) => handleInputChange('firstName', e.target.value)}
                    error={errors.firstName}
                    required
                  />
                  <Input
                    type="text"
                    label="Last Name"
                    value={formData.lastName}
                    onChange={(e) => handleInputChange('lastName', e.target.value)}
                    error={errors.lastName}
                    required
                  />
                </div>
                <div>
                  <Input
                    type="tel"
                    label="Phone"
                    value={formData.phone}
                    onChange={(e) => handleInputChange('phone', e.target.value)}
                    error={errors.phone}
                    placeholder="(555) 123-4567"
                    required
                  />
                </div>
              </div>
            </Card>

            {/* Shipping Address */}
            <Card className="p-6">
              <h2 className="text-xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
                Shipping Address
              </h2>
              <div className="space-y-4">
                <div>
                  <Input
                    type="text"
                    label="Street Address"
                    value={formData.address}
                    onChange={(e) => handleInputChange('address', e.target.value)}
                    error={errors.address}
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <Input
                    type="text"
                    label="City"
                    value={formData.city}
                    onChange={(e) => handleInputChange('city', e.target.value)}
                    error={errors.city}
                    required
                  />
                  <Input
                    type="text"
                    label="State"
                    value={formData.state}
                    onChange={(e) => handleInputChange('state', e.target.value)}
                    error={errors.state}
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <Input
                    type="text"
                    label="ZIP Code"
                    value={formData.zipCode}
                    onChange={(e) => handleInputChange('zipCode', e.target.value)}
                    error={errors.zipCode}
                    required
                  />
                  <Input
                    type="text"
                    label="Country"
                    value={formData.country}
                    onChange={(e) => handleInputChange('country', e.target.value)}
                    disabled
                  />
                </div>
              </div>
            </Card>

            {/* Payment Information */}
            <Card className="p-6">
              <h2 className="text-xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
                Payment Information
              </h2>
              <div className="space-y-4">
                <div>
                  <Input
                    type="text"
                    label="Card Number"
                    value={formData.cardNumber}
                    onChange={(e) => handleInputChange('cardNumber', e.target.value)}
                    error={errors.cardNumber}
                    placeholder="1234 5678 9012 3456"
                    maxLength={19}
                    required
                  />
                </div>
                <div>
                  <Input
                    type="text"
                    label="Cardholder Name"
                    value={formData.cardName}
                    onChange={(e) => handleInputChange('cardName', e.target.value)}
                    error={errors.cardName}
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <Input
                    type="text"
                    label="Expiry Date"
                    value={formData.expiryDate}
                    onChange={(e) => handleInputChange('expiryDate', e.target.value)}
                    error={errors.expiryDate}
                    placeholder="MM/YY"
                    maxLength={5}
                    required
                  />
                  <Input
                    type="text"
                    label="CVV"
                    value={formData.cvv}
                    onChange={(e) => handleInputChange('cvv', e.target.value)}
                    error={errors.cvv}
                    placeholder="123"
                    maxLength={4}
                    required
                  />
                </div>
              </div>
            </Card>
          </div>

          {/* Order Summary */}
          <div className="lg:col-span-1">
            <div className="sticky top-4 space-y-4">
              <Card className="p-6">
                <h2 className="text-xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-4">
                  Order Summary
                </h2>
                <div className="space-y-3 mb-4">
                  {cart.items.map((item) => {
                    const product = getProductById(item.productId);
                    if (!product) return null;
                    return (
                      <div key={item.id} className="flex justify-between text-sm">
                        <span className="text-amazon-dark-gray dark:text-amazon-light-gray">
                          {product.name} × {item.quantity}
                        </span>
                        <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                          ${(product.price * item.quantity).toFixed(2)}
                        </span>
                      </div>
                    );
                  })}
                </div>
                <div className="border-t border-amazon-medium-gray pt-3 space-y-2">
                  <div className="flex justify-between text-sm">
                    <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                      Subtotal:
                    </span>
                    <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                      ${cartTotals.subtotal.toFixed(2)}
                    </span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                      Tax:
                    </span>
                    <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                      ${cartTotals.tax.toFixed(2)}
                    </span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                      Shipping:
                    </span>
                    <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
                      ${cartTotals.shipping.toFixed(2)}
                    </span>
                  </div>
                  <div className="border-t border-amazon-medium-gray pt-2 flex justify-between">
                    <span className="font-bold text-amazon-dark-gray dark:text-amazon-light-gray">
                      Total:
                    </span>
                    <span className="font-bold text-amazon-orange text-lg">
                      ${cartTotals.total.toFixed(2)}
                    </span>
                  </div>
                </div>
              </Card>

              <Button
                type="submit"
                variant="primary"
                size="lg"
                className="w-full"
                disabled={processing}
              >
                {processing ? (
                  <span className="flex items-center justify-center gap-2">
                    <Spinner size="sm" />
                    Processing...
                  </span>
                ) : (
                  'Place Order'
                )}
              </Button>

              <Button
                type="button"
                variant="secondary"
                className="w-full"
                onClick={() => navigate('/cart')}
                disabled={processing}
              >
                Back to Cart
              </Button>
            </div>
          </div>
        </div>
      </form>
    </div>
  );
};

export default CheckoutPage;
