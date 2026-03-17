import { zodResolver } from '@hookform/resolvers/zod';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
const schema = z.object({ email: z.string().email('Email invalid'), password: z.string().min(1) });
type LoginFormData = z.infer<typeof schema>;
export default function LoginForm({ loading, onSubmit }: { loading?: boolean; onSubmit: (data: LoginFormData) => void | Promise<void> }) {
  const { register, handleSubmit, formState: { errors } } = useForm<LoginFormData>({ resolver: zodResolver(schema) });
  return (
    <form className="card" onSubmit={handleSubmit(onSubmit)} style={{ display: 'grid', gap: 12 }}>
      <h2>Login</h2>
      <div><input className="input" placeholder="Email" {...register('email')} />{errors.email && <small style={{ color: 'red' }}>{errors.email.message}</small>}</div>
      <div><input className="input" placeholder="Password" type="password" {...register('password')} />{errors.password && <small style={{ color: 'red' }}>{errors.password.message}</small>}</div>
      <button className="btn btn-primary" type="submit" disabled={loading}>{loading ? 'Loading...' : 'Login'}</button>
    </form>
  );
}
