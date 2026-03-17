import { Link, Outlet } from 'react-router-dom';

export default function AdminLayout() {
  return (
    <div className="container" style={{ padding: '20px 0' }}>
      <nav style={{ display: 'flex', gap: 12, marginBottom: 16 }}>
        <Link to="/staff/orders">Staff orders</Link>
        <Link to="/manager/products">Manager products</Link>
        <Link to="/manager/dashboard">Dashboard</Link>
        <Link to="/admin/users">Admin users</Link>
      </nav>
      <Outlet />
    </div>
  );
}
