import * as fc from 'fast-check';
import { render } from '@testing-library/react';
import { Button } from '../../packages/ui-components/src/atoms/Button';
import { Input } from '../../packages/ui-components/src/atoms/Input';
import { Card } from '../../packages/ui-components/src/atoms/Card';
import { Badge } from '../../packages/ui-components/src/atoms/Badge';

/**
 * **Feature: ecommerce-microservices-platform, Property 27: Tailwind CSS styling consistency**
 * **Validates: Requirements 12.8**
 * 
 * Property: For any UI component, styling should be applied using Tailwind CSS utility classes
 * with consistent design system patterns
 */

describe('Tailwind CSS Styling Consistency Property Tests', () => {
  // Helper function to check if element has Tailwind classes
  const hasTailwindClasses = (element: HTMLElement): boolean => {
    const className = element.className;
    // Check for common Tailwind patterns
    const tailwindPatterns = [
      /\b(bg|text|border|rounded|shadow|p|m|flex|grid|w|h)-/,
      /\b(hover|focus|active|disabled):/,
      /\bamazon-/,
    ];
    return tailwindPatterns.some(pattern => pattern.test(className));
  };

  // Helper to check for Amazon design system colors
  const hasAmazonColors = (element: HTMLElement): boolean => {
    const className = element.className;
    return /amazon-(orange|blue|dark-blue|success-green|warning-orange|error-red|light-gray|medium-gray|dark-gray)/.test(className);
  };

  // Helper to check for consistent spacing
  const hasConsistentSpacing = (element: HTMLElement): boolean => {
    const className = element.className;
    // Check for spacing scale: 1, 2, 3, 4, 6, 8, 12, 16
    return /\b(p|m|gap|space)-(1|2|3|4|6|8|12|16)\b/.test(className) || 
           !/(p|m|gap|space)-/.test(className); // or no spacing classes
  };

  test('Property 27.1: Button components use Tailwind classes consistently', () => {
    fc.assert(
      fc.property(
        fc.constantFrom('primary', 'secondary'),
        fc.constantFrom('sm', 'md', 'lg'),
        fc.boolean(),
        fc.string({ minLength: 1, maxLength: 20 }),
        (variant, size, isLoading, text) => {
          const { container } = render(
            <Button variant={variant as any} size={size as any} isLoading={isLoading}>
              {text}
            </Button>
          );
          
          const button = container.querySelector('button');
          expect(button).toBeTruthy();
          
          if (button) {
            // Should have Tailwind classes
            expect(hasTailwindClasses(button)).toBe(true);
            
            // Should have Amazon design system colors
            expect(hasAmazonColors(button)).toBe(true);
            
            // Should have consistent spacing
            expect(hasConsistentSpacing(button)).toBe(true);
            
            // Should have rounded corners (design system requirement)
            expect(button.className).toMatch(/rounded/);
            
            // Should have transition classes
            expect(button.className).toMatch(/transition/);
          }
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.2: Input components use Tailwind classes consistently', () => {
    fc.assert(
      fc.property(
        fc.option(fc.string({ minLength: 1, maxLength: 20 })),
        fc.option(fc.string({ minLength: 1, maxLength: 50 })),
        fc.option(fc.string({ minLength: 1, maxLength: 50 })),
        (label, error, helperText) => {
          const { container } = render(
            <Input 
              label={label ?? undefined} 
              error={error ?? undefined} 
              helperText={helperText ?? undefined}
            />
          );
          
          const input = container.querySelector('input');
          expect(input).toBeTruthy();
          
          if (input) {
            // Should have Tailwind classes
            expect(hasTailwindClasses(input)).toBe(true);
            
            // Should have border classes
            expect(input.className).toMatch(/border/);
            
            // Should have rounded corners
            expect(input.className).toMatch(/rounded/);
            
            // Should have focus ring
            expect(input.className).toMatch(/focus:ring/);
            
            // Should have consistent padding
            expect(input.className).toMatch(/p(x|y)?-/);
          }
          
          // Check error styling if error exists
          if (error) {
            const errorElement = container.querySelector('[role="alert"]');
            if (errorElement) {
              expect(errorElement.className).toMatch(/amazon-error-red/);
            }
          }
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.3: Card components use Tailwind classes consistently', () => {
    fc.assert(
      fc.property(
        fc.boolean(),
        fc.string({ minLength: 1, maxLength: 50 }),
        (hoverable, content) => {
          const { container } = render(
            <Card hoverable={hoverable}>
              <div>{content}</div>
            </Card>
          );
          
          const card = container.firstChild as HTMLElement;
          expect(card).toBeTruthy();
          
          if (card) {
            // Should have Tailwind classes
            expect(hasTailwindClasses(card)).toBe(true);
            
            // Should have background color
            expect(card.className).toMatch(/bg-white/);
            
            // Should have rounded corners
            expect(card.className).toMatch(/rounded/);
            
            // Should have shadow
            expect(card.className).toMatch(/shadow/);
            
            // Should have transition
            expect(card.className).toMatch(/transition/);
            
            // If hoverable, should have hover shadow
            if (hoverable) {
              expect(card.className).toMatch(/hover:shadow/);
            }
          }
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.4: Badge components use Amazon design system colors', () => {
    fc.assert(
      fc.property(
        fc.constantFrom('success', 'warning', 'error', 'info'),
        fc.string({ minLength: 1, maxLength: 20 }),
        (variant, text) => {
          const { container } = render(
            <Badge variant={variant as any}>{text}</Badge>
          );
          
          const badge = container.firstChild as HTMLElement;
          expect(badge).toBeTruthy();
          
          if (badge) {
            // Should have Tailwind classes
            expect(hasTailwindClasses(badge)).toBe(true);
            
            // Should have Amazon design system colors
            expect(hasAmazonColors(badge)).toBe(true);
            
            // Should have rounded corners
            expect(badge.className).toMatch(/rounded/);
            
            // Should have padding
            expect(badge.className).toMatch(/p(x|y)?-/);
            
            // Should have text color
            expect(badge.className).toMatch(/text-white/);
          }
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.5: All components follow consistent border radius pattern', () => {
    fc.assert(
      fc.property(
        fc.string({ minLength: 1, maxLength: 20 }),
        (text) => {
          const components = [
            render(<Button>{text}</Button>),
            render(<Input />),
            render(<Card><div>{text}</div></Card>),
            render(<Badge>{text}</Badge>),
          ];
          
          components.forEach(({ container }) => {
            const element = container.firstChild as HTMLElement;
            if (element) {
              // Should have rounded class (4px for buttons/inputs, 8px for cards)
              expect(element.className).toMatch(/rounded/);
            }
          });
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.6: All interactive components have focus states', () => {
    fc.assert(
      fc.property(
        fc.string({ minLength: 1, maxLength: 20 }),
        (text) => {
          const buttonRender = render(<Button>{text}</Button>);
          const inputRender = render(<Input />);
          
          const button = buttonRender.container.querySelector('button');
          const input = inputRender.container.querySelector('input');
          
          // Buttons should have focus ring
          if (button) {
            expect(button.className).toMatch(/focus:(ring|outline)/);
          }
          
          // Inputs should have focus ring
          if (input) {
            expect(input.className).toMatch(/focus:ring/);
          }
        }
      ),
      { numRuns: 100 }
    );
  });

  test('Property 27.7: All components use Amazon design system spacing scale', () => {
    fc.assert(
      fc.property(
        fc.string({ minLength: 1, maxLength: 20 }),
        (text) => {
          const components = [
            render(<Button>{text}</Button>),
            render(<Card><div>{text}</div></Card>),
            render(<Badge>{text}</Badge>),
          ];
          
          components.forEach(({ container }) => {
            const element = container.firstChild as HTMLElement;
            if (element) {
              // Should use consistent spacing scale
              expect(hasConsistentSpacing(element)).toBe(true);
            }
          });
        }
      ),
      { numRuns: 100 }
    );
  });
});
