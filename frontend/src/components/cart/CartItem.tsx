import type { CartItem as CartItemType } from '../../types/cart';
import { formatCurrency } from '../../utils/formatCurrency';

interface CartItemProps {
  item: CartItemType;
  onUpdateQuantity: (id: number, quantity: number) => void;
  onDelete: (id: number) => void;
}

export default function CartItem({ item, onUpdateQuantity, onDelete }: CartItemProps) {
  return (
    <div className="card" style={{ marginBottom: 10 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h4 style={{ margin: 0 }}>{item.productName}</h4>
          <small>
            {item.color ?? '-'} / {item.size ?? '-'}
          </small>
          <div>{formatCurrency(item.totalPrice)}</div>
        </div>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <input
            className="input"
            type="number"
            min={1}
            style={{ width: 70 }}
            value={item.quantity}
            onChange={(e) => onUpdateQuantity(item.id, Number(e.target.value))}
          />
          <button className="btn" onClick={() => onDelete(item.id)}>
            Remove
          </button>
        </div>
      </div>
    </div>
  );
}

