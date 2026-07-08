import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { authApi } from '../services/api';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const navigate = useNavigate();

  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const [validating, setValidating] = useState(true);
  const [tokenValid, setTokenValid] = useState(false);
  const [expiresIn, setExpiresIn] = useState(0);

  useEffect(() => {
    if (!token) {
      setError('Invalid reset link. Please request a new one.');
      setValidating(false);
      return;
    }

    authApi.validateResetToken(token)
      .then((res) => {
        if (res.data.valid) {
          setTokenValid(true);
          setExpiresIn(res.data.expiresInSeconds);
        } else {
          setError(res.data.message);
        }
      })
      .catch(() => setError('Failed to validate reset link.'))
      .finally(() => setValidating(false));
  }, [token]);

  useEffect(() => {
    if (!tokenValid || expiresIn <= 0) return;

    const timer = setInterval(() => {
      setExpiresIn((prev) => {
        if (prev <= 1) {
          setTokenValid(false);
          setError('Reset link has expired. Please request a new one.');
          clearInterval(timer);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [tokenValid, expiresIn]);

  const formatTime = (seconds) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (password !== confirmPassword) {
      setError('Passwords do not match');
      return;
    }

    setLoading(true);
    try {
      const { data } = await authApi.resetPassword(token, password);
      setMessage(data.message);
      setTimeout(() => navigate('/login'), 2500);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to reset password.');
    } finally {
      setLoading(false);
    }
  };

  if (validating) {
    return (
      <div className="auth-page auth-page-login">
        <div className="auth-overlay" />
        <div className="auth-container">
          <div className="auth-card auth-card-glass text-center">
            <p className="text-muted">Validating reset link...</p>
          </div>
        </div>
      </div>
    );
  }

  if (!tokenValid && !message) {
    return (
      <div className="auth-page auth-page-login">
        <div className="auth-overlay" />
        <div className="auth-container">
          <div className="auth-card auth-card-glass">
            <div className="auth-brand">
              <div className="auth-logo">⚠️</div>
              <h1>Link Expired</h1>
            </div>
            {error && <div className="alert alert-danger auth-alert">{error}</div>}
            <Link to="/forgot-password" className="btn btn-auth-primary w-100">Request New Link</Link>
            <p className="auth-footer-text mt-3">
              <Link to="/login" className="auth-link">Back to Login</Link>
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="auth-page auth-page-login">
      <div className="auth-overlay" />
      <div className="auth-container">
        <div className="auth-card auth-card-glass">
          <div className="auth-brand">
            <div className="auth-logo">🔑</div>
            <h1>Reset Password</h1>
            {tokenValid && (
              <p className="reset-timer">
                Link expires in <strong>{formatTime(expiresIn)}</strong>
              </p>
            )}
          </div>

          {error && <div className="alert alert-danger auth-alert">{error}</div>}
          {message && <div className="alert alert-success auth-alert">{message}</div>}

          {!message && (
            <form onSubmit={handleSubmit} className="auth-form">
              <div className="form-floating mb-3">
                <input
                  type="password"
                  className="form-control auth-input"
                  id="password"
                  placeholder="New Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  minLength={6}
                />
                <label htmlFor="password">New Password</label>
              </div>
              <div className="form-floating mb-3">
                <input
                  type="password"
                  className="form-control auth-input"
                  id="confirmPassword"
                  placeholder="Confirm Password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  required
                />
                <label htmlFor="confirmPassword">Confirm Password</label>
              </div>
              <button type="submit" className="btn btn-auth-primary w-100" disabled={loading}>
                {loading ? 'Resetting...' : 'Reset Password'}
              </button>
            </form>
          )}

          <p className="auth-footer-text">
            <Link to="/login" className="auth-link">Back to Login</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
