import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import CartItem from '../components/cart/CartItem';
import type { Cart } from '../types/cart';
import { formatCurrency } from '../utils/formatCurrency';

export default function CartPage() {
  const [cart, setCart] = useState<Cart | null>(null);

  async function loadCart() {
    const response = await cartApi.getMyCart();
    setCart(response.data.data);
  }

  useEffect(() => {
    void loadCart();
  }, []);

  async function updateQuantity(id: number, quantity: number) {
    if (quantity < 1) {
      return;
    }

    await cartApi.updateItem(id, { quantity });
    await loadCart();
  }

  async function deleteItem(id: number) {
    await cartApi.deleteItem(id);
    await loadCart();
  }

  if (!cart) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <h1>My Cart</h1>
      {cart.items.length === 0 ? (
        <p>Cart is empty.</p>
      ) : (
        <>
          {cart.items.map((item) => (
            <CartItem key={item.id} item={item} onUpdateQuantity={updateQuantity} onDelete={deleteItem} />
          ))}
          <h3>Total: {formatCurrency(cart.totalAmount)}</h3>
          <Link className="btn btn-primary" to="/checkout">
            Checkout
          </Link>
        </>
      )}
    </div>
  );
}
