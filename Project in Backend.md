# Supermarket Store Backend

## Executive Summary

The Supermarket Store Backend provides a REST API for managing a supermarket product catalog,
inventory, guest shopping carts, orders, and invoices. It is built with Java and Spring Boot,
persists data in PostgreSQL, and includes a small sample catalog for demonstrations and local
development.

The primary business flow is: maintain products and inventory, create a guest cart, add products,
check out, reserve available inventory through a transactional stock deduction, create an order
and invoice, and update the order and invoice statuses as the transaction progresses.

> **Scope note:** Payment status is currently recorded for demonstration purposes only. No
> payment provider, customer account system, or production authentication flow is integrated.

## Project at a Glance

| Area | Current implementation |
| --- | --- |
| Application type | Spring Boot REST API |
| Runtime target | Java 25 |
| Framework | Spring Boot 3.5.15 |
| Database | PostgreSQL, database name `supermarket` by default |
| API base URL | `http://localhost:8081` |
| API documentation | Springdoc OpenAPI / Swagger UI / Postman / Bruno | 
| Automated tests | Spring Boot Test, MockMvc, and H2 |
| Sample data | Three categories, ten products, and associated stock |
| Customer model | Guest carts identified by a UUID cart token |

## Technology and Development Tools

| Tool or technology | Purpose | Usage status |
| --- | --- | --- |
| Java 25 | Application language and configured compiler target | Used by the project |
| Spring Boot 3.5.15 | Application startup, dependency injection, configuration, and web runtime | Used |
| Maven Wrapper (`mvnw.cmd`) | Reproducible dependency resolution, testing, packaging, and application launch | Used |
| Spring Web / Spring MVC | REST controllers and JSON request/response handling | Used |
| Jakarta Bean Validation | Validates request DTO fields before service processing | Used |
| Spring Data JPA and Hibernate | Object-relational mapping and repository-based persistence | Used |
| PostgreSQL JDBC driver | Connects the application to PostgreSQL | Used at runtime |
| PostgreSQL | Persistent application database | Primary database |
| H2 | In-memory relational database for automated tests | Test scope only |
| Spring Security | HTTP security integration | Included; current demo configuration permits all requests |
| Springdoc OpenAPI | Generates OpenAPI documentation and Swagger UI | Included |
| Lombok | Generates entity accessors and constructors at compile time | Used |
| Spring Boot DevTools | Local development restart support | Included for development |
| Spring Boot Actuator | Application operational endpoints, including health | Included |
| Spring Kafka | Kafka integration dependency | Present, but no current business workflow uses Kafka |
| Spring Boot Test, JUnit, MockMvc | Application-context and HTTP API integration tests | Test scope |
| pgAdmin 4 | PostgreSQL database administration and inspection | Local administration tool |
| Git | Source version control | Project repository |
| VS Code | Code editing and development environment | Workspace IDE |

## Application Architecture

```mermaid
flowchart LR
    FE[Frontend or API client] --> API[Spring MVC controllers]
    API --> DTO[Request validation and response DTOs]
    DTO --> SVC[Business services]
    SVC --> REPO[Spring Data JPA repositories]
    REPO --> ORM[Hibernate ORM]
    ORM --> DB[(PostgreSQL)]
    START[Application startup] --> SEED[Conditional demo-data seeder]
    SEED --> REPO
    ERR[Global exception handler] --> API
```

### Layer responsibilities

| Layer | Responsibility |
| --- | --- |
| Controllers | Define HTTP routes, accept validated requests, and return API responses |
| DTOs | Define explicit request and response shapes so persistence entities are not exposed directly |
| Services | Enforce catalog, cart, checkout, inventory, order, and invoice rules |
| Repositories | Provide persistence operations using Spring Data JPA |
| Entities | Map the business model to PostgreSQL tables and relationships |
| Configuration | Configure PostgreSQL, Hibernate, demo seeding, and the current demo security policy |
| Exception handling | Convert validation, missing-resource, and conflict errors into structured JSON responses |

## Business Workflow

### 1. Catalog and inventory setup

1. Create a category.
2. Create products and assign them to categories.
3. Create or update each product's stock quantity and reorder level.
4. Browse active products by category or list low-stock products for replenishment.

Product deletion is implemented as deactivation, preserving its record for existing cart and order
history.

### 2. Guest shopping

1. The frontend creates a cart with `POST /api/carts`.
2. The response includes both a numeric database `id` and a UUID `cartToken`.
3. The frontend uses the token to add, change, or remove cart items.
4. Cart responses include product details, unit prices, line totals, and the cart total.
5. Adding or changing quantities checks that a stock record exists and that the requested quantity
   does not exceed current stock.

