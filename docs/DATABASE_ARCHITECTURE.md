# Database Architecture
## Online Eyewear System

> **Database:** PostgreSQL 14+  
> **ORM:** Hibernate / Spring Data JPA  
> **Schema management:** `hibernate.ddl-auto = update`

---

## 1. Overview

The database contains **13 core tables** that model the full business domain of the Online Eyewear System.  
Tables are grouped into five logical domains:

| Domain | Tables |
|--------|--------|
| **Identity & Access** | `roles`, `users`, `user_roles` |
| **Product Catalog** | `categories`, `products`, `product_images`, `product_variants`, `lenses` |
| **Customer Data** | `addresses`, `prescriptions` |
| **Commerce** | `carts`, `cart_items`, `promotions` |
| **Order Lifecycle** | `orders`, `order_items`, `return_requests` |

---

## 2. Entity Relationship Diagram (Textual)

```
┌──────────┐        ┌─────────────┐        ┌──────────────┐
│  roles   │◄──────►│  user_roles │◄──────►│    users     │
└──────────┘  M:M   └─────────────┘  M:M   └──────┬───────┘
                                                   │ 1
                         ┌─────────────────────────┤
                         │                         │
                      1:N│                      1:N│
               ┌─────────▼────┐          ┌─────────▼───────┐
               │   addresses  │          │  prescriptions  │
               └──────────────┘          └────────┬────────┘
                                                   │ 1
                                                   │
               ┌──────────────┐          ┌─────────▼────────┐
               │    carts     │◄────────►│   cart_items     │
               └──────────────┘  1:N     └─────────┬────────┘
                                                    │ N
                                         ┌──────────┴──────┐
                                         │                 │
               ┌──────────────┐  ┌───────▼────────┐  ┌────▼───┐
               │  promotions  │  │product_variants│  │ lenses │
               └──────┬───────┘  └───────┬────────┘  └────────┘
                      │ 1                │ N
                      │         ┌────────▼──────────┐
                      └────────►│      orders       │
                         N:1    └────────┬──────────┘
                                         │ 1:N
                                ┌────────▼──────────┐
                                │    order_items    │
                                └───────────────────┘
                                         │
                                ┌────────▼──────────┐
                                │  return_requests  │
                                └───────────────────┘

                     ┌──────────────┐
                     │  categories  │◄──┐ self-reference
                     └──────┬───────┘   │ (parent_id)
                            │ 1:N       └──┘
                     ┌──────▼───────┐
                     │   products   │
                     └──────┬───────┘
                            │
               ┌────────────┼────────────┐
         1:N   │      1:N   │      1:N   │
    ┌──────────▼──┐  ┌──────▼───────┐  ┌▼──────────────┐
    │product_images│  │product_var.. │  │    (lenses)   │
    └─────────────┘  └──────────────┘  └───────────────┘
```

---

## 3. Table Definitions

### 3.1 `roles`

Stores the system roles available for assignment to users.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | Auto-increment |
| `name` | VARCHAR(50) | NOT NULL, UNIQUE | `CUSTOMER`, `SALES_STAFF`, `OPERATIONS_STAFF`, `MANAGER`, `ADMIN` |
| `description` | VARCHAR(255) | | Human-readable description |

---

### 3.2 `users`

