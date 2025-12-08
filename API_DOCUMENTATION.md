# API Documentation - E-commerce Microservices Platform

Complete API reference for all microservices in the e-commerce platform.

## Table of Contents

1. [Product Service API](#product-service-api)
2. [Order Service API](#order-service-api)
3. [Inventory Service API](#inventory-service-api)
4. [Payment Service API](#payment-service-api)
5. [Notification Service API](#notification-service-api)
6. [Common Patterns](#common-patterns)
7. [Error Handling](#error-handling)
8. [Authentication](#authentication)

---

## Product Service API

**Base URL**: `http://localhost:8081` (local) or `http://<alb-dns>/api` (AWS)

### Get All Products

Retrieve a paginated list of all products.

```http
GET /api/products?page=0&size=20&sort=name,asc
```

**Query Parameters:**
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)
- `sort` (optional): Sort field and direction (e.g., `name,asc`, `price,desc`)

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Laptop Pro 15",
      "description": "High-performance laptop with 16GB RAM",
      "price": 1299.99,
      "categoryId": 1,
      "categoryName": "Electronics",
      "imageUrl": "https://example.com/laptop.jpg",
      "createdAt": "2024-01-15T10:30:00Z",
      "updatedAt": "2024-01-15T10:30:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 100,
  "totalPages": 5
}
```

### Get Product by ID

Retrieve detailed information about a specific product.

```http
GET /api/products/{id}
```

**Path Parameters:**
- `id`: Product ID (Long)

**Response:**
```json
{
  "id": 1,
  "name": "Laptop Pro 15",
  "description": "High-performance laptop with 16GB RAM and 512GB SSD",
  "price": 1299.99,
  "categoryId": 1,
  "categoryName": "Electronics",
  "imageUrl": "https://example.com/laptop.jpg",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `404 Not Found`: Product not found

### Search Products

Search products by name or description.

```http
GET /api/products/search?q=laptop&page=0&size=20
```

**Query Parameters:**
- `q` (required): Search query string
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Laptop Pro 15",
      "description": "High-performance laptop",
      "price": 1299.99,
      "categoryId": 1,
      "categoryName": "Electronics"
    }
  ],
  "totalElements": 5
}
```

### Filter Products by Category

Get products belonging to a specific category.

```http
GET /api/products/category/{categoryId}?page=0&size=20
```

**Path Parameters:**
- `categoryId`: Category ID (Long)

**Response:** Same format as Get All Products

### Get All Categories

Retrieve all product categories.

```http
GET /api/categories
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic devices and accessories",
    "createdAt": "2024-01-01T00:00:00Z"
  },
  {
    "id": 2,
    "name": "Clothing",
    "description": "Apparel and fashion items",
    "createdAt": "2024-01-01T00:00:00Z"
  }
]
```

### Create Product (Admin)

Create a new product.

```http
POST /api/products
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse with USB receiver",
  "price": 29.99,
  "categoryId": 1,
  "imageUrl": "https://example.com/mouse.jpg"
}
```

**Response:**
```json
{
  "id": 101,
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse with USB receiver",
  "price": 29.99,
  "categoryId": 1,
  "categoryName": "Electronics",
  "imageUrl": "https://example.com/mouse.jpg",
  "createdAt": "2024-01-20T14:30:00Z",
  "updatedAt": "2024-01-20T14:30:00Z"
}
```

**Error Responses:**
- `400 Bad Request`: Invalid product data
- `404 Not Found`: Category not found

### Update Product (Admin)

Update an existing product.

```http
PUT /api/products/{id}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Wireless Mouse Pro",
  "description": "Updated description",
  "price": 34.99,
  "categoryId": 1,
  "imageUrl": "https://example.com/mouse-pro.jpg"
}
```

**Response:** Updated product object

**Error Responses:**
- `404 Not Found`: Product not found
- `400 Bad Request`: Invalid product data

### Delete Product (Admin)

Delete a product.

```http
DELETE /api/products/{id}
```

**Response:**
- `204 No Content`: Product deleted successfully

**Error Responses:**
- `404 Not Found`: Product not found

---

## Order Service API

**Base URL**: `http://localhost:8082` (local) or `http://<alb-dns>/api` (AWS)

### Get Customer Cart

Retrieve the shopping cart for a customer.

```http
GET /api/cart/{customerId}
```

**Path Parameters:**
- `customerId`: Customer ID (String)

