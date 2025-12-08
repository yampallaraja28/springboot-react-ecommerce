import React from 'react';
import { AppRoutes } from './routes';
import { ThemeProvider, ProductsProvider, CartProvider, UserProvider } from './context';

function App() {
  return (
    <ThemeProvider>
      <UserProvider>
        <ProductsProvider>
          <CartProvider>
            <AppRoutes />
          </CartProvider>
        </ProductsProvider>
      </UserProvider>
    </ThemeProvider>
  );
}

export default App;
