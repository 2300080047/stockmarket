import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Signup() {
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    username: '',
    email: '',
    password: '',
    confirmPassword: '',
  });
  const [error, setError] = useState('');
  const { signup, loading } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match');
      return;
    }

    try {
      await signup({
        firstName: form.firstName,
        lastName: form.lastName,
        username: form.username,
        email: form.email,
        password: form.password,
      });
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Signup failed. Please try again.');
    }
  };

  return (
    <div className="auth-page auth-page-signup">
      <div className="auth-overlay" />
      <div className="auth-container auth-container-wide">
        <div className="auth-card auth-card-glass auth-card-wide">
          <div className="auth-brand">
            <div className="auth-logo">📈</div>
            <h1>Create Account</h1>
            <p>Join the Stock Tick Analyzer platform</p>
          </div>

          {error && <div className="alert alert-danger auth-alert">{error}</div>}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="row g-3">
              <div className="col-md-6">
                <div className="form-floating">
                  <input
                    type="text"
                    name="firstName"
                    className="form-control auth-input"
                    id="firstName"
                    placeholder="First Name"
                    value={form.firstName}
                    onChange={handleChange}
                    required
                  />
                  <label htmlFor="firstName">First Name</label>
                </div>
              </div>
              <div className="col-md-6">
                <div className="form-floating">
                  <input
                    type="text"
                    name="lastName"
                    className="form-control auth-input"
                    id="lastName"
                    placeholder="Last Name"
                    value={form.lastName}
                    onChange={handleChange}
                    required
                  />
                  <label htmlFor="lastName">Last Name</label>
                </div>
              </div>
            </div>

            <div className="form-floating mt-3">
              <input
                type="text"
                name="username"
                className="form-control auth-input"
                id="username"
                placeholder="Username"
                value={form.username}
                onChange={handleChange}
                required
                minLength={3}
              />
              <label htmlFor="username">Username</label>
            </div>

            <div className="form-floating mt-3">
              <input
                type="email"
                name="email"
                className="form-control auth-input"
                id="email"
                placeholder="Email"
                value={form.email}
                onChange={handleChange}
                required
              />
              <label htmlFor="email">Email</label>
            </div>

            <div className="form-floating mt-3">
              <input
                type="password"
                name="password"
                className="form-control auth-input"
                id="password"
                placeholder="Password"
                value={form.password}
                onChange={handleChange}
                required
                minLength={6}
              />
              <label htmlFor="password">Password</label>
            </div>

            <div className="form-floating mt-3">
              <input
                type="password"
                name="confirmPassword"
                className="form-control auth-input"
                id="confirmPassword"
                placeholder="Confirm Password"
                value={form.confirmPassword}
                onChange={handleChange}
                required
              />
              <label htmlFor="confirmPassword">Confirm Password</label>
            </div>

            <button type="submit" className="btn btn-auth-primary w-100 mt-4" disabled={loading}>
              {loading ? 'Creating account...' : 'Sign Up'}
            </button>
          </form>

          <p className="auth-footer-text">
            Already have an account? <Link to="/login" className="auth-link">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