Core user identity table. All business actors are stored here.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | Auto-increment |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | Login identifier |
| `password` | VARCHAR(255) | NOT NULL | BCrypt-hashed password |
| `full_name` | VARCHAR(150) | | Display name |
| `phone` | VARCHAR(20) | | Contact number |
| `avatar_url` | VARCHAR(255) | | Profile picture URL |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE`, `INACTIVE`, `BANNED` |
| `created_at` | TIMESTAMP | | Auto-set by Hibernate |
| `updated_at` | TIMESTAMP | | Auto-updated by Hibernate |

---

### 3.3 `user_roles`

Many-to-many join table between `users` and `roles`.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `user_id` | BIGINT | PK, FK → users.id | |
| `role_id` | BIGINT | PK, FK → roles.id | |

> **Design note:** Using a junction table (not a single `role_id` column) allows future support for multiple roles per user.

---

### 3.4 `addresses`

Delivery addresses belonging to a user. Multiple addresses per user are supported.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `user_id` | BIGINT | NOT NULL, FK → users.id | Owner |
| `receiver_name` | VARCHAR(150) | NOT NULL | Recipient name |
| `receiver_phone` | VARCHAR(20) | NOT NULL | Recipient phone |
| `province` | VARCHAR(100) | NOT NULL | Province/City |
| `district` | VARCHAR(100) | NOT NULL | District |
| `ward` | VARCHAR(100) | NOT NULL | Ward/Commune |
| `detail_address` | VARCHAR(255) | NOT NULL | Street/building detail |
| `is_default` | BOOLEAN | NOT NULL, DEFAULT FALSE | Mark as default address |

---

### 3.5 `categories`

Hierarchical product categories (supports parent-child tree).

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `name` | VARCHAR(150) | NOT NULL | Category name |
| `description` | TEXT | | Optional description |
| `parent_id` | BIGINT | FK → categories.id | `NULL` for root categories |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE` or `INACTIVE` |
| `created_at` | TIMESTAMP | | Auto-set |
| `updated_at` | TIMESTAMP | | Auto-updated |

---

### 3.6 `products`

Master product table. Linked to a category.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `name` | VARCHAR(200) | NOT NULL | Product name |
| `sku` | VARCHAR(100) | NOT NULL, UNIQUE | Stock Keeping Unit |
| `description` | TEXT | | Long description |
| `brand` | VARCHAR(100) | | Brand name |
| `gender` | VARCHAR(50) | | `MEN`, `WOMEN`, `UNISEX` |
| `frame_material` | VARCHAR(100) | | e.g., Metal, Plastic, Titanium |
| `shape` | VARCHAR(100) | | e.g., Round, Rectangle, Cat Eye |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE`, `INACTIVE` |
| `category_id` | BIGINT | FK → categories.id | |
| `created_at` | TIMESTAMP | | Auto-set |
| `updated_at` | TIMESTAMP | | Auto-updated |

> **Virtual columns (Hibernate `@Formula`):** `min_price` and `max_price` are computed from active variants using SQL subqueries — they are not stored columns.

---

### 3.7 `product_images`

Product images. Multiple images per product with thumbnail flag.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `product_id` | BIGINT | NOT NULL, FK → products.id | Cascade delete |
| `image_url` | VARCHAR(255) | NOT NULL | Image path or URL |
| `alt_text` | VARCHAR(255) | | Accessibility text |
| `is_thumbnail` | BOOLEAN | NOT NULL, DEFAULT FALSE | Main display image |
| `sort_order` | INT | NOT NULL, DEFAULT 0 | Display order (ASC) |

---

### 3.8 `product_variants`

Each product can have multiple color/size variants with individual stock and pricing.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `product_id` | BIGINT | NOT NULL, FK → products.id | Cascade delete |
| `color` | VARCHAR(50) | | Variant color |
| `size` | VARCHAR(50) | | Variant size |
| `stock_quantity` | INT | NOT NULL, DEFAULT 0 | Available units |
| `base_price` | NUMERIC(12,2) | NOT NULL | Regular price |
| `sale_price` | NUMERIC(12,2) | | Discounted price (nullable) |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE`, `INACTIVE`, `OUT_OF_STOCK` |

---

### 3.9 `lenses`

Independent lens catalog. Lenses are selected at cart/checkout time for prescription orders.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `name` | VARCHAR(150) | NOT NULL | e.g., "Standard Single Vision" |
| `lens_type` | VARCHAR(100) | | e.g., Single Vision, Progressive |
| `index_value` | VARCHAR(10) | | Refractive index (e.g., 1.56, 1.67) |
| `coating` | VARCHAR(100) | | e.g., Anti-Reflective, Blue Light |
| `base_price` | NUMERIC(12,2) | NOT NULL | Additional price added to frame |
| `active` | BOOLEAN | NOT NULL, DEFAULT TRUE | Availability flag |

---

### 3.10 `prescriptions`

