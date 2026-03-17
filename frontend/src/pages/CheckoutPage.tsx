import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { addressApi } from '../api/addressApi';
import { orderApi } from '../api/orderApi';
import AddressForm, { AddressFormData } from '../components/forms/AddressForm';
import type { Address } from '../types/shared';

export default function CheckoutPage() {
  const [addresses, setAddresses] = useState<Address[]>([]);
  const [selectedAddressId, setSelectedAddressId] = useState<number | undefined>(undefined);
  const [message, setMessage] = useState('');
  const navigate = useNavigate();

  async function loadAddresses() {
    const response = await addressApi.getMyAddresses();
    setAddresses(response.data.data);
    const defaultAddress = response.data.data.find((item) => item.isDefault);
    setSelectedAddressId(defaultAddress?.id ?? response.data.data[0]?.id);
  }

  useEffect(() => {
    void loadAddresses();
  }, []);

  async function createAddress(data: AddressFormData) {
    await addressApi.create(data);
    await loadAddresses();
  }

  async function checkout() {
    if (!selectedAddressId) {
      setMessage('Please choose address');
      return;
    }

    const response = await orderApi.checkout({
      addressId: selectedAddressId,
      paymentMethod: 'COD',
    });
    navigate(`/orders/${response.data.data.orderId}`);
  }

  return (
    <div style={{ display: 'grid', gap: 16 }}>
      <div className="card">
        <h2>Choose address</h2>
        {addresses.map((address) => (
          <label key={address.id} style={{ display: 'block', marginBottom: 8 }}>
            <input
              type="radio"
              name="address"
              checked={selectedAddressId === address.id}
              onChange={() => setSelectedAddressId(address.id)}
            />{' '}
            {address.receiverName} - {address.receiverPhone} - {address.detailAddress}, {address.ward}, {address.district},{' '}
            {address.province}
          </label>
        ))}
      </div>

      <div className="card">
        <h2>Add new address</h2>
        <AddressForm onSubmit={createAddress} />
      </div>

      <button className="btn btn-primary" onClick={checkout}>
        Place order (COD)
      </button>
      {message && <p style={{ color: 'red' }}>{message}</p>}
    </div>
  );
}
