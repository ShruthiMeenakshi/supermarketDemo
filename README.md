# FreshMart Supermarket

An Angular 22 supermarket storefront with routed pages and interactive shopping features.

## Pages

- `/` — Home and featured products
- `/categories` — Grocery categories
- `/deals` — Deal products with add-to-cart actions
- `/cart` — Basket, quantity controls, delivery options, address, and checkout
- `/about` — FreshMart story and values

## Development

To start a local development server, run:

```bash
npm install
npm start
```

Open `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

During development, `/api` requests are proxied to `http://localhost:8081` to avoid cross-origin browser restrictions. Start the backend before opening the home, categories, deals, or cart pages. Products and categories are loaded from the API; cart changes and checkout are sent to the cart endpoints.

## Production build

To build the project run:

```bash
npm run build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Vitest](https://vitest.dev/) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.
