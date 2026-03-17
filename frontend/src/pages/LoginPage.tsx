import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import LoginForm from '../components/forms/LoginForm';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function onSubmit(values: { email: string; password: string }) {
    setLoading(true);
    setError('');
    try {
      await login(values);
      const from = (location.state as { from?: string } | null)?.from ?? '/';
      navigate(from, { replace: true });
    } catch (e) {
      setError((e as { message?: string }).message ?? 'Login failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <LoginForm loading={loading} onSubmit={onSubmit} />
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <p>
        No account? <Link to="/register">Register</Link>
      </p>
    </>
  );
}
