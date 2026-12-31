import { createContext, useMemo, useState } from 'react';
import { useRequiredContext } from './useRequiredContext.js';

const AuthContext = createContext(null);

export function AuthProvider({ children, initialUser = null }) {
  const [user, setUser] = useState(initialUser);

  const value = useMemo(
    () => ({
      user,
      login: (nextUser) => setUser(nextUser),
      logout: () => setUser(null),
    }),
    [user]
  );

  return <AuthContext value={value}>{children}</AuthContext>;
}

export const useAuth = () =>
  useRequiredContext(AuthContext, 'useAuth', 'AuthProvider');
