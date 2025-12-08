# E-commerce Frontend

A production-ready React application demonstrating advanced frontend engineering practices with TypeScript, modern React patterns, and comprehensive testing strategies.

## React.js Features Implemented

### 1. **Modern React Architecture**

#### Component Patterns
- **Functional Components**: 100% functional components with hooks
- **Atomic Design**: Organized component hierarchy (Atoms → Molecules → Organisms → Pages)
- **Component Composition**: Reusable, composable components with proper prop interfaces
- **Higher-Order Components**: Cross-cutting concerns and shared behavior
- **Render Props Pattern**: Flexible component logic sharing

#### Custom Hooks
- `useApi` - Generic data fetching with loading, error, and caching states
- `useProducts` - Product catalog management and search
- `useCart` - Shopping cart operations and state management
- `useOrders` - Order history and order details fetching
- Custom hooks for business logic separation from UI

### 2. **State Management**

#### React Context API
- **ProductsContext**: Global product catalog state
- **CartContext**: Shopping cart state with persistence
- **UserContext**: User authentication and profile state
- **ThemeContext**: Dark/light theme switching

#### State Management Patterns
- Context + useReducer for complex state logic
- State normalization for efficient data structures
- Optimistic UI updates for better UX
- Local storage integration for persistence

### 3. **Routing & Navigation**

#### React Router v6
- **Declarative Routing**: Route configuration with nested routes
- **Lazy Loading**: Code splitting with React.lazy() and Suspense
- **Protected Routes**: Authentication guards and route protection
- **Dynamic Routes**: Parameter-based routing (e.g., `/products/:id`)
- **Programmatic Navigation**: useNavigate hook for navigation
- **Route Guards**: Conditional rendering based on authentication

### 4. **Performance Optimization**

#### Code Splitting
- Route-based code splitting with React.lazy()
- Dynamic imports for heavy components
- Suspense boundaries with loading fallbacks

#### Memoization
- React.memo for component memoization
- useMemo for expensive computations
- useCallback for function reference stability

#### Bundle Optimization
- Tree shaking for minimal bundle size
- Asset optimization and compression
- Environment-specific builds

### 5. **TypeScript Integration**

#### Type Safety
- Strict TypeScript configuration
- Interface definitions for all props and state
- Generic types for reusable components
- Type inference for better DX
- Shared type definitions across packages

#### Type Organization
- Centralized type definitions in `shared-types` package
- API response types
- Component prop types
- Context state types

### 6. **Error Handling**

#### Error Boundaries
- React Error Boundary for catching component errors
- Graceful error fallback UI
- Error logging and reporting

#### API Error Handling
- Centralized error handling in API client
- User-friendly error messages
- Retry mechanisms for failed requests
- Loading and error states in UI

### 7. **Testing Strategy**

#### Unit Testing
- Jest + React Testing Library
- Component behavior testing
- Custom hook testing
- User interaction testing

#### Property-Based Testing
- fast-check for property-based tests
- Arbitrary data generators
- Testing component behavior across input ranges
- Validation of correctness properties

#### Integration Testing
- End-to-end user flow testing
- API integration testing with MSW (Mock Service Worker)
- Context provider testing

### 8. **Monorepo Architecture**

#### Workspace Packages
```
packages/
├── ui-components/     # Reusable component library
├── api-client/        # API integration layer
├── shared-types/      # TypeScript definitions
└── utils/             # Shared utilities
```

#### Benefits
- Code reusability across packages
- Independent versioning
- Clear separation of concerns
- Easier testing and maintenance

### 9. **Advanced React Patterns**

#### Compound Components
- Components that work together (e.g., Card with Card.Header, Card.Body)
- Shared state between related components

#### Controlled vs Uncontrolled Components
- Form inputs with controlled state
- Proper form handling with validation

#### Portal Pattern
- Modal dialogs rendered outside DOM hierarchy
- Tooltip and dropdown positioning

### 10. **Developer Experience**

#### Hot Module Replacement (HMR)
- Fast refresh during development
- State preservation on code changes

#### Code Quality Tools
- ESLint for code linting
- Prettier for code formatting
- TypeScript for type checking
- Pre-commit hooks (optional)

#### Build Tools
- CRACO for Create React App customization
- Webpack configuration optimization
- Environment variable management

## Project Structure

