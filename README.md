# Supermarket Store API

Base URL: `http://localhost:8081`

## Endpoints

### Categories

| Method | Path |
| --- | --- |
| GET | `/api/categories` |
| GET | `/api/categories/{id}` |
| POST | `/api/categories` |
| PUT | `/api/categories/{id}` |
| DELETE | `/api/categories/{id}` |

### Products

| Method | Path |
| --- | --- |
| GET | `/api/products` |
| GET | `/api/products/{id}` |
| GET | `/api/products/category/{categoryId}` |
| POST | `/api/products` |
| PUT | `/api/products/{id}` |
| DELETE | `/api/products/{id}` |

`GET /api/products` accepts the optional `activeOnly` query parameter and defaults to `true`.
Deleting a product deactivates it.

### Stock

| Method | Path |
| --- | --- |
| GET | `/api/stock` |
| GET | `/api/stock/low` |
| GET | `/api/stock/product/{productId}` |
| PUT | `/api/stock` |

`PUT /api/stock` creates or updates a product's stock record.

### Carts

| Method | Path |
| --- | --- |
| POST | `/api/carts` |
| GET | `/api/carts/{cartToken}` |
| POST | `/api/carts/{cartToken}/items` |
| PUT | `/api/carts/{cartToken}/items/{productId}` |
| DELETE | `/api/carts/{cartToken}/items/{productId}` |
| POST | `/api/carts/{cartToken}/checkout` |

Create a cart first; its response contains the `cartToken` used by the other cart endpoints.
Checkout creates an order and invoice.

### Orders

| Method | Path |
| --- | --- |
| GET | `/api/orders` |
| GET | `/api/orders/{id}` |
| GET | `/api/orders/number/{orderNumber}` |
| PATCH | `/api/orders/{id}/status` |

### Invoices

| Method | Path |
| --- | --- |
| GET | `/api/invoices` |
| GET | `/api/invoices/{id}` |
| GET | `/api/invoices/number/{invoiceNumber}` |
| GET | `/api/invoices/order/{orderId}` |
| PATCH | `/api/invoices/{id}/payment` |

Invoice payment-status updates are for demo bookkeeping only; no payment provider is integrated.
