import { Outlet } from 'react-router-dom';

export default function AuthLayout() {
  return (
    <main className="container" style={{ padding: '40px 0', maxWidth: 420 }}>
      <Outlet />
    </main>
  );
}
