import { useEffect, useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import { productApi } from '../api/productApi';
import ProductVariantSelector from '../components/product/ProductVariantSelector';
import type { ProductDetail, ProductVariant } from '../types/product';
import { formatCurrency } from '../utils/formatCurrency';

export default function ProductDetailPage() {
  const { id } = useParams();
  const [product, setProduct] = useState<ProductDetail | null>(null);
  const [selectedVariant, setSelectedVariant] = useState<ProductVariant | undefined>(undefined);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState('');

  useEffect(() => {
    async function fetchDetail() {
      if (!id) {
        return;
      }
      const response = await productApi.getById(Number(id));
      setProduct(response.data.data);
      setSelectedVariant(response.data.data.variants[0]);
    }

    void fetchDetail();
  }, [id]);

  const price = useMemo(() => {
    if (!selectedVariant) {
      return 0;
    }

    return selectedVariant.salePrice ?? selectedVariant.basePrice;
  }, [selectedVariant]);

  async function addToCart() {
    if (!selectedVariant) {
      return;
    }

    await cartApi.addItem({
      productVariantId: selectedVariant.id,
      quantity,
      orderType: 'IN_STOCK',
    });
    setMessage('Added to cart');
  }

  if (!product) {
    return <div>Loading...</div>;
  }

  return (
    <div className="card">
      <h1>{product.name}</h1>
      <p>{product.description}</p>
      <p>Price: {formatCurrency(price)}</p>
      <ProductVariantSelector
        variants={product.variants}
        selectedId={selectedVariant?.id}
        onSelect={setSelectedVariant}
      />
      <div style={{ marginTop: 12, display: 'flex', gap: 8 }}>
        <input
          className="input"
          type="number"
          min={1}
          value={quantity}
          style={{ width: 80 }}
          onChange={(event) => setQuantity(Number(event.target.value))}
        />
        <button className="btn btn-primary" onClick={addToCart}>
          Add to cart
        </button>
      </div>
      {message && <p style={{ color: 'green' }}>{message}</p>}
    </div>
  );
}
