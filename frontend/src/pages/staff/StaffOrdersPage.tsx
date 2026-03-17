import { useEffect, useState } from 'react';
import type { CSSProperties } from 'react';
import { staffApi } from '../../api/staffApi';
import Pagination from '../../components/common/Pagination';
import type { OrderStatus } from '../../types/order';
import type { OrderType } from '../../types/cart';
import type { StaffOrderListItem } from '../../types/internal';
import type { PageData } from '../../types/product';
import { formatCurrency } from '../../utils/formatCurrency';

const ORDER_STATUSES: OrderStatus[] = [
  'PENDING', 'WAITING_PRESCRIPTION_REVIEW', 'PRESCRIPTION_NEEDS_UPDATE',
  'CONFIRMED', 'PROCESSING', 'WAITING_FOR_RESTOCK',
  'READY_TO_SHIP', 'SHIPPING', 'COMPLETED', 'CANCELLED', 'RETURN_REQUESTED', 'REFUNDED',
];

export default function StaffOrdersPage() {
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState<OrderStatus | ''>('');
  const [orderType, setOrderType] = useState<OrderType | ''>('');
  const [keyword, setKeyword] = useState('');
  const [data, setData] = useState<PageData<StaffOrderListItem>>({
    content: [], page: 0, size: 10, totalElements: 0, totalPages: 0, first: true, last: true,
  });
  const [actionMsg, setActionMsg] = useState('');

  async function load() {
    const res = await staffApi.getOrders({
      page,
      size: 10,
      status: status || undefined,
      orderType: orderType || undefined,
      keyword: keyword || undefined,
    });
    setData(res.data.data);
  }

  useEffect(() => { void load(); }, [page, status, orderType, keyword]);

  async function handleConfirm(orderId: number) {
    await staffApi.confirm(orderId);
    setActionMsg(`Order #${orderId} confirmed`);
    await load();
  }

  async function handleStatus(orderId: number, newStatus: OrderStatus) {
    await staffApi.updateStatus(orderId, { status: newStatus });
    setActionMsg(`Order #${orderId} updated to ${newStatus}`);
    await load();
  }

  return (
    <div>
      <h1>Staff Orders</h1>
      {actionMsg && <p style={{ color: 'green' }}>{actionMsg}</p>}

      {/* Filters */}
      <div style={{ display: 'flex', gap: 8, marginBottom: 12, flexWrap: 'wrap' }}>
        <input
          className="input" style={{ width: 200 }}
          placeholder="Keyword (code / name / email)"
          value={keyword}
          onChange={(e) => { setPage(0); setKeyword(e.target.value); }}
        />
        <select className="input" style={{ width: 180 }} value={status} onChange={(e) => { setPage(0); setStatus(e.target.value as OrderStatus | ''); }}>
          <option value="">All statuses</option>
          {ORDER_STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
        </select>
        <select className="input" style={{ width: 180 }} value={orderType} onChange={(e) => { setPage(0); setOrderType(e.target.value as OrderType | ''); }}>
          <option value="">All types</option>
          <option value="IN_STOCK">IN_STOCK</option>
          <option value="PRE_ORDER">PRE_ORDER</option>
          <option value="PRESCRIPTION_ORDER">PRESCRIPTION_ORDER</option>
        </select>
      </div>

      {data.content.length === 0 ? (
        <p>No orders found.</p>
      ) : (
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr>
              {['Code', 'Customer', 'Type', 'Status', 'Payment', 'Total', 'Actions'].map((h) => (
                <th key={h} style={{ border: '1px solid #e2e8f0', padding: '8px 10px', background: '#f8fafc', textAlign: 'left' }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {data.content.map((order) => (
              <tr key={order.id}>
                <td style={td}>{order.orderCode}</td>
                <td style={td}>{order.customerName}<br /><small>{order.customerEmail}</small></td>
                <td style={td}>{order.orderType}</td>
                <td style={td}>{order.status}</td>
                <td style={td}>{order.paymentStatus}</td>
                <td style={td}>{formatCurrency(order.totalAmount)}</td>
                <td style={td}>
                  <div style={{ display: 'flex', gap: 4, flexWrap: 'wrap' }}>
                    {order.status === 'PENDING' && (
                      <button className="btn btn-primary" style={{ padding: '4px 8px' }} onClick={() => handleConfirm(order.id)}>
                        Confirm
                      </button>
                    )}
                    {['CONFIRMED', 'PROCESSING'].includes(order.status) && (
                      <button className="btn" style={{ padding: '4px 8px' }} onClick={() => handleStatus(order.id, 'READY_TO_SHIP')}>
                        Ready to ship
                      </button>
                    )}
                    {order.status === 'READY_TO_SHIP' && (
                      <button className="btn" style={{ padding: '4px 8px' }} onClick={() => handleStatus(order.id, 'SHIPPING')}>
                        Ship
                      </button>
                    )}
                    {order.status === 'SHIPPING' && (
                      <button className="btn" style={{ padding: '4px 8px' }} onClick={() => handleStatus(order.id, 'COMPLETED')}>
                        Complete
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
    </div>
  );
}

const td: CSSProperties = { border: '1px solid #e2e8f0', padding: '8px 10px', verticalAlign: 'top' };
