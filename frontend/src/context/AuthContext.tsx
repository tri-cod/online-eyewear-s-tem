import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi';
import type { CurrentUser, LoginRequest, RegisterRequest, RoleName } from '../types/auth';
import { storage } from '../utils/storage';

interface AuthContextValue {
  user: CurrentUser | null;
  loading: boolean;
  isAuthenticated: boolean;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => void;
  hasRole: (roles: RoleName[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<CurrentUser | null>(storage.getCurrentUser());
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    async function bootstrap() {
      if (!storage.getAccessToken()) {
        setLoading(false);
        return;
      }

      try {
        const response = await authApi.me();
        setUser(response.data.data);
        storage.setCurrentUser(response.data.data);
      } catch {
        storage.clearAuth();
        setUser(null);
      } finally {
        setLoading(false);
      }
    }

    void bootstrap();
  }, []);

  const value = useMemo<AuthContextValue>(() => ({
    user,
    loading,
    isAuthenticated: Boolean(user),
    async login(payload: LoginRequest) {
      const response = await authApi.login(payload);
      storage.setAccessToken(response.data.data.accessToken);
      storage.setCurrentUser(response.data.data.user);
      setUser(response.data.data.user);
    },
    async register(payload: RegisterRequest) {
      await authApi.register(payload);
    },
    logout() {
      storage.clearAuth();
      setUser(null);
    },
    hasRole(roles: RoleName[]) {
      if (!user) {
        return false;
      }
      return roles.includes(user.role);
    },
  }), [loading, user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}

