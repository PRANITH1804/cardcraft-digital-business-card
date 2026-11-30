import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, setUnauthorizedHandler, tokenStore } from './api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => (tokenStore.get() ? tokenStore.getUser() : null));

  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  // If the server says our token is no longer valid, sign out.
  useEffect(() => {
    setUnauthorizedHandler(logout);
  }, [logout]);

  const handleAuth = useCallback((response) => {
    const profile = { name: response.name, email: response.email };
    tokenStore.set(response.token, profile);
    setUser(profile);
  }, []);

  const login = useCallback(async (email, password) => handleAuth(await api.login({ email, password })), [handleAuth]);
  const register = useCallback(
    async (name, email, password) => handleAuth(await api.register({ name, email, password })),
    [handleAuth],
  );

  const value = useMemo(() => ({ user, login, register, logout }), [user, login, register, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>');
  return ctx;
}
