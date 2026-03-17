# Online Eyewear System
## User Guide (English)

This guide explains how to use the system by role:
- Customer
- Sales Staff
- Operations Staff
- Manager
- Admin

---

## 1) Accessing the System

### Local URLs
- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Login Steps
1. Open the frontend.
2. Click **Login**.
3. Enter your email and password.
4. After login, available pages depend on your role.

### Default seeded accounts (from `database/sample_data.sql`)

All accounts below use password: `123456`

| Role | Email |
|------|-------|
| Admin | `admin@eyewear.local` |
| Manager | `manager@eyewear.local` |
| Sales Staff | `staff@eyewear.local` |
| Customer | `customer1@eyewear.local` |

---

## 2) Customer Guide

### Browse products
1. Open **Products**.
2. Search/filter by keyword, category, brand, gender, price, etc.
3. Open product detail to view variants and images.

### Add item to cart
1. Choose variant (color/size).
2. Select order type:
   - `IN_STOCK`
   - `PRE_ORDER`
   - `PRESCRIPTION_ORDER`
3. Optional: select lens.
4. Optional: attach prescription.
5. Enter quantity and click **Add to Cart**.

### Manage cart
- Update quantity.
- Remove item.
- Clear cart.

### Manage addresses
- Add, edit, delete shipping addresses.
- Mark one address as default.

### Checkout
1. Open **Checkout** from cart.
2. Choose shipping address.
3. Select payment method.
4. Optional: apply promotion code.
5. Confirm order.

### Track your orders
- Open **My Orders**.
- Filter by status.
- Open order detail.
- Cancel eligible orders.
- Create return request for completed orders.

### Manage prescriptions
- Create prescription manually.
- Upload prescription file.
- Track review status.

---

## 3) Sales Staff Guide

### View orders
- Open **Staff Orders**.
- Filter by status/page.
- Open detail to process.

### Review prescriptions
- Locate prescription orders waiting review.
- Submit one of:
  - `APPROVED`
  - `REJECTED`
  - `NEED_MORE_INFO`
- Add note when needed.

### Update order flow
- Confirm valid orders.
- Update status according to business workflow.

---

## 4) Operations Staff Guide

### Fulfillment flow
Process confirmed orders and update status:
1. `PROCESSING`
2. `READY_TO_SHIP`
3. `SHIPPING`
4. `COMPLETED`

### Pre-order support
- Track restock status.
- Continue fulfillment after stock arrives.

---

## 5) Manager Guide

> MVP note: backend manager APIs are implemented; some manager web UI screens may still be scaffolded depending on current frontend build.

### Product management
- Create products with variants/images.
- Update product info.
- Deactivate products when necessary.

### Promotion management
- Create and edit promotion code/rules.
- Set discount type/value and date range.
- Deactivate promotions when required.

### Dashboard
- Open manager dashboard.
- Filter by date range.
- Review key metrics: orders, revenue, customers.

---

## 6) Admin Guide

> MVP note: backend admin APIs are implemented; admin web UI may be partially scaffolded in the current frontend snapshot.

### User administration
- Search users.
- Filter by role/status.
- Update user role.
- Update user status (`ACTIVE`, `INACTIVE`, `BANNED`).

---

## 7) Status Reference

### Order status
- `PENDING`
- `WAITING_PRESCRIPTION_REVIEW`
- `PRESCRIPTION_NEEDS_UPDATE`
- `CONFIRMED`
- `PROCESSING`
- `WAITING_FOR_RESTOCK`
- `READY_TO_SHIP`
- `SHIPPING`
- `COMPLETED`
- `CANCELLED`
- `RETURN_REQUESTED`
- `REFUNDED`

### Prescription status
- `SUBMITTED`, `APPROVED`, `REJECTED`, `NEED_MORE_INFO`

### Payment status
- `UNPAID`, `PAID`, `FAILED`, `REFUNDED`

---

## 8) Troubleshooting

### Cannot login
- Check email/password.
- Verify account is active.
- If you seeded DB from `database/sample_data.sql`, use `@eyewear.local` emails (not `@eyewear.com`).
- If users were already inserted before hash fix, reset sample passwords to `123456`:

```sql
UPDATE users
SET password = '$2a$10$9MJAZqJjXxNZ0tFAGPIEWuDXe75fGLNWJCxpoekM18arqk37Myofm',
    updated_at = NOW()
WHERE email IN (
  'admin@eyewear.local',
  'manager@eyewear.local',
  'staff@eyewear.local',
  'customer1@eyewear.local'
);
```

### Cannot checkout
- Ensure cart is not empty.
- Ensure at least one valid address exists.
- For prescription order, ensure prescription info is attached.

### Cannot update status
- Check your role permissions.
- Some transitions are restricted by business rules.

---

## 9) Quick Permission Matrix

| Action | Customer | Sales Staff | Operations Staff | Manager | Admin |
|--------|----------|-------------|------------------|---------|-------|
| Browse products | Yes | Yes | Yes | Yes | Yes |
| Checkout | Yes | No | No | No | No |
| Review prescription | No | Yes | No | Yes | Yes |
| Update fulfillment status | No | Yes | Yes | Yes | Yes |
| Manage products | No | No | No | Yes | Yes |
| Manage promotions | No | No | No | Yes | Yes |
| View dashboard | No | No | No | Yes | Yes |
| Manage users/roles | No | No | No | No | Yes |

---

For API-level operations, refer to:
- `online-eyewear-openapi.yaml`
- Swagger UI: `/swagger-ui/index.html`

