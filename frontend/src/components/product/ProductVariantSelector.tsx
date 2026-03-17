import type { ProductVariant } from '../../types/product';
import { formatCurrency } from '../../utils/formatCurrency';

interface ProductVariantSelectorProps {
  variants: ProductVariant[];
  selectedId?: number;
  onSelect: (variant: ProductVariant) => void;
}

export default function ProductVariantSelector({
  variants,
  selectedId,
  onSelect,
}: ProductVariantSelectorProps) {
  return (
    <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8, marginTop: 12 }}>
      {variants.map((variant) => {
        const isSelected = variant.id === selectedId;
        const label = [variant.color, variant.size].filter(Boolean).join(' / ') || `#${variant.id}`;
        const price = variant.salePrice ?? variant.basePrice;
        const outOfStock = variant.status === 'OUT_OF_STOCK' || variant.stockQuantity === 0;

        return (
          <button
            key={variant.id}
            disabled={outOfStock}
            onClick={() => onSelect(variant)}
            style={{
              padding: '6px 14px',
              border: `2px solid ${isSelected ? '#2563eb' : '#d1d5db'}`,
              borderRadius: 6,
              background: isSelected ? '#eff6ff' : '#fff',
              color: outOfStock ? '#9ca3af' : '#111',
              cursor: outOfStock ? 'not-allowed' : 'pointer',
              fontWeight: isSelected ? 600 : 400,
            }}
          >
            {label} — {formatCurrency(price)}
            {outOfStock && ' (Out of stock)'}
          </button>
        );
      })}
    </div>
  );
}

