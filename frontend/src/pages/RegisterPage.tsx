import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import RegisterForm from '../components/forms/RegisterForm';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function onSubmit(values: { fullName: string; email: string; phone: string; password: string }) {
    setLoading(true);
    setError('');
    try {
      await register(values);
      navigate('/login');
    } catch (e) {
      setError((e as { message?: string }).message ?? 'Register failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <RegisterForm loading={loading} onSubmit={onSubmit} />
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <p>
        Already have account? <Link to="/login">Login</Link>
      </p>
    </>
  );
}
