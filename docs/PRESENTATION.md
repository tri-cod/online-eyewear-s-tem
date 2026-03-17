# Online Eyewear System
## Final Thesis Presentation Script (English)

> Audience: Lecturer committee  
> Suggested duration: 12-15 minutes + Q&A

---

## Slide 1 - Project Title
- **Online Eyewear System**
- A full-stack platform for eyewear shopping, prescription processing, and internal operations.
- Covers customer flow and internal business flow in one system.

## Slide 2 - Problem Statement
- Traditional eyewear shopping is time-consuming and inconvenient.
- Customers have limited product choices per physical store.
- Prescription review and order handling are often manual.
- Out-of-stock products are difficult to manage without pre-order workflow.

## Slide 3 - Project Objectives
- Build a complete online eyewear sales and order lifecycle platform.
- Support 3 order types: **in-stock**, **pre-order**, **prescription order**.
- Implement role-based workflows and permissions.
- Provide maintainable backend architecture and API documentation.

## Slide 4 - High-Level Architecture
- **Frontend:** React + TypeScript + Vite
- **Backend:** Spring Boot 3.5 + Spring Security + Spring Data JPA
- **Database:** PostgreSQL
- **API Contract:** OpenAPI 3.0 (`online-eyewear-openapi.yaml`)

Runtime flow:
1. Frontend calls REST API.
2. JWT filter authenticates request.
3. Service layer applies business rules.
4. Repository layer persists data to PostgreSQL.

## Slide 5 - Technology Stack
- **Backend:** Java 21, Maven, JWT, Lombok, MapStruct
- **Frontend:** React 18, Axios, React Router
- **Database:** PostgreSQL 14+

## Slide 6 - Core Modules
- `auth`, `user`, `category`, `product`, `lens`, `prescription`, `cart`, `order`, `promotion`, `returnrequest`, `dashboard`

Why modular design:
- Separation by business domain
- Easier maintenance and extension
- Better readability for academic review

## Slide 7 - Security Model
- JWT-based stateless authentication
- Method-level authorization with `@PreAuthorize`
- Public APIs: `/api/auth/**`, `/api/products/**`, `/api/categories/**`, `/api/health`
- Protected APIs are role-checked by Spring Security authorities

## Slide 8 - Key Business Differentiator
### Three Order Types
1. **In-stock**: immediate fulfillment flow
2. **Pre-order**: waiting restock flow
3. **Prescription order**: requires staff prescription review before fulfillment

## Slide 9 - Database Highlights
- Identity: `users`, `roles`, `user_roles`
- Catalog: `products`, `product_variants`, `product_images`, `categories`, `lenses`
- Commerce: `carts`, `cart_items`, `promotions`
- Orders: `orders`, `order_items`, `return_requests`
- Medical: `prescriptions`

Important design decision:
- Address snapshot is stored in `orders` to preserve historical correctness.

## Slide 10 - API Coverage
- 30+ REST endpoints grouped by domain tags in OpenAPI
- Standard API response envelope:
  - `success`
  - `message`
  - `data`
- Swagger UI is available for live testing and demo

## Slide 11 - Suggested Demo Scenario
1. Login as customer
2. Browse products and add to cart
3. Checkout and create order
4. Login as staff and process/review order
5. Login as manager and open dashboard
6. Login as admin and change user role/status

## Slide 12 - Challenges & Solutions
- Complex order status transitions -> enum-based workflow in service layer
- Prescription review logic -> dedicated staff endpoints
- Dynamic product filtering -> JPA Specification
- Role security -> JWT + authority-based endpoint restrictions

## Slide 13 - Results
- Backend builds successfully on Spring Boot 3.5
- Full role-based workflow implemented
- Frontend integrated with API modules
- OpenAPI documentation completed
- Supporting project docs prepared in `docs/`

## Slide 14 - Future Improvements
- Payment gateway integration (VNPay / Momo / Stripe)
- Notification service (Email/SMS)
- Shipment provider integration
- Full automated testing (integration + e2e)
- Business analytics dashboard enhancements

## Slide 15 - Closing
- Thank you for listening.
- Ready for Q&A on architecture, business rules, and implementation details.
