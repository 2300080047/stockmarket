import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
export const SERVER_BASE = API_BASE.replace('/api', '');

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const path = window.location.pathname;
    const isAuthPage = ['/login', '/signup', '/forgot-password', '/reset-password'].some(
      (p) => path.startsWith(p)
    );
    if ((error.response?.status === 401 || error.response?.status === 403) && !isAuthPage) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const getImageUrl = (path) => {
  if (!path) return null;
  if (path.startsWith('http')) return path;
  return `${SERVER_BASE}${path}`;
};

export const authApi = {
  login: (username, password) => api.post('/auth/login', { username, password }),
  signup: (data) => api.post('/auth/signup', data),
  forgotPassword: (email) => api.post('/auth/forgot-password', { email }),
  validateResetToken: (token) => api.get('/auth/validate-reset-token', { params: { token } }),
  resetPassword: (token, newPassword) => api.post('/auth/reset-password', { token, newPassword }),
};

export const profileApi = {
  getProfile: () => api.get('/profile'),
  changePassword: (currentPassword, newPassword) =>
    api.post('/profile/change-password', { currentPassword, newPassword }),
  uploadPicture: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/profile/upload-picture', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

export const stockApi = {
  uploadCsv: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/stocks/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  uploadManual: (ticks) => api.post('/stocks/manual', { ticks }),
  getHistory: () => api.get('/stocks/history'),
  getAnalysis: (id) => api.get(`/stocks/analysis/${id}`),
};

export const adminApi = {
  getAllHistory: () => api.get('/admin/history'),
  getAnalysis: (id) => api.get(`/admin/analysis/${id}`),
};

export default api;
