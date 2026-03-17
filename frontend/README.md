# Online Eyewear Frontend

React + TypeScript + Vite frontend scaffold for Online Eyewear System.

## Features implemented

- Authentication flow (register, login, current user bootstrap)
- Product list + filter + product detail
- Cart add/update/delete
- Checkout with address selection and create address form
- My orders and order detail
- Profile overview (addresses, prescriptions)
- Route guards by authentication and role
- API service layer for auth/product/cart/order/address/prescription

## Environment

Create `.env` in `frontend/` (optional):

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

## Run

```bash
npm install
npm run dev
```

## Build

```bash
npm run build
npm run preview
```

`npm run preview` now runs `npm run build` automatically before starting Vite preview.

