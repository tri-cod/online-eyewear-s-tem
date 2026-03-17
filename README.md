# Online Eyewear System

## 1. Introduction

**Online Eyewear System** is a full-stack web application developed for an academic software project.  
The purpose of the system is to support customers in buying eyewear online in a more flexible and convenient way, especially for the following scenarios:

- buying in-stock glasses
- placing pre-orders for out-of-stock models
- ordering glasses with custom lenses based on prescription information
- receiving order support from staff
- managing packaging, lens fitting, and shipping operations
- managing products, business rules, pricing, combos, promotions, and users

This system is designed as a **locally runnable full application**, including:

- **Frontend** for customer and internal staff interfaces
- **Backend REST API**
- **PostgreSQL database**
- **Local file upload support**
- **Role-based access control**
- **End-to-end order processing workflows**

---

## Implementation Status (MVP vs Planned Scope)

This repository currently provides a **working MVP backend** with the core flows implemented and buildable.

- Implemented and build-verified on backend:
  - Auth, category, product listing/detail, address, prescription, cart, checkout, order history
  - Staff order processing endpoints
  - Manager promotion endpoints and dashboard endpoint
  - Admin user management endpoints
- Frontend current status:
  - Customer and basic staff flow pages are available
  - Some manager/admin pages are still scaffold-level UI and are being connected incrementally

When reading the sections below, treat them as the **target academic scope**, while the MVP status above reflects the current implementation snapshot in this codebase.

---

## 2. Problem Statement

Buying glasses directly at physical stores is often inconvenient because customers may need to:

- spend time traveling
- wait for consultation and support
- experience limited product choices at one store
- compare frames, lens options, and prices manually across many stores
- struggle to buy if they are busy or live far away

To solve these issues, this project provides an online platform where customers can browse glasses, compare options, place different types of orders, and receive support for prescription-based purchases and order handling.

---

## 3. Project Goal

The goal of this application is to build a complete online eyewear sales and order management system that supports:

- online browsing of glasses, lenses, and related services
- product detail viewing with visual support
- cart, checkout, and payment handling
- order processing for different order types
- prescription submission and review
- customer support and complaint handling
- internal operations for packaging, stock update, and lens fitting
- business management for products, pricing, promotions, and rules
- system administration and configuration

---

## 4. Business Roles

The system supports the following actors:

- **Customer**
- **Sales / Support Staff**
- **Operations Staff**
- **Manager**
- **System Admin**

---

## 5. Main Functional Scope

## 5.1. Customer Features

The customer side of the application supports:

- viewing product categories
- filtering and searching eyewear products, lenses, and related eyewear services
- viewing detailed product information such as:
  - frame style
  - size
  - color
  - price
  - product images
  - 2D / 3D product visuals if implemented
- placing orders for different order types:
  - in-stock order
  - pre-order
  - prescription order for glasses with custom lenses
- managing shopping cart
- checkout and payment
- managing personal account
- viewing order history
- creating exchange / return requests

### Supported Customer Order Types

#### 1. In-Stock Order
The customer buys a product that is currently available.

#### 2. Pre-Order
The customer places an order for a product that is currently out of stock.

#### 3. Prescription Order
The customer buys frames and requests custom lens fitting based on prescription information.

For prescription orders, the customer can:
- input prescription measurements manually
- upload prescription files
- select frame and lens options together

---

## 5.2. Sales / Support Staff Features

The Sales / Support Staff side supports:

- receiving and handling customer orders
- checking prescription-related orders
- contacting customers to request adjustment or additional prescription information
- confirming orders
- forwarding confirmed orders to Operations Staff for:
  - shipping
  - lens fitting
  - production / processing
- handling pre-orders
- handling customer issues such as:
  - exchange
  - return
  - warranty
  - refund

---

## 5.3. Operations Staff Features

The Operations Staff side supports:

- packaging orders
- creating shipping records
- updating shipment tracking information
- for pre-orders:
  - receiving restocked items
  - updating stock
  - packing and shipping after stock arrives
- for prescription orders:
  - fitting and processing custom lenses
  - completing lens-related order operations
- updating processing status for each order type

---

## 5.4. Manager Features

The Manager side supports:

- managing business rules and policies for:
  - purchase
  - exchange
  - return
  - warranty
- managing products and product attributes
- managing frames, lenses, services, and combinations
- managing pricing for:
  - frames
  - lenses
  - services
  - frame + lens combos
- managing promotions
- managing internal users involved in business operations
- monitoring revenue and operational performance

---

## 5.5. System Admin Features

The System Admin side supports:

- configuring system-level settings
- managing core administration features
- controlling system access and role assignment
- maintaining the system configuration required for operation

---