Customer prescription data submitted manually or via file upload.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `user_id` | BIGINT | NOT NULL, FK → users.id | Owner |
| `right_sphere` | VARCHAR(10) | | Right eye sphere (e.g., -2.50) |
| `right_cylinder` | VARCHAR(10) | | Right eye cylinder |
| `right_axis` | VARCHAR(10) | | Right eye axis (0–180) |
| `left_sphere` | VARCHAR(10) | | Left eye sphere |
| `left_cylinder` | VARCHAR(10) | | Left eye cylinder |
| `left_axis` | VARCHAR(10) | | Left eye axis |
| `pd` | VARCHAR(10) | NOT NULL | Pupillary distance |
| `note` | TEXT | | Additional notes |
| `file_url` | VARCHAR(255) | | Path to uploaded prescription file |
| `status` | VARCHAR(30) | NOT NULL, DEFAULT 'SUBMITTED' | `SUBMITTED`, `APPROVED`, `REJECTED`, `NEED_MORE_INFO` |
| `review_note` | TEXT | | Staff review comment |
| `reviewed_at` | TIMESTAMP | | When staff reviewed |
| `reviewed_by` | BIGINT | FK → users.id | Staff user who reviewed |
| `created_at` | TIMESTAMP | | Auto-set |

---

### 3.11 `carts`

One cart per user (enforced by UNIQUE on `user_id`).

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `user_id` | BIGINT | NOT NULL, UNIQUE, FK → users.id | One cart per user |
| `updated_at` | TIMESTAMP | | Auto-updated |

---

### 3.12 `cart_items`

Items inside a cart. Each item references a variant and optionally a lens and prescription.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `cart_id` | BIGINT | NOT NULL, FK → carts.id | Cascade delete |
| `product_variant_id` | BIGINT | NOT NULL, FK → product_variants.id | The selected variant |
| `lens_id` | BIGINT | FK → lenses.id | Optional lens selection |
| `prescription_id` | BIGINT | FK → prescriptions.id | Optional prescription |
| `quantity` | INT | NOT NULL, DEFAULT 1 | |
| `unit_price` | NUMERIC(12,2) | NOT NULL | Price at time of adding (frame + lens) |
| `order_type` | VARCHAR(50) | NOT NULL | `IN_STOCK`, `PRE_ORDER`, `PRESCRIPTION_ORDER` |

---

### 3.13 `promotions`

