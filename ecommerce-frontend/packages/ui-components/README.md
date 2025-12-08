# UI Components Library

A comprehensive UI component library for the e-commerce platform, built with React, TypeScript, and Tailwind CSS.

## Features

- **Atomic Design System**: Components organized into atoms, molecules, and organisms
- **Amazon-Inspired Design**: Follows Amazon's design language with custom color palette
- **Responsive Design**: Mobile-first approach with breakpoints for all screen sizes
- **Dark Mode Support**: Full dark mode theming with smooth transitions
- **Accessibility**: ARIA labels, keyboard navigation, and screen reader support
- **TypeScript**: Fully typed components with comprehensive interfaces

## Design System

### Colors

#### Light Mode
- **Primary**: Amazon Orange (#FF9900)
- **Background**: White (#FFFFFF)
- **Text**: Dark Gray (#111111)
- **Secondary Text**: Medium Gray (#666666)
- **Borders**: Light Gray (#F3F3F3)

#### Dark Mode
- **Primary**: Amazon Orange (#FF9900)
- **Background**: Dark Blue (#131A22)
- **Secondary Background**: Blue (#232F3E)
- **Text**: Light Gray (#F3F3F3)
- **Secondary Text**: Medium Gray (#666666)

### Spacing Scale
- 1: 4px
- 2: 8px
- 3: 12px
- 4: 16px
- 6: 24px
- 8: 32px
- 12: 48px
- 16: 64px

### Typography
- Font Family: Amazon Ember, Arial, sans-serif
- Font Sizes: 12px, 14px, 16px, 18px, 24px, 32px, 48px
- Font Weights: 400 (regular), 500 (medium), 700 (bold)

### Border Radius
- Small: 4px (buttons, inputs)
- Medium: 8px (cards)
- Large: 12px (modals)

## Responsive Breakpoints

- **Mobile**: < 640px (sm)
- **Tablet**: 640px - 768px (md)
- **Desktop**: 768px - 1024px (lg)
- **Large Desktop**: 1024px - 1280px (xl)
- **Extra Large**: > 1280px (2xl)

## Components

### Atoms

#### Button
```tsx
<Button variant="primary" size="md" isLoading={false}>
  Click Me
</Button>
```

Props:
- `variant`: 'primary' | 'secondary'
- `size`: 'sm' | 'md' | 'lg'
- `isLoading`: boolean
- All standard button HTML attributes

#### Input
```tsx
<Input 
  label="Email" 
  error="Invalid email" 
  helperText="Enter your email address"
/>
```

Props:
- `label`: string (optional)
- `error`: string (optional)
- `helperText`: string (optional)
- All standard input HTML attributes

#### Card
```tsx
<Card hoverable onClick={() => {}}>
  <div>Card content</div>
</Card>
```

Props:
- `hoverable`: boolean
- `onClick`: function (optional)
- `className`: string (optional)

#### Badge
```tsx
<Badge variant="success">Paid</Badge>
```

Props:
- `variant`: 'success' | 'warning' | 'error' | 'info'
- `className`: string (optional)

#### Spinner
```tsx
<Spinner size="md" />
```

Props:
- `size`: 'sm' | 'md' | 'lg'
- `className`: string (optional)

### Molecules

#### SearchBar
```tsx
<SearchBar 
  onSearch={(query) => console.log(query)} 
  placeholder="Search products..."
/>
```

#### ProductCard
```tsx
<ProductCard
  id="1"
  name="Product Name"
  price={29.99}
  imageUrl="/image.jpg"
  onAddToCart={(id) => {}}
  onClick={(id) => {}}
/>
```

#### CartItem
```tsx
<CartItem
  id="1"
  name="Product Name"
  price={29.99}
  quantity={2}
  imageUrl="/image.jpg"
  onUpdateQuantity={(id, qty) => {}}
  onRemove={(id) => {}}
/>
```

### Organisms

#### ProductGrid
```tsx
<ProductGrid products={productArray} />
```

Responsive grid that displays:
- 1 column on mobile
- 2 columns on small tablets
- 3 columns on tablets
- 4 columns on desktop
- 5 columns on large desktop

#### CartSummary
```tsx
<CartSummary
  subtotal={100}
  tax={10}
  shipping={5}
  total={115}
  onCheckout={() => {}}
/>
```

#### OrderHistory
```tsx
<OrderHistory
  orders={orderArray}
  onOrderClick={(orderId) => {}}
/>
```

## Dark Mode Implementation

### Using Theme Context

```tsx
import { ThemeProvider, useTheme } from '../context/ThemeContext';

// Wrap your app
<ThemeProvider>
  <App />
</ThemeProvider>

// Use in components
const { theme, toggleTheme } = useTheme();
```

### Theme Toggle Component

```tsx
import { ThemeToggle } from '../components/ThemeToggle';

<ThemeToggle />
```

## Accessibility Features

All components include:
- ARIA labels and roles
- Keyboard navigation support
- Focus indicators
- Screen reader support
- Semantic HTML
- Color contrast compliance

## Usage Example

```tsx
import { 
  Button, 
  Input, 
  Card, 
  ProductGrid 
} from '@ecommerce/ui-components';

function MyComponent() {
  return (
    <Card>
      <Input label="Search" />
      <ProductGrid products={products} />
      <Button variant="primary">Submit</Button>
    </Card>
  );
}
```

## Development

### Running Tests
```bash
npm test
```

### Building
```bash
npm run build
```

### Linting
```bash
npm run lint
```
