import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Header() {
  const { isAuthenticated, logout, user } = useAuth();

  return (
    <header style={{ background: '#0f172a', color: '#fff' }}>
      <div className="container" style={{ display: 'flex', justifyContent: 'space-between', padding: '12px 0' }}>
        <div style={{ display: 'flex', gap: 16 }}>
          <Link to="/">Online Eyewear</Link>
          <Link to="/products">Products</Link>
          <Link to="/cart">Cart</Link>
          <Link to="/my-orders">My Orders</Link>
        </div>
        <div style={{ display: 'flex', gap: 12 }}>
          {isAuthenticated ? (
            <>
              <Link to="/profile">{user?.fullName}</Link>
              <button className="btn" onClick={logout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}

