import { useEffect, useState } from 'react';
import axiosClient, { ApiResponse } from '../../api/axiosClient';
import { formatCurrency } from '../../utils/formatCurrency';

interface DashboardData {
  totalOrders: number; completedOrders: number; pendingOrders: number;
  cancelledOrders: number; revenue: number; totalCustomers: number; lowStockProducts: number;
}

function MetricCard({ label, value, highlight, warn }: { label: string; value: string; highlight?: boolean; warn?: boolean }) {
  return (
    <div className="card" style={{ textAlign: 'center' }}>
      <p style={{ color: '#64748b', marginBottom: 4 }}>{label}</p>
      <strong style={{ fontSize: 22, color: highlight ? '#2563eb' : warn ? '#ef4444' : '#0f172a' }}>{value}</strong>
    </div>
  );
}

export default function DashboardPage() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');

  async function load() {
    const res = await axiosClient.get<ApiResponse<DashboardData>>('/manager/dashboard', {
      params: { fromDate: fromDate || undefined, toDate: toDate || undefined },
    });
    setData(res.data.data);
  }

  useEffect(() => { void load(); }, []);

  return (
    <div>
      <h1>Manager Dashboard</h1>
      <div style={{ display: 'flex', gap: 8, marginBottom: 16 }}>
        <input className="input" type="date" style={{ width: 160 }} value={fromDate} onChange={(e) => setFromDate(e.target.value)} />
        <input className="input" type="date" style={{ width: 160 }} value={toDate} onChange={(e) => setToDate(e.target.value)} />
        <button className="btn btn-primary" onClick={load}>Apply</button>
      </div>
      {!data ? (
        <p>Loading...</p>
      ) : (
        <div style={{ display: 'grid', gap: 12, gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))' }}>
          <MetricCard label="Total orders" value={String(data.totalOrders)} />
          <MetricCard label="Completed" value={String(data.completedOrders)} />
          <MetricCard label="Pending" value={String(data.pendingOrders)} />
          <MetricCard label="Cancelled" value={String(data.cancelledOrders)} />
          <MetricCard label="Revenue" value={formatCurrency(data.revenue)} highlight />
          <MetricCard label="Total customers" value={String(data.totalCustomers)} />
          <MetricCard label="Low-stock products" value={String(data.lowStockProducts)} warn={data.lowStockProducts > 0} />
        </div>
      )}
    </div>
  );
}
