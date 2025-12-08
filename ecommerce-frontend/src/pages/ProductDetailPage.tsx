import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Button, Spinner, Badge } from '@ecommerce/ui-components';
import { useProducts } from '../hooks/useProducts';
import { useCart } from '../hooks/useCart';
import { Product } from '@ecommerce/shared-types';

const ProductDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { fetchProduct, getProductById, categories, loading, error } = useProducts();
  const { addToCart } = useCart();

  const [product, setProduct] = useState<Product | null>(null);
  const [quantity, setQuantity] = useState(1);
  const [addedToCart, setAddedToCart] = useState(false);

  useEffect(() => {
    if (id) {
      // Try to get from cache first
      const cachedProduct = getProductById(id);
      if (cachedProduct) {
        setProduct(cachedProduct);
      }

      // Fetch fresh data
      fetchProduct(id)
        .then((fetchedProduct) => {
          setProduct(fetchedProduct);
        })
        .catch((err) => {
          console.error('Failed to fetch product:', err);
        });
    }
  }, [id, fetchProduct, getProductById]);

  const handleAddToCart = () => {
    if (product) {
      addToCart({ productId: product.id, quantity });
      setAddedToCart(true);
      setTimeout(() => setAddedToCart(false), 3000);
    }
  };

  const handleBuyNow = () => {
    if (product) {
      addToCart({ productId: product.id, quantity });
      navigate('/cart');
    }
  };

  const handleQuantityChange = (delta: number) => {
    setQuantity((prev) => Math.max(1, prev + delta));
  };

  if (loading && !product) {
    return (
      <div className="flex justify-center py-12">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error && !product) {
    return (
      <Card className="p-6 bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700">
        <p className="text-red-600 dark:text-red-200">{error}</p>
        <Button variant="secondary" className="mt-4" onClick={() => navigate('/')}>
          Back to Catalog
        </Button>
      </Card>
    );
  }

  if (!product) {
    return (
      <Card className="p-6">
        <p className="text-amazon-medium-gray dark:text-amazon-light-gray">Product not found</p>
        <Button variant="secondary" className="mt-4" onClick={() => navigate('/')}>
          Back to Catalog
        </Button>
      </Card>
    );
  }

  const category = categories.find((c) => c.id === product.categoryId);

  return (
    <div className="space-y-6">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-sm text-amazon-medium-gray dark:text-amazon-light-gray" aria-label="Breadcrumb">
        <button
          onClick={() => navigate('/')}
          className="hover:text-amazon-orange transition-colors"
        >
          Home
        </button>
        <span>/</span>
        {category && (
          <>
            <span>{category.name}</span>
            <span>/</span>
          </>
        )}
        <span className="text-amazon-dark-gray dark:text-amazon-light-gray font-medium">
          {product.name}
        </span>
      </nav>

      {/* Product Details */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Product Image */}
        <Card className="p-6">
          <div className="aspect-square bg-amazon-light-gray dark:bg-amazon-dark-blue rounded flex items-center justify-center">
            {product.imageUrl ? (
              <img
                src={product.imageUrl}
                alt={product.name}
                className="w-full h-full object-cover rounded"
              />
            ) : (
              <span className="text-amazon-medium-gray dark:text-amazon-light-gray text-lg">
                No image available
              </span>
            )}
          </div>
        </Card>

        {/* Product Info */}
        <div className="space-y-6">
          <div>
            <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
              {product.name}
            </h1>
            {category && (
              <Badge variant="info" className="mb-4">
                {category.name}
              </Badge>
            )}
          </div>

          {/* Price */}
          <div>
            <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray mb-1">
              Price
            </p>
            <p className="text-4xl font-bold text-amazon-orange" aria-label={`Price: ${product.price.toFixed(2)}`}>
              ${product.price.toFixed(2)}
            </p>
          </div>

          {/* Description */}
          <Card className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
            <h2 className="text-lg font-semibold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
              About this product
            </h2>
            <p className="text-amazon-dark-gray dark:text-amazon-light-gray leading-relaxed">
              {product.description}
            </p>
          </Card>

          {/* Quantity Selector */}
          <div>
            <label className="block text-sm font-medium text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
              Quantity
            </label>
            <div className="flex items-center gap-3">
              <Button
                variant="secondary"
                size="sm"
                onClick={() => handleQuantityChange(-1)}
                disabled={quantity <= 1}
                aria-label="Decrease quantity"
              >
                -
              </Button>
              <span className="text-lg font-medium text-amazon-dark-gray dark:text-amazon-light-gray w-12 text-center">
                {quantity}
              </span>
              <Button
                variant="secondary"
                size="sm"
                onClick={() => handleQuantityChange(1)}
                aria-label="Increase quantity"
              >
                +
              </Button>
            </div>
          </div>

          {/* Action Buttons */}
          <div className="space-y-3">
            <Button
              variant="primary"
              size="lg"
              className="w-full"
              onClick={handleAddToCart}
              aria-label={`Add ${quantity} ${product.name} to cart`}
            >
              {addedToCart ? '✓ Added to Cart' : 'Add to Cart'}
            </Button>
            <Button
              variant="secondary"
              size="lg"
              className="w-full"
              onClick={handleBuyNow}
              aria-label="Buy now"
            >
              Buy Now
            </Button>
          </div>

          {/* Product Meta */}
          <Card className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                  Product ID:
                </span>
                <span className="text-amazon-dark-gray dark:text-amazon-light-gray font-medium">
                  {product.id}
                </span>
              </div>
              <div className="flex justify-between">
                <span className="text-amazon-medium-gray dark:text-amazon-light-gray">
                  Category:
                </span>
                <span className="text-amazon-dark-gray dark:text-amazon-light-gray font-medium">
                  {category?.name || 'N/A'}
                </span>
              </div>
            </div>
          </Card>
        </div>
      </div>

      {/* Back Button */}
      <Button variant="secondary" onClick={() => navigate('/')}>
        ← Back to Catalog
      </Button>
    </div>
  );
};

export default ProductDetailPage;