```
ecommerce-frontend/
├── packages/                    # Monorepo packages
│   ├── ui-components/          # Component library
│   │   ├── atoms/              # Basic components (Button, Input, Card)
│   │   ├── molecules/          # Composite components (SearchBar, ProductCard)
│   │   └── organisms/          # Complex components (ProductGrid, CartSummary)
│   ├── api-client/             # API integration
│   │   ├── client.ts           # Axios client configuration
│   │   └── services/           # API service modules
│   ├── shared-types/           # TypeScript types
│   │   ├── product.ts          # Product types
│   │   ├── cart.ts             # Cart types
│   │   └── order.ts            # Order types
│   └── utils/                  # Utilities
│       ├── formatters.ts       # Data formatting
│       ├── validators.ts       # Input validation
│       └── storage.ts          # Local storage helpers
├── src/
│   ├── components/             # App-specific components
│   │   ├── Layout.tsx          # Main layout wrapper
│   │   ├── Header.tsx          # Navigation header
│   │   ├── Footer.tsx          # Footer component
│   │   └── ErrorBoundary.tsx   # Error boundary
│   ├── pages/                  # Route components
│   │   ├── HomePage.tsx        # Product catalog
│   │   ├── ProductDetailPage.tsx
│   │   ├── CartPage.tsx
│   │   ├── CheckoutPage.tsx
│   │   ├── OrdersPage.tsx
│   │   └── OrderDetailPage.tsx
│   ├── hooks/                  # Custom hooks
│   │   ├── useApi.ts           # Generic API hook
│   │   ├── useProducts.ts      # Product operations
│   │   ├── useCart.ts          # Cart operations
│   │   └── useOrders.ts        # Order operations
│   ├── context/                # React Context
│   │   ├── ProductsContext.tsx # Product state
│   │   ├── CartContext.tsx     # Cart state
│   │   ├── UserContext.tsx     # User state
│   │   └── ThemeContext.tsx    # Theme state
│   ├── routes/                 # Routing configuration
│   │   └── index.tsx           # Route definitions
│   └── test-utils/             # Testing utilities
│       ├── arbitraries.ts      # fast-check generators
│       ├── factories.ts        # Test data factories
│       └── helpers.ts          # Test helpers
└── public/                     # Static assets
```

## Getting Started

### Prerequisites

- Node.js 16+ and npm
- Backend microservices running (see main project README)

### Installation

```bash
# Install dependencies
npm install

# Copy environment variables
cp .env.example .env

# Start development server
npm start
```

The application will be available at `http://localhost:3000`

### Available Scripts

```bash
npm start          # Start development server with HMR
npm build          # Production build with optimizations
npm test           # Run all tests
npm test -- --watch # Run tests in watch mode
npm run lint       # Lint code with ESLint
npm run format     # Format code with Prettier
```

## Key React Concepts Demonstrated

### 1. Component Lifecycle
- useEffect for side effects and data fetching
- Cleanup functions for subscriptions
- Dependency arrays for optimization

### 2. Event Handling
- Synthetic events
- Event delegation
- Form submission handling

### 3. Conditional Rendering
- Ternary operators
- Logical && operator
- Early returns

### 4. Lists and Keys
- Proper key usage in lists
- Dynamic list rendering
- List performance optimization

### 5. Forms
- Controlled components
- Form validation
- Submit handling

### 6. Refs
- useRef for DOM access
- Forward refs for component refs
- Ref callbacks

## Testing

### Unit Tests
```bash
npm test
```

### Property-Based Tests
Tests use fast-check to verify properties across many generated inputs:
- Cart management functionality
- API error handling consistency
- Order history display accuracy
- Tailwind styling consistency

### Test Coverage
```bash
npm test -- --coverage
```

## Environment Variables

Create a `.env` file based on `.env.example`:

```env
REACT_APP_API_BASE_URL=http://localhost:8080
REACT_APP_PRODUCT_SERVICE_URL=http://localhost:8081
REACT_APP_ORDER_SERVICE_URL=http://localhost:8082
REACT_APP_PAYMENT_SERVICE_URL=http://localhost:8084
```

## Build & Deployment

### Production Build
```bash
npm run build
```

Optimizations included:
- Minification and compression
- Code splitting by route
- Asset optimization
- Source maps for debugging

### Deployment
The build folder can be deployed to:
- AWS S3 + CloudFront
- Netlify
- Vercel
- Any static hosting service

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## License

Private - Part of E-commerce Microservices Platform
