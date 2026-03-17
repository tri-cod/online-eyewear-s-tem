import { Link } from 'react-router-dom';
import type { ProductSummary } from '../../types/product';
import { formatCurrency } from '../../utils/formatCurrency';

export default function ProductCard({ product }: { product: ProductSummary }) {
  return (
    <div className="card">
      <img
        src={product.thumbnail ?? 'https://via.placeholder.com/400x240?text=Eyewear'}
        alt={product.name}
        style={{ width: '100%', height: 180, objectFit: 'cover', borderRadius: 8 }}
      />
      <h3>{product.name}</h3>
      <p style={{ color: '#64748b' }}>{product.brand ?? 'No brand'}</p>
      <p>
        {formatCurrency(product.minPrice)} - {formatCurrency(product.maxPrice)}
      </p>
      <Link className="btn btn-primary" to={`/products/${product.id}`}>
        View detail
      </Link>
    </div>
  );
}