**Response:**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Laptop Pro 15",
      "quantity": 1,
      "unitPrice": 1299.99,
      "subtotal": 1299.99,
      "addedAt": "2024-01-20T10:00:00Z"
    }
  ],
  "totalItems": 1,
  "totalAmount": 1299.99,
  "createdAt": "2024-01-20T10:00:00Z",
  "updatedAt": "2024-01-20T10:00:00Z"
}
```

### Add Item to Cart

Add a product to the shopping cart.

```http
POST /api/cart/{customerId}/items
Content-Type: application/json
```

**Request Body:**
```json
{
  "productId": 1,
  "quantity": 2
}
```

**Response:**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Laptop Pro 15",
      "quantity": 2,
      "unitPrice": 1299.99,
      "subtotal": 2599.98,
      "addedAt": "2024-01-20T10:00:00Z"
    }
  ],
  "totalItems": 2,
  "totalAmount": 2599.98
}
```

**Error Responses:**
- `404 Not Found`: Product not found
- `400 Bad Request`: Invalid quantity

### Update Cart Item

Update the quantity of an item in the cart.

```http
PUT /api/cart/{customerId}/items/{itemId}
Content-Type: application/json
```

**Request Body:**
```json
{
  "quantity": 3
}
```

**Response:** Updated cart object

**Error Responses:**
- `404 Not Found`: Cart item not found
- `400 Bad Request`: Invalid quantity

### Remove Item from Cart

Remove an item from the cart.

```http
DELETE /api/cart/{customerId}/items/{itemId}
```

**Response:** Updated cart object

**Error Responses:**
- `404 Not Found`: Cart item not found

### Create Order

Create an order from the customer's cart.

```http
POST /api/orders
Content-Type: application/json
```

**Request Body:**
```json
{
  "customerId": "customer-123",
  "shippingAddress": {
    "street": "123 Main St",
    "city": "San Francisco",
    "state": "CA",
    "zipCode": "94102",
    "country": "USA"
  },
  "billingAddress": {
    "street": "123 Main St",
    "city": "San Francisco",
    "state": "CA",
    "zipCode": "94102",
    "country": "USA"
  }
}
```

**Response:**
```json
{
  "id": 1001,
  "customerId": "customer-123",
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Laptop Pro 15",
      "quantity": 2,
      "unitPrice": 1299.99,
      "subtotal": 2599.98
    }
  ],
  "totalAmount": 2599.98,
  "status": "PENDING",
  "shippingAddress": { ... },
  "billingAddress": { ... },
  "createdAt": "2024-01-20T11:00:00Z",
  "updatedAt": "2024-01-20T11:00:00Z"
}
```

**Error Responses:**
- `400 Bad Request`: Empty cart or invalid address
- `404 Not Found`: Customer cart not found

### Get Customer Order History

Retrieve all orders for a customer.

```http
GET /api/orders/{customerId}?page=0&size=20
```

**Response:**
```json
{
  "content": [
    {
      "id": 1001,
      "customerId": "customer-123",
      "totalAmount": 2599.98,
      "status": "PAID",
      "itemCount": 2,
      "createdAt": "2024-01-20T11:00:00Z",
      "updatedAt": "2024-01-20T11:05:00Z"
    }
  ],
  "totalElements": 10,
  "totalPages": 1
}
```

### Get Order Details

Retrieve detailed information about a specific order.

```http
GET /api/orders/{orderId}
```

**Response:**
```json
{
  "id": 1001,
  "customerId": "customer-123",
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Laptop Pro 15",
      "quantity": 2,
      "unitPrice": 1299.99,
      "subtotal": 2599.98
    }
  ],
  "totalAmount": 2599.98,
  "status": "PAID",
  "shippingAddress": { ... },
  "billingAddress": { ... },
  "createdAt": "2024-01-20T11:00:00Z",
  "updatedAt": "2024-01-20T11:05:00Z"
}
```

**Order Status Values:**
- `PENDING`: Order created, awaiting payment
- `PAID`: Payment successful
- `FAILED`: Payment failed
- `CANCELLED`: Order cancelled

---

## Inventory Service API

**Base URL**: `http://localhost:8083` (local) or `http://<alb-dns>/api` (AWS)

### Get Product Stock Level

Retrieve current stock information for a product.

```http
GET /api/inventory/{productId}
```

**Response:**
```json
{
  "id": 1,
  "productId": 1,
  "availableQuantity": 50,
  "reservedQuantity": 5,
  "totalQuantity": 55,
  "lowStockThreshold": 10,
  "isLowStock": false,
  "updatedAt": "2024-01-20T12:00:00Z"
}
```