Discount promotions that can be applied during checkout.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `name` | VARCHAR(150) | NOT NULL | Promotion display name |
| `code` | VARCHAR(50) | NOT NULL, UNIQUE | Coupon code |
| `discount_type` | VARCHAR(20) | NOT NULL | `PERCENT` or `FIXED` |
| `discount_value` | NUMERIC(12,2) | NOT NULL | Amount or percentage |
| `start_date` | TIMESTAMP | NOT NULL | Promotion valid from |
| `end_date` | TIMESTAMP | NOT NULL | Promotion valid until |
| `min_order_value` | NUMERIC(12,2) | DEFAULT 0 | Minimum cart subtotal to apply |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE`, `INACTIVE` |
| `created_at` | TIMESTAMP | | Auto-set |
| `updated_at` | TIMESTAMP | | Auto-updated |

---

### 3.14 `orders`

Core order table. Address fields are **snapshotted at checkout time**.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `order_code` | VARCHAR(30) | NOT NULL, UNIQUE | e.g., `ORD-A1B2C3D4` |
| `user_id` | BIGINT | NOT NULL, FK → users.id | Customer |
| `order_type` | VARCHAR(30) | NOT NULL | `IN_STOCK`, `PRE_ORDER`, `PRESCRIPTION_ORDER` |
| `status` | VARCHAR(40) | NOT NULL, DEFAULT 'PENDING' | See status enum below |
| `payment_method` | VARCHAR(30) | | `COD`, `MOCK_BANKING` |
| `payment_status` | VARCHAR(20) | NOT NULL, DEFAULT 'UNPAID' | `UNPAID`, `PAID`, `FAILED`, `REFUNDED` |
| `ship_receiver_name` | VARCHAR(150) | | Snapshot |
| `ship_receiver_phone` | VARCHAR(20) | | Snapshot |
| `ship_province` | VARCHAR(100) | | Snapshot |
| `ship_district` | VARCHAR(100) | | Snapshot |
| `ship_ward` | VARCHAR(100) | | Snapshot |
| `ship_detail_address` | VARCHAR(255) | | Snapshot |
| `subtotal` | NUMERIC(12,2) | NOT NULL, DEFAULT 0 | Before discount |
| `discount_amount` | NUMERIC(12,2) | NOT NULL, DEFAULT 0 | Applied discount |
| `shipping_fee` | NUMERIC(12,2) | NOT NULL, DEFAULT 0 | Shipping charge |
| `total_amount` | NUMERIC(12,2) | NOT NULL, DEFAULT 0 | Final amount |
| `note` | TEXT | | Customer or staff note |
| `promotion_id` | BIGINT | FK → promotions.id | Applied promotion |
| `created_at` | TIMESTAMP | | Auto-set |
| `updated_at` | TIMESTAMP | | Auto-updated |

**Order Status Values:**

| Status | Description |
|--------|-------------|
| `PENDING` | Order just created |
| `WAITING_PRESCRIPTION_REVIEW` | Prescription order waiting for staff review |
| `PRESCRIPTION_NEEDS_UPDATE` | Staff requested prescription correction |
| `CONFIRMED` | Order confirmed by staff |
| `PROCESSING` | Being packed / lens fitted |
| `WAITING_FOR_RESTOCK` | Pre-order waiting for stock |
| `READY_TO_SHIP` | Packed and ready |
| `SHIPPING` | In transit |
| `COMPLETED` | Delivered |
| `CANCELLED` | Cancelled by customer or staff |
| `RETURN_REQUESTED` | Customer submitted return request |
| `REFUNDED` | Refund processed |

---

### 3.15 `order_items`

Individual line items in an order. Contains **product name snapshot** for history preservation.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `order_id` | BIGINT | NOT NULL, FK → orders.id | Cascade delete |
| `product_variant_id` | BIGINT | FK → product_variants.id | May be null if product deleted |
| `product_name` | VARCHAR(200) | NOT NULL | **Snapshot** of product name at order time |
| `variant_color` | VARCHAR(50) | | **Snapshot** of variant color |
| `variant_size` | VARCHAR(50) | | **Snapshot** of variant size |
| `lens_id` | BIGINT | FK → lenses.id | Selected lens (nullable) |
| `prescription_id` | BIGINT | FK → prescriptions.id | Attached prescription (nullable) |
| `quantity` | INT | NOT NULL | |
| `unit_price` | NUMERIC(12,2) | NOT NULL | Price at time of order |
| `total_price` | NUMERIC(12,2) | NOT NULL | `unit_price × quantity` |
| `item_type` | VARCHAR(50) | NOT NULL | `IN_STOCK`, `PRE_ORDER`, `PRESCRIPTION_ORDER` |

---

### 3.16 `return_requests`

Return request submitted by customer for a completed order.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGSERIAL | PK | |
| `order_id` | BIGINT | NOT NULL, UNIQUE, FK → orders.id | One return per order |
| `reason` | VARCHAR(255) | NOT NULL | Return reason |
| `description` | TEXT | | Detailed description |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'REQUESTED' | `REQUESTED`, `APPROVED`, `REJECTED`, `REFUNDED`, `DONE` |
| `requested_at` | TIMESTAMP | | Auto-set by Hibernate |
| `updated_at` | TIMESTAMP | | Auto-updated |

---

## 4. Enum Reference

| Enum | Values |
|------|--------|
| `RoleName` | CUSTOMER, SALES_STAFF, OPERATIONS_STAFF, MANAGER, ADMIN |
| `UserStatus` | ACTIVE, INACTIVE, BANNED |
| `ProductStatus` | ACTIVE, INACTIVE |
| `VariantStatus` | ACTIVE, INACTIVE, OUT_OF_STOCK |
| `OrderType` | IN_STOCK, PRE_ORDER, PRESCRIPTION_ORDER |
| `OrderStatus` | PENDING, WAITING_PRESCRIPTION_REVIEW, PRESCRIPTION_NEEDS_UPDATE, CONFIRMED, PROCESSING, WAITING_FOR_RESTOCK, READY_TO_SHIP, SHIPPING, COMPLETED, CANCELLED, RETURN_REQUESTED, REFUNDED |
| `PaymentStatus` | UNPAID, PAID, FAILED, REFUNDED |
| `PrescriptionStatus` | SUBMITTED, APPROVED, REJECTED, NEED_MORE_INFO |
| `ReturnStatus` | REQUESTED, APPROVED, REJECTED, REFUNDED, DONE |
| `DiscountType` | PERCENT, FIXED |

---

## 5. Key Relationships Summary

| Relationship | Cardinality | Notes |
|-------------|-------------|-------|
| `users` ↔ `roles` | Many-to-Many via `user_roles` | Supports future multi-role |
| `users` → `addresses` | One-to-Many | Cascade delete on user delete |
| `users` → `prescriptions` | One-to-Many | |
| `users` → `carts` | One-to-One | Unique constraint on user_id |
| `carts` → `cart_items` | One-to-Many | Cascade delete |
| `cart_items` → `product_variants` | Many-to-One | |
| `cart_items` → `lenses` | Many-to-One | Optional |
| `cart_items` → `prescriptions` | Many-to-One | Optional |
| `categories` → `categories` | Self-referencing (parent_id) | Tree structure |
| `categories` → `products` | One-to-Many | |
| `products` → `product_variants` | One-to-Many | Cascade delete |
| `products` → `product_images` | One-to-Many | Cascade delete, ordered by sort_order |
| `users` → `orders` | One-to-Many | |
| `promotions` → `orders` | One-to-Many | Optional |
| `orders` → `order_items` | One-to-Many | Cascade delete |
| `order_items` → `product_variants` | Many-to-One | Optional (soft reference) |
| `order_items` → `lenses` | Many-to-One | Optional |
| `order_items` → `prescriptions` | Many-to-One | Optional |
| `orders` → `return_requests` | One-to-One | One return per order |

---

## 6. Design Decisions

### 6.1 Address Snapshot Pattern
When a customer places an order, the full delivery address is **copied** into the `orders` table columns (`ship_receiver_name`, `ship_province`, etc.).  
This ensures that historical orders are never affected by future address changes or deletions.

### 6.2 Product Name Snapshot in Order Items
`order_items.product_name`, `variant_color`, `variant_size` are snapshot columns.  
If a product is later renamed or deleted, the order history remains accurate.

### 6.3 Soft Deletion
Products and promotions use a `status` column instead of hard deletion:
- `products.status = 'INACTIVE'` → hidden from catalog but order history preserved
- `promotions.status = 'INACTIVE'` → disabled without losing data

### 6.4 `lenses` as Independent Table
Lens options are priced independently and added on top of the frame price.  
This allows the same lens to be offered across all frame products without duplicating pricing data.

### 6.5 Formula Fields (Virtual Columns)
`products.min_price` and `products.max_price` are computed using Hibernate `@Formula` SQL subqueries:
```sql
(SELECT MIN(v.base_price) FROM product_variants v
 WHERE v.product_id = id AND v.status != 'INACTIVE')
```
These are read-only derived values — not stored in the database.

### 6.6 Cart Auto-Creation
When a user accesses their cart for the first time, the system automatically creates a `carts` record.  
The `UNIQUE` constraint on `carts.user_id` guarantees only one cart per user.

---

## 7. Indexing Recommendations

For production performance, consider adding indexes on:

```sql
-- Frequent lookup by email (already UNIQUE, so indexed)
-- users.email is covered

-- Order history queries
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);

-- Product search
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_category_id ON products(category_id);
CREATE INDEX idx_products_brand ON products(brand);

-- Cart lookup
CREATE INDEX idx_cart_items_cart_id ON cart_items(cart_id);

-- Prescription lookup
CREATE INDEX idx_prescriptions_user_id ON prescriptions(user_id);
```