## 6. Recommended Technology Stack

## 6.1. Frontend
- React
- TypeScript
- Vite
- React Router
- Axios
- React Hook Form
- Zod
- Tailwind CSS

## 6.2. Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Bean Validation
- Lombok
- OpenAPI / Swagger

## 6.3. Database
- PostgreSQL

## 6.4. File Handling
- Local file storage for uploaded prescription files and product images

## 6.5. Architecture
- Modular Monolith
- RESTful API
- Role-based authorization

---

## 7. System Architecture

```text
online-eyewear-system/
├── backend/
├── frontend/
├── database/
├── docs/
├── uploads/
├── README.md
└── .gitignore
```

### High-Level Flow

```text
Frontend (Customer / Staff / Manager / Admin)
                |
                v
         Spring Boot Backend API
                |
                v
          PostgreSQL Database
                |
                v
         Local Upload Storage
```

---

## 8. Core Modules

The application is organized into the following main modules:

- **Auth Module**
- **User Module**
- **Category Module**
- **Product Module**
- **Lens Module**
- **Prescription Module**
- **Cart Module**
- **Checkout Module**
- **Order Module**
- **Shipment Module**
- **Return / Warranty Module**
- **Promotion Module**
- **Dashboard Module**
- **Admin Module**

---

## 9. Detailed Functional Modules

## 9.1. Authentication Module
Supports:
- register
- login
- JWT authentication
- current user profile retrieval
- role-based authorization

## 9.2. Product Catalog Module
Supports:
- category listing
- product listing
- product searching
- filtering by business attributes
- product detail viewing
- product images
- product variant selection

## 9.3. Lens and Service Module
Supports:
- lens listing
- lens options
- lens pricing
- service options related to eyewear orders

## 9.4. Prescription Module
Supports:
- manual prescription input
- prescription file upload
- prescription review by staff
- revision / follow-up workflow

## 9.5. Cart and Checkout Module
Supports:
- add to cart
- update quantity
- remove item
- checkout
- payment method selection
- shipping address selection
- promotion application if available

## 9.6. Order Management Module
Supports:
- creating orders
- managing orders by type
- tracking order status
- order history
- cancellation flow if allowed
- return request creation
- complaint handling support

## 9.7. Staff Processing Module
Supports:
- order reception
- prescription validation support
- customer communication
- order confirmation
- forwarding to operations
- issue handling

## 9.8. Operations Module
Supports:
- packaging
- shipment tracking
- inventory update for pre-orders
- lens fitting workflow
- order processing updates

## 9.9. Manager Module
Supports:
- managing business rules
- product and attribute management
- frame / lens / service / combo pricing
- promotions
- staff-related business operations
- revenue tracking

## 9.10. System Administration Module
Supports:
- system configuration
- administration settings
- access and role control

---

## 10. Main Business Workflows

## 10.1. In-Stock Purchase Workflow
1. Customer browses categories and products
2. Customer filters and selects a product variant
3. Customer adds item to cart
4. Customer checks out and pays
5. Sales / Support Staff receives and confirms the order
6. Operations Staff packages and ships the order
7. Customer tracks the order and receives the product

## 10.2. Pre-Order Workflow
1. Customer chooses an out-of-stock product
2. Customer places a pre-order
3. Sales / Support Staff reviews and confirms the pre-order
4. Operations Staff receives incoming stock
5. Inventory is updated
6. Product is packed and shipped
7. Customer receives the order

## 10.3. Prescription Order Workflow
1. Customer chooses frame and lens options
2. Customer enters prescription information or uploads a prescription file
3. Customer submits the order
4. Sales / Support Staff reviews the prescription
5. If needed, customer is contacted for correction or clarification
6. Order is confirmed
7. Operations Staff performs lens fitting / custom processing
8. Product is packed and shipped
9. Customer receives the completed prescription glasses

## 10.4. Exchange / Return / Warranty Workflow
1. Customer submits an issue or return request
2. Sales / Support Staff reviews the case
3. Staff decides exchange / return / warranty / refund outcome
4. Operations and manager workflows continue depending on policy

---

## 11. Roles and Permissions

### CUSTOMER
- browse and search products
- view product details
- manage account
- manage cart
- checkout
- submit prescriptions
- track order history
- request exchange / return

### SALES_STAFF
- receive orders
- review prescription-related orders
- contact customers for clarification
- confirm orders
- process pre-orders
- handle complaints and refund-related requests

### OPERATIONS_STAFF
- package products
- create shipments
- update tracking
- receive pre-order inventory
- update stock
- perform lens fitting / lens processing
- update operational order status

### MANAGER
- manage business rules and policies
- manage products and attributes
- manage pricing, services, combos, promotions
- manage business users and workflow-related control
- review revenue

