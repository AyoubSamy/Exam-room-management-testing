import { createContext, ReactNode, useEffect, useMemo, useState } from 'react';

export type UserRole = 'ADMIN' | 'TEACHER' | null;

export interface AuthState {
  token: string | null;
  role: UserRole;
  login: (token: string, role: Exclude<UserRole, null>) => void;
  logout: () => void;
}

const defaultState: AuthState = {
  token: null,
  role: null,
  login: () => undefined,
  logout: () => undefined
};

export const AuthContext = createContext<AuthState>(defaultState);

const TOKEN_KEY = 'enset_token';
const ROLE_KEY = 'enset_role';

interface Props {
  children: ReactNode;
}

export const AuthProvider = ({ children }: Props) => {
  const [token, setToken] = useState<string | null>(null);
  const [role, setRole] = useState<UserRole>(null);

  useEffect(() => {
    const storedToken = localStorage.getItem(TOKEN_KEY);
    const storedRole = localStorage.getItem(ROLE_KEY) as UserRole;
    if (storedToken) {
      setToken(storedToken);
      setRole(storedRole ?? null);
    }
  }, []);

  const login = (newToken: string, newRole: Exclude<UserRole, null>) => {
    setToken(newToken);
    setRole(newRole);
    localStorage.setItem(TOKEN_KEY, newToken);
    localStorage.setItem(ROLE_KEY, newRole);
  };

  const logout = () => {
    setToken(null);
    setRole(null);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(ROLE_KEY);
  };

  const value = useMemo<AuthState>(() => ({ token, role, login, logout }), [token, role]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
