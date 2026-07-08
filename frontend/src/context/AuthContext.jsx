import { createContext, useContext, useState } from 'react';
import { authApi } from '../services/api';

const AuthContext = createContext(null);

function buildUserData(data) {
  return {
    id: data.id,
    username: data.username,
    email: data.email,
    role: data.role,
    firstName: data.firstName,
    lastName: data.lastName,
    fullName: data.fullName,
    profilePic: data.profilePic,
  };
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });
  const [loading, setLoading] = useState(false);

  const isAuthenticated = !!user && !!localStorage.getItem('token');
  const isAdmin = user?.role === 'ROLE_ADMIN';

  const persistUser = (userData) => {
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
  };

  const login = async (username, password) => {
    setLoading(true);
    try {
      const { data } = await authApi.login(username, password);
      localStorage.setItem('token', data.token);
      const userData = buildUserData(data);
      persistUser(userData);
      return data;
    } finally {
      setLoading(false);
    }
  };

  const signup = async (formData) => {
    setLoading(true);
    try {
      const { data } = await authApi.signup(formData);
      localStorage.setItem('token', data.token);
      const userData = buildUserData(data);
      persistUser(userData);
      return data;
    } finally {
      setLoading(false);
    }
  };

  const updateUser = (updates) => {
    const updated = { ...user, ...updates };
    persistUser(updated);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{ user, isAuthenticated, isAdmin, loading, login, signup, logout, updateUser }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
