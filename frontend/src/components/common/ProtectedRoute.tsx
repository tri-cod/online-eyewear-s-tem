import { Navigate, Outlet } from 'react-router-dom';
import type { RoleName } from '../../types/auth';
import { useAuth } from '../../context/AuthContext';

interface ProtectedRouteProps {
  roles?: RoleName[];
}

export default function ProtectedRoute({ roles }: ProtectedRouteProps) {
  const { isAuthenticated, loading, hasRole } = useAuth();

  if (loading) {
    return <div className="container" style={{ padding: '20px 0' }}>Loading...</div>;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (roles && !hasRole(roles)) {
    return <Navigate to="/" replace />;
  }

  return <Outlet />;
}

