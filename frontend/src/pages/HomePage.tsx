import { Link } from 'react-router-dom';

export default function HomePage() {
  return (
    <div className="card">
      <h1>Online Eyewear</h1>
      <p>Browse products, add to cart, checkout, and track your orders.</p>
      <div style={{ display: 'flex', gap: 12 }}>
        <Link className="btn btn-primary" to="/products">
          Shop now
        </Link>
        <Link className="btn" to="/my-orders">
          My orders
        </Link>
      </div>
    </div>
  );
}