The numeric cart ID is intended for cart lookup and administration. The UUID cart token is used by
the guest shopping flow.

### 3. Checkout and order creation

1. The frontend submits the cart token to the checkout endpoint.
2. The service verifies that the cart is open and not empty.
3. It rechecks that each product is active and has sufficient inventory.
4. Cart and stock rows are locked during checkout to prevent concurrent checkouts from overselling
   the same inventory.
5. The service deducts stock and calculates the order total in one database transaction.
6. It creates an order with product SKU, name, quantity, and price snapshots.
7. It creates a one-to-one invoice with an initial `UNPAID` status.
8. It marks the cart `CHECKED_OUT`.

If a checkout step fails, the transaction is rolled back rather than leaving a partially-created
order or partial stock deduction.

### 4. Fulfilment, payment status, and cancellation

- Order progression: `PLACED` to `PROCESSING` to `COMPLETED`.
- Orders may be cancelled from `PLACED` or `PROCESSING` when the invoice is not `PENDING` or `PAID`.
- Cancelling a permitted order restores its inventory quantities.
- Invoice progression: `UNPAID` to `PENDING`; `PENDING` to `PAID` or `FAILED`; `FAILED` to
  `PENDING`; and `PAID` to `REFUNDED`.
- Payment status and references are bookkeeping fields only. They do not represent a verified
  transaction with a payment processor.

## Database Model

