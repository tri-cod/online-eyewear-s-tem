import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { orderApi } from '../api/orderApi';
import Pagination from '../components/common/Pagination';
import type { OrderListItem } from '../types/order';
import type { PageData } from '../types/product';
import { formatCurrency } from '../utils/formatCurrency';

export default function MyOrdersPage() {
  const [page, setPage] = useState(0);
  const [data, setData] = useState<PageData<OrderListItem>>({
    content: [],
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true,
  });

  useEffect(() => {
    async function loadOrders() {
      const response = await orderApi.getMyOrders({ page, size: 10 });
      setData(response.data.data);
    }

    void loadOrders();
  }, [page]);

  return (
    <div>
      <h1>My Orders</h1>
      <div style={{ display: 'grid', gap: 8 }}>
        {data.content.map((order) => (
          <Link key={order.id} className="card" to={`/orders/${order.id}`}>
            <strong>{order.orderCode}</strong>
            <div>Status: {order.status}</div>
            <div>Total: {formatCurrency(order.totalAmount)}</div>
          </Link>
        ))}
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
    </div>
  );
}
