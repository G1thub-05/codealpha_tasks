# *GlassMart — Simple E-commerce Store*

<p align=justify>GlassMart is a full-stack e-commerce web application designed to provide users with a seamless online shopping experience. It allows users to browse available products, view product details, and place orders through an interactive storefront. The application is developed using React.js for the frontend and Spring Boot for the backend. React provides a responsive and interactive user interface, while Spring Boot handles business logic, REST API development, and database operations. GlassMart demonstrates the development of a complete full-stack e-commerce application by integrating a modern frontend, RESTful backend services, layered architecture, and persistent database storage.</p>

## *System Architecture*

The backend follows a layered architecture to maintain separation of concerns and improve code maintainability.
- Controller Layer: Handles incoming HTTP requests and returns API responses.
- Service Layer: Contains business logic and processes application operations.
- Repository Layer: Handles database interactions using Spring Data JPA.
- Entity Layer: Defines the database entities such as Product, User, and Order.

## *Technology Stack*

```text
React.js      -   Frontend development
Java          -   Backend programming
Spring Boot	  -   REST API and backend
Spring Data   -   JPA Database operations
MongoDB       -   Data persistence
Maven	      -   Dependency management
```

## *Run locally*
1. Start the API: `cd backend && mvn spring-boot:run` (API: `http://localhost:8080`; H2 console: `http://localhost:8080/h2-console`).
2. Backend settings are read from `backend/.env` as Spring properties; see `backend/.env.example`.
3. In another terminal start the storefront: `cd frontend && npm install && npm run dev` (web: `http://localhost:5173`).
4. Frontend settings are read from `frontend/.env`; see `frontend/.env.example`.

<p align=justify>The frontend variable <code>VITE_API_URL</code> sets the API base URL. Backend <code>.env</code> settings can change the port, H2 connection and <code>app.cors.allowed-origins</code> (comma-separated origins). Do not put secrets in frontend env files; Vite exposes <code>VITE_</code> variables to the browser. New accounts are persisted in the local database. Prices are in INR. Orders require a signed-in account. This demo stores order line items as a JSON snapshot to preserve the product details at checkout.
</p>

## *Store APIs*
- `GET /api/categories` and `GET /api/categories/featured`
- `GET /api/products` and `GET /api/products?category=Mobiles`
- `GET /api/deals/today` and `GET /api/reviews/featured`
- `POST /api/coupons/validate` with `{ "code": "WELCOME10", "subtotal": 2999 }`
- `POST /api/newsletter/subscribe` with `{ "email": "you@example.com" }`
- `POST /api/orders` accepts the shipping details, items and an optional validated `couponCode`

## *Screenshots*
![GlassMart Hero](frontend/public/images/1st.png)
![GlassMart Hero](frontend/public/images/2nd.png)