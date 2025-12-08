import React, { createContext, useContext, useReducer, ReactNode } from 'react';
import { Product, Category } from '@ecommerce/shared-types';

// Normalized state structure for products
interface NormalizedProducts {
  byId: Record<string, Product>;
  allIds: string[];
}

// State interface
interface ProductsState {
  products: NormalizedProducts;
  categories: Category[];
  selectedCategory: string | null;
  searchQuery: string;
  loading: boolean;
  error: string | null;
}

// Action types
type ProductsAction =
  | { type: 'SET_PRODUCTS'; payload: Product[] }
  | { type: 'SET_PRODUCT'; payload: Product }
  | { type: 'SET_CATEGORIES'; payload: Category[] }
  | { type: 'SET_SELECTED_CATEGORY'; payload: string | null }
  | { type: 'SET_SEARCH_QUERY'; payload: string }
  | { type: 'SET_LOADING'; payload: boolean }
  | { type: 'SET_ERROR'; payload: string | null }
  | { type: 'CLEAR_PRODUCTS' };

// Context interface
interface ProductsContextType {
  state: ProductsState;
  dispatch: React.Dispatch<ProductsAction>;
}

// Initial state
const initialState: ProductsState = {
  products: {
    byId: {},
    allIds: [],
  },
  categories: [],
  selectedCategory: null,
  searchQuery: '',
  loading: false,
  error: null,
};

// Helper function to normalize products
const normalizeProducts = (products: Product[]): NormalizedProducts => {
  const byId: Record<string, Product> = {};
  const allIds: string[] = [];

  products.forEach((product) => {
    byId[product.id] = product;
    allIds.push(product.id);
  });

  return { byId, allIds };
};

// Reducer function with proper state normalization
const productsReducer = (state: ProductsState, action: ProductsAction): ProductsState => {
  switch (action.type) {
    case 'SET_PRODUCTS':
      return {
        ...state,
        products: normalizeProducts(action.payload),
        loading: false,
        error: null,
      };
    case 'SET_PRODUCT':
      return {
        ...state,
        products: {
          byId: {
            ...state.products.byId,
            [action.payload.id]: action.payload,
          },
          allIds: state.products.allIds.includes(action.payload.id)
            ? state.products.allIds
            : [...state.products.allIds, action.payload.id],
        },
        loading: false,
        error: null,
      };
    case 'SET_CATEGORIES':
      return {
        ...state,
        categories: action.payload,
        loading: false,
        error: null,
      };
    case 'SET_SELECTED_CATEGORY':
      return {
        ...state,
        selectedCategory: action.payload,
      };
    case 'SET_SEARCH_QUERY':
      return {
        ...state,
        searchQuery: action.payload,
      };
    case 'SET_LOADING':
      return {
        ...state,
        loading: action.payload,
      };
    case 'SET_ERROR':
      return {
        ...state,
        error: action.payload,
        loading: false,
      };
    case 'CLEAR_PRODUCTS':
      return {
        ...state,
        products: {
          byId: {},
          allIds: [],
        },
      };
    default:
      return state;
  }
};

// Create context
const ProductsContext = createContext<ProductsContextType | undefined>(undefined);

// Custom hook to use products context
export const useProductsContext = () => {
  const context = useContext(ProductsContext);
  if (!context) {
    throw new Error('useProductsContext must be used within a ProductsProvider');
  }
  return context;
};

// Provider component
interface ProductsProviderProps {
  children: ReactNode;
}

export const ProductsProvider: React.FC<ProductsProviderProps> = ({ children }) => {
  const [state, dispatch] = useReducer(productsReducer, initialState);

  return (
    <ProductsContext.Provider value={{ state, dispatch }}>
      {children}
    </ProductsContext.Provider>
  );
};