**Error Responses:**
- `404 Not Found`: Inventory record not found

### Update Stock Level (Admin)

Update the stock level for a product.

```http
PUT /api/inventory/{productId}
Content-Type: application/json
```

**Request Body:**
```json
{
  "quantity": 100,
  "operation": "SET"
}
```

**Operation Types:**
- `SET`: Set absolute quantity
- `ADD`: Add to current quantity
- `SUBTRACT`: Subtract from current quantity

**Response:** Updated inventory object

**Error Responses:**
- `404 Not Found`: Product not found
- `400 Bad Request`: Invalid quantity or operation

### Reserve Inventory

Reserve inventory for an order (internal use).

```http
POST /api/inventory/reserve
Content-Type: application/json
```

**Request Body:**
```json
{
  "orderId": 1001,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

**Response:**
```json
{
  "reservationId": "res-12345",
  "orderId": 1001,
  "items": [
    {
      "productId": 1,
      "quantity": 2,
      "reserved": true
    }
  ],
  "expiresAt": "2024-01-20T13:00:00Z"
}
```

**Error Responses:**
- `400 Bad Request`: Insufficient stock
- `404 Not Found`: Product not found

### Release Reserved Inventory

Release previously reserved inventory (internal use).

```http
POST /api/inventory/release
Content-Type: application/json
```

**Request Body:**
```json
{
  "orderId": 1001
}
```

**Response:**
```json
{
  "orderId": 1001,
  "released": true,
  "releasedAt": "2024-01-20T12:30:00Z"
}
```

---

## Payment Service API

**Base URL**: `http://localhost:8084` (local) or `http://<alb-dns>/api` (AWS)

### Process Payment

Process a payment for an order.

```http
POST /api/payments
Content-Type: application/json
```

**Request Body:**
```json
{
  "orderId": 1001,
  "amount": 2599.98,
  "paymentMethod": "CREDIT_CARD",
  "cardDetails": {
    "cardNumber": "4111111111111111",
    "expiryMonth": 12,
    "expiryYear": 2025,
    "cvv": "123",
    "cardholderName": "John Doe"
  }
}
```

**Payment Methods:**
- `CREDIT_CARD`
- `DEBIT_CARD`
- `PAYPAL`
- `BANK_TRANSFER`

**Response:**
```json
{
  "id": 5001,
  "orderId": 1001,
  "amount": 2599.98,
  "status": "PROCESSING",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "txn-abc123",
  "createdAt": "2024-01-20T11:05:00Z",
  "updatedAt": "2024-01-20T11:05:00Z"
}
```

**Payment Status Values:**
- `PROCESSING`: Payment is being processed
- `SUCCESS`: Payment successful
- `FAILED`: Payment failed

**Note:** This is a simulation service. Payments randomly succeed or fail for testing purposes.

### Get Payment Status

Retrieve the status of a payment.

```http
GET /api/payments/{paymentId}
```

**Response:**
```json
{
  "id": 5001,
  "orderId": 1001,
  "amount": 2599.98,
  "status": "SUCCESS",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "txn-abc123",
  "processedAt": "2024-01-20T11:05:05Z",
  "createdAt": "2024-01-20T11:05:00Z",
  "updatedAt": "2024-01-20T11:05:05Z"
}
```

### Get Payments for Order

Retrieve all payment attempts for an order.

```http
GET /api/payments/order/{orderId}
```

**Response:**
```json
[
  {
    "id": 5001,
    "orderId": 1001,
    "amount": 2599.98,
    "status": "SUCCESS",
    "paymentMethod": "CREDIT_CARD",
    "transactionId": "txn-abc123",
    "createdAt": "2024-01-20T11:05:00Z"
  }
]
```

---

## Notification Service API

**Base URL**: `http://localhost:8085` (local) or `http://<alb-dns>/api` (AWS)

### Get Customer Notifications

Retrieve all notifications for a customer.

```http
GET /api/notifications/{customerId}?page=0&size=20
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "customerId": "customer-123",
      "type": "ORDER_CONFIRMATION",
      "subject": "Order Confirmation - Order #1001",
      "message": "Your order has been confirmed and is being processed.",
      "status": "SENT",
      "sentAt": "2024-01-20T11:00:05Z",
      "createdAt": "2024-01-20T11:00:00Z"
    }
  ],
  "totalElements": 5
}
```

