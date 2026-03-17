import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { addressApi } from '../api/addressApi';
import { prescriptionApi } from '../api/prescriptionApi';
import { useAuth } from '../context/AuthContext';
import type { Address, PrescriptionSummary } from '../types/shared';

export default function ProfilePage() {
  const { user } = useAuth();
  const [addresses, setAddresses] = useState<Address[]>([]);
  const [prescriptions, setPrescriptions] = useState<PrescriptionSummary[]>([]);

  useEffect(() => {
    async function loadData() {
      const [addressesResponse, prescriptionsResponse] = await Promise.all([
        addressApi.getMyAddresses(),
        prescriptionApi.getMine(),
      ]);
      setAddresses(addressesResponse.data.data);
      setPrescriptions(prescriptionsResponse.data.data);
    }
    void loadData();
  }, []);

  return (
    <div style={{ display: 'grid', gap: 16 }}>
      <div className="card">
        <h2>Profile</h2>
        <p>Name: {user?.fullName}</p>
        <p>Email: {user?.email}</p>
        <p>Phone: {user?.phone ?? '-'}</p>
        <p>Role: {user?.role}</p>
      </div>

      <div className="card">
        <h2>Addresses ({addresses.length})</h2>
        {addresses.length === 0 ? <p>No addresses yet.</p> : addresses.map((address) => (
          <div key={address.id} style={{ marginBottom: 6 }}>
            {address.isDefault && <span style={{ color: '#2563eb', marginRight: 6 }}>[Default]</span>}
            {address.receiverName} - {address.receiverPhone} - {address.detailAddress}, {address.ward}, {address.district}, {address.province}
          </div>
        ))}
      </div>

      <div className="card">
        <h2>Prescriptions ({prescriptions.length})</h2>
        {prescriptions.length === 0 ? <p>No prescriptions yet.</p> : prescriptions.map((item) => (
          <div key={item.id} style={{ marginBottom: 6 }}>
            <Link to={`/prescriptions/${item.id}`}>
              #{item.id} - PD: {item.pd} - <strong>{item.status}</strong> - {item.createdAt.slice(0, 10)}
            </Link>
          </div>
        ))}
      </div>
    </div>
  );
}


