# FreshMart Supermarket

FreshMart is a full-stack supermarket storefront proof of concept. It provides a customer-facing Angular experience backed by a Spring Boot REST API and a PostgreSQL relational database. The solution demonstrates product discovery, category browsing, stock-aware cart operations, order creation, and invoice generation.

> **Repository layout:** This workspace contains the Angular frontend. The Spring Boot backend is maintained on the [`feature/be` branch](https://github.com/ShruthiMeenakshi/supermarketDemo/tree/feature/be) of the project repository.

## Executive overview

| Area | Summary |
| --- | --- |
| Business purpose | Enable customers to browse grocery categories and products, build a cart, and place an order. |
| Customer experience | Responsive storefront with Home, Categories, Deals, Cart & Delivery, and About pages. |
| Operations | REST APIs support catalog and stock maintenance, order status updates, and invoice payment-status bookkeeping. |
| Transaction outcome | Checkout validates stock, decreases inventory, creates an order and order-line snapshots, issues an unpaid invoice, and closes the cart. |
| Architecture | Angular SPA → Spring Boot REST API → PostgreSQL. |

## Business workflows

### Customer purchase journey

1. **Discover the catalog.** The storefront loads categories and active products from the backend. Category selection filters the product list.
2. **Build a basket.** The first add-to-cart action creates a token-based cart. Adding, changing, or removing an item updates the backend cart.
3. **Validate availability.** The backend checks that the product is active and has a stock record, and prevents cart quantities from exceeding available inventory.
4. **Check out.** The backend revalidates stock within the checkout transaction, decrements inventory, creates an order and item snapshots, generates an invoice, and marks the cart as checked out.
5. **Manage fulfilment and billing records.** The API supports order status transitions and invoice payment-status updates for demonstration bookkeeping.

### Operational workflows

- **Catalog management:** Create and maintain categories and products. Product deletion is a soft deactivation so historical order snapshots remain meaningful.
- **Inventory management:** Create or update product stock and query low-stock records for replenishment.
- **Order management:** Review orders and advance valid orders through `PLACED`, `PROCESSING`, and `COMPLETED`, or cancel when permitted.
- **Invoice bookkeeping:** Review invoices and update payment status. This is not a payment-provider integration.

## Application pages

| Route | Purpose |
| --- | --- |
| `/` | Storefront landing page and featured active products. |
| `/categories` | Categories returned by the backend, with links to category-filtered products. |
| `/deals` | Active product listing with add-to-cart actions. |
| `/cart` | Cart quantity controls, delivery selections, totals, and checkout. |
| `/about` | Store information and brand content. |

## Solution architecture

```mermaid
flowchart LR
    Customer[Customer browser]
    Storefront[Angular 22 storefront<br/>localhost:4200]
    Api[Spring Boot REST API<br/>localhost:8081]
    Database[(PostgreSQL<br/>supermarket database)]

    Customer --> Storefront
    Storefront -->|/api through Angular dev proxy| Api
    Api -->|Spring Data JPA| Database
```

In development, the Angular server proxies `/api` requests to `http://localhost:8081`. The proxy avoids browser cross-origin restrictions. A production deployment must provide an equivalent reverse-proxy/API-host configuration.

## Technology and developer tools

| Layer | Technologies and tools | Role |
| --- | --- | --- |
| Frontend | Angular 22, TypeScript 6, SCSS, Angular Router, Signals, Angular `HttpClient`, RxJS | Responsive single-page storefront, routing, state, and REST communication. |
| Frontend toolchain | Node.js, npm 11, Angular CLI, Angular application builder | Dependency management, local development server, and production builds. |
| Backend | Java 25, Spring Boot 3.5.15, Spring Web, Spring Data JPA, Bean Validation, Spring Security | REST endpoints, validation, business services, persistence, and API access configuration. |
| Database | PostgreSQL | Relational catalog, inventory, cart, order, and invoice storage. |
| API documentation | SpringDoc OpenAPI | OpenAPI/Swagger integration supplied by the backend. |
| Backend build and tests | Maven Wrapper, Spring Boot Test, H2 test dependency | Reproducible backend build and test execution. |
| Development environment | Visual Studio Code, Git | Editing, local development, and source control. |

Spring Kafka is present as a backend dependency; event-driven workflows are not part of the current customer purchase flow.

## REST API capabilities

The backend base URL is `http://localhost:8081`. During frontend development, use the proxied `/api` path.

### Categories

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/categories` | List categories. |
| GET | `/api/categories/{id}` | Retrieve one category. |
| POST | `/api/categories` | Create a category. |
| PUT | `/api/categories/{id}` | Update a category. |
| DELETE | `/api/categories/{id}` | Delete a category. |

### Products

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/products?activeOnly=true` | List active products. `activeOnly` is optional and defaults to `true`. |
| GET | `/api/products/{id}` | Retrieve one product. |
| GET | `/api/products/category/{categoryId}` | List products in a category. |
| POST | `/api/products` | Create a product. |
| PUT | `/api/products/{id}` | Update a product. |
| DELETE | `/api/products/{id}` | Deactivate a product; it is not physically removed. |

### Stock

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/stock` | List stock records. |
| GET | `/api/stock/low` | List stock records at or below their reorder threshold. |
| GET | `/api/stock/product/{productId}` | Retrieve stock for a product. |
| PUT | `/api/stock` | Create or update a product's stock record. |

### Carts and checkout

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/carts` | Create a cart and return its `cartToken`. |
| GET | `/api/carts/{cartToken}` | Retrieve an open cart. |
| POST | `/api/carts/{cartToken}/items` | Add a product and quantity. |
| PUT | `/api/carts/{cartToken}/items/{productId}` | Set a cart item's quantity. |
| DELETE | `/api/carts/{cartToken}/items/{productId}` | Remove a cart item. |
| POST | `/api/carts/{cartToken}/checkout` | Validate stock and create the order and invoice. |

### Orders

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/orders` | List orders. |
| GET | `/api/orders/{id}` | Retrieve an order by database ID. |
| GET | `/api/orders/number/{orderNumber}` | Retrieve an order by order number. |
| PATCH | `/api/orders/{id}/status` | Advance or cancel an order, subject to valid transitions. |

### Invoices

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/invoices` | List invoices. |
| GET | `/api/invoices/{id}` | Retrieve an invoice by database ID. |
| GET | `/api/invoices/number/{invoiceNumber}` | Retrieve an invoice by invoice number. |
| GET | `/api/invoices/order/{orderId}` | Retrieve the invoice for an order. |
| PATCH | `/api/invoices/{id}/payment` | Update invoice payment bookkeeping status. |

The current frontend uses category and product reads, cart create/item operations, and checkout. Checkout creates order and invoice records on the backend. Stock, order administration, and invoice administration endpoints are available through the API but do not yet have dedicated frontend screens.

## Database schema

The backend uses PostgreSQL. JPA entities map to the following tables and relationships:

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : classifies
    PRODUCTS ||--o| STOCK : has
    CARTS ||--o{ CART_ITEMS : contains
    PRODUCTS ||--o{ CART_ITEMS : selected_as
    CUSTOMER_ORDERS ||--|{ ORDER_ITEMS : contains
    CUSTOMER_ORDERS ||--o| INVOICES : billed_by
```

| Table | Primary and key columns | Purpose and relationships |
| --- | --- | --- |
| `categories` | `id` PK; `name` unique, required; `description` | Product classification. One category can contain many products. |
| `products` | `id` PK; `sku` unique, required; `name`; `description`; `price` (`NUMERIC(12,2)`); `category_id` FK; `active`; `created_at`; `updated_at` | Sellable catalog items. Each product belongs to one category. Product deactivation is represented by `active = false`. |
| `stock` | `id` PK; `product_id` unique FK; `quantity`; `reorder_level`; `updated_at` | One stock record per product. `product_id` is unique, enforcing the one-to-one product/stock relationship. |
| `carts` | `id` PK; `cart_token` unique UUID; `status`; `created_at`; `updated_at` | Anonymous token-based shopping sessions. Status values: `OPEN`, `CHECKED_OUT`, `ABANDONED`. |
| `cart_items` | `id` PK; `cart_id` FK; `product_id` FK; `quantity`; `unit_price`; unique (`cart_id`, `product_id`) | Product lines belonging to a cart. The unit price is captured when the item is added. |
| `customer_orders` | `id` PK; `order_number` unique UUID; `status`; `total_amount`; `created_at` | Confirmed purchases. Status values: `PLACED`, `PROCESSING`, `COMPLETED`, `CANCELLED`. |
| `order_items` | `id` PK; `order_id` FK; `product_sku`; `product_name`; `quantity`; `unit_price` | Order-line snapshots. SKU and product name are copied into the order; there is intentionally no product FK on this table. |
| `invoices` | `id` PK; `invoice_number` unique UUID; `order_id` unique FK; `amount`; `payment_status`; `payment_reference`; `issued_at`; `paid_at` | One invoice per order. Payment status values: `UNPAID`, `PENDING`, `PAID`, `FAILED`, `REFUNDED`. |

**Relationship summary:** A category has many products; each product has at most one stock record; carts contain cart items; orders contain order-item snapshots; and each order has one invoice. Foreign keys and unique constraints are enforced by the JPA entities and PostgreSQL schema.

## Run locally

### Prerequisites

- Node.js and npm versions supported by Angular 22.
- Java 25 for the backend.
- PostgreSQL running locally.
- The backend repository/branch and this frontend workspace.

### 1. Prepare PostgreSQL

Create the application database if it does not already exist:

```powershell
psql -U postgres -c "CREATE DATABASE supermarket;"
```

The backend's default JDBC URL is `jdbc:postgresql://localhost:5432/supermarket`. Database credentials should be supplied locally through environment variables; do not commit credentials to source control.

### 2. Start the backend

From the root of the backend repository:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/supermarket"
$env:DB_USERNAME = "your-postgres-user"
$env:DB_PASSWORD = "your-local-password"
$env:SEED_DATA = "true"
.\mvnw.cmd spring-boot:run
```

The API listens on port `8081`. The backend uses `spring.jpa.hibernate.ddl-auto=update` to update the development schema from JPA entities.

### 3. Start the frontend

From this frontend workspace:

```powershell
npm ci
npm start
```

Open `http://localhost:4200`. The Angular development server routes `/api/**` to the backend at `http://localhost:8081` using [`proxy.conf.json`](./proxy.conf.json).

### Build and tests

```powershell
npm run build
```

The backend can be tested from its repository root with:

```powershell
.\mvnw.cmd test
```

The current Angular workspace does not define a test target or an end-to-end test runner.

## Configuration and operational notes

- **Database configuration:** `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` configure the backend connection. Keep credentials in local environment settings or an approved secret manager.
- **Catalog data:** The storefront displays records returned by the API. An empty category or product table results in an empty listing; create catalog records through the API or the backend's approved initialization process.
- **Stock is required for selling:** Cart operations require an active product with a stock record. Checkout checks inventory again and decrements it as part of order creation.
- **Delivery details:** The current checkout endpoint accepts only a cart token. Address and delivery schedule selections in the frontend are presentation-only and are not persisted by the backend.
- **Payment scope:** Invoice status updates are for demo bookkeeping. No payment gateway or real charge/refund processing is integrated.
- **Cart persistence:** The frontend holds its current cart token in application memory. Restoring an open cart after a browser refresh is not currently implemented.
- **Security scope:** The current backend configuration permits API requests without authentication. Add authentication, authorization, production database migrations, and deployment-specific CORS/reverse-proxy policies before exposing the service publicly.