### Relationship diagram

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : classifies
    PRODUCTS ||--o| STOCK : has_inventory
    CARTS ||--o{ CART_ITEMS : contains
    PRODUCTS ||--o{ CART_ITEMS : selected_as
    CUSTOMER_ORDERS ||--|{ ORDER_ITEMS : contains
    CUSTOMER_ORDERS ||--|| INVOICES : billed_by
```

`ORDER_ITEMS` intentionally stores a product SKU, product name, and unit-price snapshot rather
than a product foreign key. This preserves order history if the catalog later changes. A cart is
marked checked out during checkout, but the current schema does not store a direct cart-to-order
foreign key.

### Table catalog

| Table | Primary key | Key columns and constraints | Purpose |
| --- | --- | --- | --- |
| `categories` | `id` | `name` is unique; optional `description` | Product classification |
| `products` | `id` | Unique `sku`; required `category_id` foreign key; `price`; `active`; creation/update timestamps | Sellable catalog items and current price |
| `stock` | `id` | Unique `product_id` foreign key; `quantity`; `reorder_level`; update timestamp | Current inventory and replenishment threshold |
| `carts` | `id` | Unique UUID `cart_token`; `status`; creation/update timestamps | Guest shopping sessions |
| `cart_items` | `id` | `cart_id` and `product_id` foreign keys; unique cart/product pair; `quantity`; `unit_price` | Products and price snapshots held in a cart |
| `customer_orders` | `id` | Unique UUID `order_number`; `status`; `total_amount`; creation timestamp | Placed customer orders |
| `order_items` | `id` | `order_id` foreign key; SKU/name snapshots; `quantity`; `unit_price` | Immutable item details for an order |
| `invoices` | `id` | Unique UUID `invoice_number`; unique `order_id` foreign key; `amount`; `payment_status`; optional payment reference and paid timestamp | One invoice per order |

### Important data constraints

- Product SKUs, cart tokens, order numbers, and invoice numbers are unique.
- One stock record is allowed per product.
- A cart can contain a given product only once; subsequent adds increase its quantity.
- One invoice is allowed per order.
- Prices and monetary totals use decimal columns rather than floating-point database types.
- Hibernate is configured with `ddl-auto=update` for this demonstration. A production deployment
  should use versioned schema migrations.

## REST API

All routes use the base URL `http://localhost:8081`.

| Area | Method and path | Purpose |
| --- | --- | --- |
| Categories | `GET /api/categories` | List categories |
| Categories | `GET /api/categories/{id}` | Read a category |
| Categories | `POST /api/categories` | Create a category |
| Categories | `PUT /api/categories/{id}` | Update a category |
| Categories | `DELETE /api/categories/{id}` | Delete a category |
| Products | `GET /api/products?activeOnly=true` | List products; `activeOnly` defaults to `true` |
| Products | `GET /api/products/{id}` | Read a product |
| Products | `GET /api/products/category/{categoryId}` | List active products in a category |
| Products | `POST /api/products` | Create a product |
| Products | `PUT /api/products/{id}` | Update a product |
| Products | `DELETE /api/products/{id}` | Deactivate a product |
| Stock | `GET /api/stock` | List stock records |
| Stock | `GET /api/stock/low` | List products at or below reorder level |
| Stock | `GET /api/stock/product/{productId}` | Read stock for a product |
| Stock | `PUT /api/stock` | Create or update a stock record |
| Carts | `POST /api/carts` | Create a guest cart |
| Carts | `GET /api/carts` | List carts |
| Carts | `GET /api/carts/id/{id}` | Read a cart by numeric database ID |
| Carts | `GET /api/carts/{cartToken}` | Read an open cart by UUID token |
| Carts | `POST /api/carts/{cartToken}/items` | Add an item or increase its quantity |
| Carts | `PUT /api/carts/{cartToken}/items/{productId}` | Set a cart item's quantity |
| Carts | `DELETE /api/carts/{cartToken}/items/{productId}` | Remove an item |
| Carts | `POST /api/carts/{cartToken}/checkout` | Check out and create an order and invoice |
| Orders | `GET /api/orders` | List orders |
| Orders | `GET /api/orders/{id}` | Read an order by database ID |
| Orders | `GET /api/orders/number/{orderNumber}` | Read an order by UUID |
| Orders | `PATCH /api/orders/{id}/status` | Advance or cancel an order |
| Invoices | `GET /api/invoices` | List invoices |
| Invoices | `GET /api/invoices/{id}` | Read an invoice by database ID |
| Invoices | `GET /api/invoices/number/{invoiceNumber}` | Read an invoice by UUID |
| Invoices | `GET /api/invoices/order/{orderId}` | Find an invoice by order |
| Invoices | `PATCH /api/invoices/{id}/payment` | Update demo payment status and reference |

See [README.md](./README.md) for concise endpoint documentation and cart request examples.

## Local Setup and Runbook

### Prerequisites

- JDK 25, matching the Maven compiler target in `pom.xml`
- PostgreSQL running locally or reachable from the application
- A PostgreSQL database named `supermarket`
- A database role with permission to connect and create/update tables
- PowerShell on Windows (commands below use the repository Maven Wrapper)

### Create the database

In pgAdmin, right-click the PostgreSQL server's **Databases** node, select **Create > Database**,
name it `supermarket`, and assign the intended owner (for example, `postgres`). Alternatively, run
this command in a PostgreSQL administration session:

```sql
CREATE DATABASE supermarket;
```

### Configure and start

Open PowerShell in the backend directory. Set connection settings for the current process; provide
the password for the PostgreSQL role without adding it to source control:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/supermarket"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your PostgreSQL password>"
$env:SEED_DATA = "true"
.\mvnw.cmd spring-boot:run
```

If starting from an IDE, configure these variables in the application's run configuration. An
environment variable set in a separate terminal is not automatically inherited by an IDE process.

When the server is available, use:

- API base URL: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Actuator health: `http://localhost:8081/actuator/health`

The application creates or updates tables through Hibernate at startup. Demo seeding is enabled by
default only when the product catalog is empty; set `SEED_DATA=false` to turn it off.

### Build and tests

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd package
```

Tests use the `test` profile and an in-memory H2 database. They cover application startup, initial
catalog seeding, API checkout, invoice status transitions, and inventory restoration after
cancellation. They do not require a live PostgreSQL server.

## Operational, Security, and Delivery Notes

- **Authentication:** the current security configuration allows all HTTP requests for demo use.
  Cart, order, inventory, and invoice endpoints must be protected before the service is exposed
  beyond a trusted local environment.
- **Credentials:** supply database credentials through environment variables or a managed secret
  store. Do not include passwords in source files, screenshots, or presentation materials.
- **Payment:** payment status transitions are simulated record updates; no payment authorization,
  capture, settlement, or refund is performed.
- **Schema management:** `ddl-auto=update` is convenient for development but is not a substitute
  for reviewed, version-controlled database migrations in production.
- **Kafka:** Kafka dependencies are present in the build, but event publication and consumption
  are not part of the current application workflow.
- **Customer data:** carts are guest carts identified by UUID. Customer registration, identity,
  addresses, and customer-order ownership are outside the current scope.
- **Monitoring:** Actuator is included; the currently exposed endpoint is health.
- **HTTP error model:** request validation returns HTTP 400, missing resources return HTTP 404,
  and invalid business-state or data conflicts return HTTP 409.

## Suggested Next Steps for Production Readiness

1. Add authentication, role-based authorization, and ownership checks for cart/order data.
2. Integrate a payment provider using secure server-side credentials and verified callbacks.
3. Introduce Flyway or Liquibase migrations and a controlled release process.
4. Move all secrets to a managed secret store and remove development-only credentials.
5. Add pagination and filtering to list endpoints as catalog and transaction volumes grow.
6. Decide whether Kafka is required; implement documented event flows or remove the unused
   dependency.
7. Add deployment configuration, centralized logs, metrics, and alerting.
