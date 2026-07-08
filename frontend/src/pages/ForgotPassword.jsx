import { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../services/api';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [sent, setSent] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);
    try {
      const { data } = await authApi.forgotPassword(email);
      setMessage(data.message);
      setSent(true);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to send reset link. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page auth-page-login">
      <div className="auth-overlay" />
      <div className="auth-container">
        <div className="auth-card auth-card-glass">
          <div className="auth-brand">
            <div className="auth-logo">🔐</div>
            <h1>Forgot Password</h1>
            <p>Enter your email to receive a reset link (valid for 5 minutes)</p>
          </div>

          {error && <div className="alert alert-danger auth-alert">{error}</div>}
          {message && <div className="alert alert-success auth-alert">{message}</div>}

          {!sent ? (
            <form onSubmit={handleSubmit} className="auth-form">
              <div className="form-floating mb-3">
                <input
                  type="email"
                  className="form-control auth-input"
                  id="email"
                  placeholder="Email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  autoFocus
                />
                <label htmlFor="email">Email Address</label>
              </div>
              <button type="submit" className="btn btn-auth-primary w-100" disabled={loading}>
                {loading ? 'Sending...' : 'Send Reset Link'}
              </button>
            </form>
          ) : (
            <div className="text-center">
              <p className="text-muted small">
                Check your email inbox. The link expires in <strong>5 minutes</strong>.
                If you don't act in time, you'll need to request a new link.
              </p>
              <Link to="/login" className="btn btn-auth-primary w-100 mt-3">Back to Login</Link>
            </div>
          )}

          {!sent && (
            <p className="auth-footer-text">
              Remember your password? <Link to="/login" className="auth-link">Sign in</Link>
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
