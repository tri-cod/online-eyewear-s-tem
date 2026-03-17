import { createBrowserRouter } from 'react-router-dom';
import ProtectedRoute from './components/common/ProtectedRoute';
import AdminLayout from './layouts/AdminLayout';
import AuthLayout from './layouts/AuthLayout';
import MainLayout from './layouts/MainLayout';
import AdminUsersPage from './pages/admin/AdminUsersPage';
import CartPage from './pages/CartPage';
import CheckoutPage from './pages/CheckoutPage';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/manager/DashboardPage';
import ManagerProductsPage from './pages/manager/ManagerProductsPage';
import MyOrdersPage from './pages/MyOrdersPage';
import OrderDetailPage from './pages/OrderDetailPage';
import ProductDetailPage from './pages/ProductDetailPage';
import ProductListPage from './pages/ProductListPage';
import ProfilePage from './pages/ProfilePage';
import RegisterPage from './pages/RegisterPage';
import StaffOrdersPage from './pages/staff/StaffOrdersPage';

export const router = createBrowserRouter([
  // ── Public + Customer routes ───────────────────────────────────────────────
  {
    element: <MainLayout />,
    children: [
      { path: '/', element: <HomePage /> },
      { path: '/products', element: <ProductListPage /> },
      { path: '/products/:id', element: <ProductDetailPage /> },
      {
        element: <ProtectedRoute />,
        children: [
          { path: '/cart', element: <CartPage /> },
          { path: '/checkout', element: <CheckoutPage /> },
          { path: '/my-orders', element: <MyOrdersPage /> },
          { path: '/orders/:id', element: <OrderDetailPage /> },
          { path: '/profile', element: <ProfilePage /> },
        ],
      },
    ],
  },
  // ── Auth routes ────────────────────────────────────────────────────────────
  {
    element: <AuthLayout />,
    children: [
      { path: '/login', element: <LoginPage /> },
      { path: '/register', element: <RegisterPage /> },
    ],
  },
  // ── Staff routes ───────────────────────────────────────────────────────────
  {
    path: '/',
    element: <ProtectedRoute roles={['SALES_STAFF', 'OPERATIONS_STAFF', 'MANAGER', 'ADMIN']} />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { path: '/staff/orders', element: <StaffOrdersPage /> },
        ],
      },
    ],
  },
  // ── Manager routes ─────────────────────────────────────────────────────────
  {
    path: '/',
    element: <ProtectedRoute roles={['MANAGER', 'ADMIN']} />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { path: '/manager/products', element: <ManagerProductsPage /> },
          { path: '/manager/dashboard', element: <DashboardPage /> },
        ],
      },
    ],
  },
  // ── Admin routes ───────────────────────────────────────────────────────────
  {
    path: '/',
    element: <ProtectedRoute roles={['ADMIN']} />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { path: '/admin/users', element: <AdminUsersPage /> },
        ],
      },
    ],
  },
]);
