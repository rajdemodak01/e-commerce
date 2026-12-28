# Morrow Market

Angular 22 consumer storefront and business workspace for the existing Spring APIs.

## Run the application and APIs

Run these projects as separate IntelliJ Application configurations, all with JDK 21:

1. Identity: `com.tcs.ecommerce.identity.IdentityApplication`, port `4001`.
2. Consumer: `com.tcs.ecommerce.consumer.ConsumerApplication`, port `8082`.
3. Provider APIs for Business Studio: `com.tcs.ecommerce.EcommerceApplication` from the repository `backend` project, default port `8080`.

Identity and Consumer need `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and the same `JWT_SECRET` (at least 32 characters). Consumer also uses `IDENTITY_URL=http://localhost:4001`. The provider APIs need the database variables and `identity.base-url=http://localhost:4001`. Start Identity first, then Consumer and the provider backend.

The Business Studio uses the existing provider business, product, and order APIs through the Angular development proxy. The provider filter chain itself currently permits all requests, although those controllers call Identity to validate the supplied bearer token. Do not expose the provider backend to an untrusted network as-is; harden its filter chain before deployment and never log bearer tokens.

With Identity, Consumer, and the provider backend running, open a terminal in this directory and run:

```bash
npm start
```

Open `http://localhost:4200`. Dependencies are already in `node_modules`; if setting up a fresh checkout, run `npm install` once before `npm start`. The Identity and Consumer services allow the local Angular origins `http://localhost:4200` and `http://127.0.0.1:4200` by default. For another frontend origin, set `app.cors.allowed-origins` in both Spring service configurations and restart them.

The browser page paths are `/products`, `/cart`, `/addresses`, `/profile`, and `/business`; browser back/forward navigation is supported. These are frontend page URLs. The app sends API requests to Identity (`localhost:4001`), Consumer (`localhost:8082`), and the provider backend (`localhost:8080`).

## What’s included

- Consumer UI is organized in `src/app/consumer/`; Business Studio is organized separately in `src/app/business/`. The shared app shell provides the workspace switcher and authentication.
- Consumer sign-up and sign-in through Identity Service.
- Authenticated product browsing, search, categories, and consumer profile.
- A richer storefront landing page with maker-focused highlights and a responsive layout.
- Two clearly marked, hardcoded preview products (accessories/earrings and women's wear); these are not saved to the backend.
- Add-to-bag and COD checkout for products that exist in the backend catalog. Checkout requires a saved delivery address; preview products cannot be ordered. The backend validates current prices and stock, reserves inventory in a transaction, and creates a separate order for each business in the bag. No online payment is processed.
- Create, list, and remove delivery addresses.
- Bearer access token kept in app memory only; signing out calls Identity to revoke the refresh token. Refreshing the browser signs the user out.
- Business Studio connected to the existing business, product, and order APIs: create/update a business profile, list/filter/add/edit/delete products, view/filter orders, inspect order details, and update order status.
- Identity requires JWT authentication outside sign-up/sign-in; Consumer APIs require a valid JWT with the `CONSUMER` role. The frontend interceptor sends the access token with authenticated API requests.

Product and category writes belong to provider APIs; the consumer storefront remains read-only for the catalog. The provider backend has no category-management endpoint, so products can be added only when at least one category already exists.

The development proxy forwards `/api/provider/**` and `/api/consumer/orders` to `http://localhost:8080`, avoiding browser CORS changes. Product and order tables are paginated using the provider API. For production, configure the hosting reverse proxy to forward these paths to the provider backend.

### Place a COD order in Postman

Send `POST http://localhost:8080/api/consumer/orders` with the Identity access token as a Bearer token and a saved address ID:

```json
{
  "addressId": "saved-address-uuid",
  "items": [
    { "productId": "backend-product-uuid", "quantity": 1 }
  ]
}
```

The endpoint returns `201 Created`. It reads the current product price and stock from the database, rejects unavailable products or insufficient stock, and creates a separate order for each business in the cart. Preview products do not have backend IDs and cannot be purchased.

## Build and tests

```bash
npm run build
npm test -- --watch=false
```
