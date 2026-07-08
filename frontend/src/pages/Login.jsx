import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { login, loading } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login(username, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
    }
  };

  return (
    <div className="auth-page auth-page-login">
      <div className="auth-overlay" />
      <div className="auth-container">
        <div className="auth-card auth-card-glass">
          <div className="auth-brand">
            <div className="auth-logo">📈</div>
            <h1>Stock Tick Analyzer</h1>
            <p>Sign in to analyze market data</p>
          </div>

          {error && <div className="alert alert-danger auth-alert">{error}</div>}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="form-floating mb-3">
              <input
                type="text"
                className="form-control auth-input"
                id="username"
                placeholder="Username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                autoFocus
              />
              <label htmlFor="username">Username</label>
            </div>
            <div className="form-floating mb-3">
              <input
                type="password"
                className="form-control auth-input"
                id="password"
                placeholder="Password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
              <label htmlFor="password">Password</label>
            </div>

            <div className="d-flex justify-content-end mb-3">
              <Link to="/forgot-password" className="auth-link-small">Forgot password?</Link>
            </div>

            <button type="submit" className="btn btn-auth-primary w-100" disabled={loading}>
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          <p className="auth-footer-text">
            Don't have an account? <Link to="/signup" className="auth-link">Create one</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
