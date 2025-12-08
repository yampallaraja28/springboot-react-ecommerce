import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Button } from '@ecommerce/ui-components';

const Header: React.FC = () => {
  const navigate = useNavigate();

  return (
    <header className="bg-amazon-blue text-white shadow-md">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between py-4">
          {/* Logo */}
          <Link to="/" className="text-2xl font-bold hover:text-amazon-orange transition-colors">
            E-commerce
          </Link>

          {/* Navigation */}
          <nav className="hidden md:flex items-center space-x-6">
            <Link
              to="/"
              className="hover:text-amazon-orange transition-colors font-medium"
            >
              Products
            </Link>
            <Link
              to="/orders"
              className="hover:text-amazon-orange transition-colors font-medium"
            >
              Orders
            </Link>
          </nav>

          {/* Cart Button */}
          <div className="flex items-center space-x-4">
            <Button
              variant="primary"
              size="sm"
              onClick={() => navigate('/cart')}
            >
              Cart
            </Button>
          </div>
        </div>

        {/* Mobile Navigation */}
        <nav className="md:hidden flex items-center space-x-4 pb-4">
          <Link
            to="/"
            className="hover:text-amazon-orange transition-colors font-medium"
          >
            Products
          </Link>
          <Link
            to="/orders"
            className="hover:text-amazon-orange transition-colors font-medium"
          >
            Orders
          </Link>
        </nav>
      </div>
    </header>
  );
};

export default Header;
