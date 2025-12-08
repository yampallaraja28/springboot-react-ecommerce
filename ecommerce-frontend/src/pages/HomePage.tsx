import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ProductGrid, SearchBar, Button, Spinner, Card, Badge } from '@ecommerce/ui-components';
import { useProducts } from '../hooks/useProducts';
import { useCart } from '../hooks/useCart';

const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { products, categories, loading, error, fetchProducts, searchProducts, fetchProductsByCategory, fetchCategories, clearCategory, clearSearch, selectedCategory, searchQuery } = useProducts();
  const { addToCart } = useCart();

  const [currentPage, setCurrentPage] = useState(1);
  const [sortBy, setSortBy] = useState<'name' | 'price-asc' | 'price-desc'>('name');
  const itemsPerPage = 20;

  // Fetch initial data
  useEffect(() => {
    fetchProducts();
    fetchCategories();
  }, [fetchProducts, fetchCategories]);

  // Handle search
  const handleSearch = (query: string) => {
    if (query.trim()) {
      searchProducts(query);
      clearCategory();
      setCurrentPage(1);
    } else {
      clearSearch();
      fetchProducts();
    }
  };

  // Handle category filter
  const handleCategoryFilter = (categoryId: string) => {
    if (categoryId === selectedCategory) {
      clearCategory();
      clearSearch();
      fetchProducts();
    } else {
      fetchProductsByCategory(categoryId);
      clearSearch();
    }
    setCurrentPage(1);
  };

  // Handle add to cart
  const handleAddToCart = (productId: string) => {
    const product = products.find((p) => p.id === productId);
    if (product) {
      addToCart({ productId, quantity: 1 });
    }
  };

  // Handle product click
  const handleProductClick = (productId: string) => {
    navigate(`/products/${productId}`);
  };

  // Sort products
  const sortedProducts = React.useMemo(() => {
    const sorted = [...products];
    switch (sortBy) {
      case 'name':
        return sorted.sort((a, b) => a.name.localeCompare(b.name));
      case 'price-asc':
        return sorted.sort((a, b) => a.price - b.price);
      case 'price-desc':
        return sorted.sort((a, b) => b.price - a.price);
      default:
        return sorted;
    }
  }, [products, sortBy]);

  // Paginate products
  const paginatedProducts = React.useMemo(() => {
    const startIndex = (currentPage - 1) * itemsPerPage;
    const endIndex = startIndex + itemsPerPage;
    return sortedProducts.slice(startIndex, endIndex);
  }, [sortedProducts, currentPage, itemsPerPage]);

  const totalPages = Math.ceil(sortedProducts.length / itemsPerPage);

  // Clear all filters
  const handleClearFilters = () => {
    clearCategory();
    clearSearch();
    fetchProducts();
    setCurrentPage(1);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-amazon-dark-gray dark:text-amazon-light-gray mb-2">
          Product Catalog
        </h1>
        <p className="text-amazon-medium-gray dark:text-amazon-light-gray">
          Browse our collection of products
        </p>
      </div>

      {/* Search Bar */}
      <SearchBar onSearch={handleSearch} placeholder="Search products by name or description..." />

      {/* Filters and Sorting */}
      <div className="flex flex-col md:flex-row gap-4 items-start md:items-center justify-between">
        {/* Category Filters */}
        <div className="flex flex-wrap gap-2 items-center">
          <span className="text-sm font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
            Categories:
          </span>
          {categories.map((category) => (
            <Badge
              key={category.id}
              variant={selectedCategory === category.id ? 'success' : 'info'}
              className="cursor-pointer"
              onClick={() => handleCategoryFilter(category.id)}
            >
              {category.name}
            </Badge>
          ))}
          {(selectedCategory || searchQuery) && (
            <Button variant="secondary" size="sm" onClick={handleClearFilters}>
              Clear Filters
            </Button>
          )}
        </div>

        {/* Sort Options */}
        <div className="flex items-center gap-2">
          <span className="text-sm font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
            Sort by:
          </span>
          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value as any)}
            className="px-3 py-2 border border-amazon-medium-gray rounded bg-white dark:bg-amazon-dark-blue text-amazon-dark-gray dark:text-amazon-light-gray focus:outline-none focus:ring-2 focus:ring-amazon-orange"
            aria-label="Sort products"
          >
            <option value="name">Name (A-Z)</option>
            <option value="price-asc">Price (Low to High)</option>
            <option value="price-desc">Price (High to Low)</option>
          </select>
        </div>
      </div>

      {/* Active Filters Display */}
      {(selectedCategory || searchQuery) && (
        <Card className="p-4 bg-amazon-light-gray dark:bg-amazon-dark-blue">
          <div className="flex items-center gap-2 text-sm">
            <span className="font-medium text-amazon-dark-gray dark:text-amazon-light-gray">
              Active filters:
            </span>
            {searchQuery && (
              <Badge variant="success">Search: &ldquo;{searchQuery}&rdquo;</Badge>
            )}
            {selectedCategory && (
              <Badge variant="success">
                Category: {categories.find((c) => c.id === selectedCategory)?.name}
              </Badge>
            )}
          </div>
        </Card>
      )}

      {/* Loading State */}
      {loading && (
        <div className="flex justify-center py-12">
          <Spinner size="lg" />
        </div>
      )}

      {/* Error State */}
      {error && (
        <Card className="p-6 bg-red-50 dark:bg-red-900 border-red-200 dark:border-red-700">
          <p className="text-red-600 dark:text-red-200">{error}</p>
        </Card>
      )}

      {/* Product Grid */}
      {!loading && !error && (
        <>
          <div className="flex items-center justify-between">
            <p className="text-sm text-amazon-medium-gray dark:text-amazon-light-gray">
              Showing {paginatedProducts.length} of {sortedProducts.length} products
            </p>
          </div>

          <ProductGrid
            products={paginatedProducts.map((product) => ({
              id: product.id,
              name: product.name,
              price: product.price,
              imageUrl: product.imageUrl,
              onAddToCart: handleAddToCart,
              onClick: handleProductClick,
            }))}
          />

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex justify-center items-center gap-2 mt-8">
              <Button
                variant="secondary"
                size="sm"
                onClick={() => setCurrentPage((prev) => Math.max(1, prev - 1))}
                disabled={currentPage === 1}
                aria-label="Previous page"
              >
                Previous
              </Button>

              <div className="flex gap-1">
                {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => {
                  // Show first page, last page, current page, and pages around current
                  const showPage =
                    page === 1 ||
                    page === totalPages ||
                    (page >= currentPage - 1 && page <= currentPage + 1);

                  if (!showPage) {
                    // Show ellipsis
                    if (page === currentPage - 2 || page === currentPage + 2) {
                      return (
                        <span
                          key={page}
                          className="px-3 py-2 text-amazon-medium-gray dark:text-amazon-light-gray"
                        >
                          ...
                        </span>
                      );
                    }
                    return null;
                  }

                  return (
                    <Button
                      key={page}
                      variant={currentPage === page ? 'primary' : 'secondary'}
                      size="sm"
                      onClick={() => setCurrentPage(page)}
                      aria-label={`Go to page ${page}`}
                      aria-current={currentPage === page ? 'page' : undefined}
                    >
                      {page}
                    </Button>
                  );
                })}
              </div>

              <Button
                variant="secondary"
                size="sm"
                onClick={() => setCurrentPage((prev) => Math.min(totalPages, prev + 1))}
                disabled={currentPage === totalPages}
                aria-label="Next page"
              >
                Next
              </Button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default HomePage;