### SYSTEM_ADMIN
- manage system configuration
- manage administrative functions
- maintain access control setup

---

## 12. Suggested Database Scope

Main tables:

- `roles`
- `users`
- `addresses`
- `categories`
- `products`
- `product_images`
- `product_variants`
- `lenses`
- `prescriptions`
- `carts`
- `cart_items`
- `orders`
- `order_items`
- `payments`
- `shipments`
- `promotions`
- `return_requests`
- `warranty_requests` (optional if implemented separately)
- `system_settings` (optional)

---

## 13. Suggested API Scope

Main API groups:

- `/auth`
- `/categories`
- `/products`
- `/lenses`
- `/prescriptions`
- `/cart`
- `/addresses`
- `/orders`
- `/staff/orders`
- `/operations/orders`
- `/manager/products`
- `/manager/promotions`
- `/manager/dashboard`
- `/admin/users`
- `/admin/system-settings`

---

## 14. Non-Functional Requirements

The application should:

- run locally as a full-stack system
- support multiple roles in one integrated application
- provide clear and usable UI for both customers and internal users
- support full order lifecycle management
- handle different business rules for different order types
- store and retrieve uploaded prescription files
- be easy to demonstrate for academic evaluation

---

## 15. Local Development Setup

## 15.1. Requirements
- Java 21
- Maven 3.9+
- Node.js 20 or 22
- npm
- Podman Desktop (latest)
- PostgreSQL 14+
- Git
- IntelliJ IDEA / VS Code

## 15.2. First-time setup (run once after clone / zip extract)

```powershell
# Basic setup (schema only)
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1

# Setup + demo accounts and products
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SeedData
```

`setup.ps1` validates all prerequisites (podman, java, mvn, node, npm), starts the Podman machine,
initialises the PostgreSQL database, builds the backend, and installs frontend dependencies.

## 15.3. Day-to-day — start the full stack

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 start
```

Extra commands:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 restart
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 status
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 logs
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 stop
```

Timezone hardening for Windows + Podman is already applied in `backend/src/main/java/com/eyewear/EyewearApplication.java` (default timezone forced to `UTC`) to avoid PostgreSQL startup failure with `Asia/Saigon`.

## 15.4. Manual steps (if not using scripts)

**Database:**

```powershell
podman machine start
podman compose -f .\compose.podman.yml up -d
Get-Content .\database\data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
Get-Content .\database\sample_data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
```

**Backend:**

```bash
cd backend
mvn clean package -DskipTests
mvn spring-boot:run
```

**Frontend:**

```bash
cd frontend
npm install
npm run dev
```

For full setup/troubleshooting, see `docs/PROJECT_SETUP.md`.

Quick checks:
- If backend fails with `TimeZone: "Asia/Saigon"`, update latest code and restart backend.
- If preview fails because `dist` is missing, run `npm run preview` again (it now builds first).

---

## 16. Demo Accounts

Suggested demo accounts:

- `admin@eyewear.local / 123456`
- `manager@eyewear.local / 123456`
- `staff@eyewear.local / 123456`
- `customer1@eyewear.local / 123456`

---

## 17. Testing Checklist

### Customer Side
- browse products
- filter products
- view detail page
- add to cart
- checkout
- place pre-order
- place prescription order
- view order history
- submit return request

### Staff Side
- receive order
- review prescription
- confirm order
- handle complaint / return / refund

### Operations Side
- package order
- create shipping record
- update tracking
- receive pre-order stock
- process prescription fitting

### Manager Side
- manage products
- manage pricing
- manage combos
- manage promotions
- review policies and revenue

### Admin Side
- configure system
- manage roles and user access

---

## 18. Final Deliverable Positioning

This project is intended to demonstrate a complete online eyewear business workflow, including:

- customer purchase flow
- staff support flow
- operations execution flow
- management and business control flow
- system administration flow

It is not only a basic e-commerce website, but a **full business process application** for online eyewear sales, pre-order handling, and prescription-based custom order processing.

---

## 19. Future Enhancement Ideas

If extended in the future, the system can include:

- virtual glasses try-on
- 3D product preview
- automated recommendation features
- advanced analytics dashboard
- integrated online payment gateways
- email / SMS notifications
- stronger warranty tracking features

---

## 20. Conclusion

The **Online Eyewear System** is a complete academic full-stack application that covers the full lifecycle of online eyewear sales and operations.  
It is designed to meet the assignment scope by supporting:

- product exploration
- different eyewear order types
- prescription handling
- order support workflows
- operations workflows
- pricing and promotion management
- revenue and business management
- system administration

This makes the project suitable for implementation, demonstration, and evaluation as a realistic university software engineering application.
