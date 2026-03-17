import { zodResolver } from '@hookform/resolvers/zod';
import { useForm } from 'react-hook-form';
import { z } from 'zod';

const schema = z.object({
  fullName: z.string().min(2, 'Full name is too short'),
  email: z.string().email('Invalid email'),
  phone: z.string().min(8, 'Phone is too short'),
  password: z.string().min(6, 'Password must have at least 6 characters'),
});

type RegisterFormData = z.infer<typeof schema>;

interface RegisterFormProps {
  loading?: boolean;
  onSubmit: (data: RegisterFormData) => void | Promise<void>;
}

export default function RegisterForm({ loading, onSubmit }: RegisterFormProps) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegisterFormData>({ resolver: zodResolver(schema) });

  return (
    <form className="card" onSubmit={handleSubmit(onSubmit)} style={{ display: 'grid', gap: 12 }}>
      <h2>Register</h2>
      <div>
        <input className="input" placeholder="Full name" {...register('fullName')} />
        {errors.fullName && <small style={{ color: 'red' }}>{errors.fullName.message}</small>}
      </div>
      <div>
        <input className="input" placeholder="Email" {...register('email')} />
        {errors.email && <small style={{ color: 'red' }}>{errors.email.message}</small>}
      </div>
      <div>
        <input className="input" placeholder="Phone" {...register('phone')} />
        {errors.phone && <small style={{ color: 'red' }}>{errors.phone.message}</small>}
      </div>
      <div>
        <input className="input" placeholder="Password" type="password" {...register('password')} />
        {errors.password && <small style={{ color: 'red' }}>{errors.password.message}</small>}
      </div>
      <button className="btn btn-primary" type="submit" disabled={loading}>
        {loading ? 'Loading...' : 'Create account'}
      </button>
    </form>
  );
}
