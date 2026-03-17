import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { orderApi } from '../api/orderApi';
import type { OrderDetail } from '../types/order';
import { formatCurrency } from '../utils/formatCurrency';

export default function OrderDetailPage() {
  const { id } = useParams();
  const [order, setOrder] = useState<OrderDetail | null>(null);

  async function loadOrder() {
    if (!id) {
      return;
    }

    const response = await orderApi.getById(Number(id));
    setOrder(response.data.data);
  }

  useEffect(() => {
    void loadOrder();
  }, [id]);

  async function cancelOrder() {
    if (!order) {
      return;
    }

    await orderApi.cancel(order.id);
    await loadOrder();
  }

  if (!order) {
    return <div>Loading...</div>;
  }

  return (
    <div className="card">
      <h1>Order {order.orderCode}</h1>
      <p>Status: {order.status}</p>
      <p>Payment: {order.paymentStatus}</p>
      <h3>Items</h3>
      {order.items.map((item) => (
        <div key={item.id} style={{ borderTop: '1px solid #e2e8f0', paddingTop: 8, marginTop: 8 }}>
          <strong>{item.productName}</strong>
          <div>
            {item.quantity} x {formatCurrency(item.unitPrice)}
          </div>
        </div>
      ))}
      <h3>Total: {formatCurrency(order.totalAmount)}</h3>
      {['PENDING', 'CONFIRMED'].includes(order.status) && (
        <button className="btn" onClick={cancelOrder}>
          Cancel order
        </button>
      )}
    </div>
  );
}