**Notification Types:**
- `ORDER_CONFIRMATION`: Order created
- `PAYMENT_SUCCESS`: Payment successful
- `PAYMENT_FAILURE`: Payment failed
- `LOW_STOCK_ALERT`: Low stock warning (admin)
- `INVENTORY_UPDATE`: Stock level changed (admin)

### Get Notification Details

Retrieve details of a specific notification.

```http
GET /api/notifications/{notificationId}
```

**Response:**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "type": "ORDER_CONFIRMATION",
  "subject": "Order Confirmation - Order #1001",
  "message": "Your order has been confirmed and is being processed.",
  "status": "SENT",
  "channel": "EMAIL",
  "recipient": "customer@example.com",
  "sentAt": "2024-01-20T11:00:05Z",
  "createdAt": "2024-01-20T11:00:00Z"
}
```

---

## Common Patterns

### Pagination

All list endpoints support pagination:

```http
GET /api/products?page=0&size=20&sort=name,asc
```

**Parameters:**
- `page`: Zero-based page number
- `size`: Number of items per page
- `sort`: Sort field and direction (comma-separated)

**Response Format:**
```json
{
  "content": [ ... ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": {
      "sorted": true,
      "unsorted": false
    }
  },
  "totalElements": 100,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

### Filtering

Some endpoints support filtering:

```http
GET /api/products?category=Electronics&minPrice=100&maxPrice=1000
```

### Sorting

Specify sort order using the `sort` parameter:

```http
GET /api/products?sort=price,desc&sort=name,asc
```

---

## Error Handling

### Standard Error Response

All errors follow a consistent format:

```json
{
  "timestamp": "2024-01-20T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product with ID 999 not found",
  "path": "/api/products/999",
  "correlationId": "abc-123-def-456"
}
```

### HTTP Status Codes

| Code | Meaning | Usage |
|------|---------|-------|
| 200 | OK | Successful GET, PUT, PATCH |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Invalid request data |
| 401 | Unauthorized | Authentication required |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Resource conflict (e.g., duplicate) |
| 500 | Internal Server Error | Server error |
| 503 | Service Unavailable | Service temporarily unavailable |

### Validation Errors

Validation errors include field-level details:

```json
{
  "timestamp": "2024-01-20T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "price",
      "message": "Price must be greater than 0",
      "rejectedValue": -10
    },
    {
      "field": "name",
      "message": "Name is required",
      "rejectedValue": null
    }
  ]
}
```

---

## Authentication

### Current Implementation

The current implementation does not include authentication for simplicity. All endpoints are publicly accessible.

### Future Implementation

For production deployment, implement:

1. **JWT Authentication**: Token-based authentication
2. **OAuth 2.0**: Third-party authentication
3. **API Keys**: Service-to-service authentication
4. **Role-Based Access Control (RBAC)**: Admin vs. customer permissions

**Example with JWT:**

```http
GET /api/products
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Rate Limiting

### Current Implementation

No rate limiting is currently implemented.

### Recommended Implementation

For production:

- **Per User**: 100 requests per minute
- **Per IP**: 1000 requests per minute
- **Admin Endpoints**: 50 requests per minute

**Rate Limit Headers:**
```http
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1642684800
```

---

## Versioning

### Current Version

All APIs are currently version 1 (implicit).

### Future Versioning Strategy

Use URL versioning for major changes:

```http
GET /api/v1/products
GET /api/v2/products
```

Or header versioning:

```http
GET /api/products
Accept: application/vnd.ecommerce.v2+json
```

---

## Testing the APIs

### Using cURL

```bash
# Get all products
curl http://localhost:8081/api/products

# Create an order
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":"customer-123","shippingAddress":{...}}'

# Process payment
curl -X POST http://localhost:8084/api/payments \
  -H "Content-Type: application/json" \
  -d '{"orderId":1001,"amount":100.00,"paymentMethod":"CREDIT_CARD"}'
```

### Using Postman

Import the Postman collection (if available) or create requests manually using the endpoints documented above.

### Using HTTPie

```bash
# Get all products
http GET localhost:8081/api/products

# Add item to cart
http POST localhost:8082/api/cart/customer-123/items \
  productId:=1 quantity:=2
```

---

## Support

For API issues or questions:
- Check service logs: `docker-compose logs -f <service-name>`
- Review error responses for correlation IDs
- Consult the [Troubleshooting Guide](TROUBLESHOOTING.md)

---

**Last Updated**: January 2024
