import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getImageUrl } from '../services/api';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const picUrl = getImageUrl(user?.profilePic);
  const displayName = user?.fullName || user?.username;

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
      <div className="container">
        <Link className="navbar-brand navbar-brand-custom" to="/dashboard">
          Stock Tick Analyzer
        </Link>
        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarNav"
        >
          <span className="navbar-toggler-icon" />
        </button>
        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            <li className="nav-item">
              <Link className="nav-link" to="/dashboard">Dashboard</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/upload">Upload Data</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/history">My History</Link>
            </li>
            {isAdmin && (
              <li className="nav-item">
                <Link className="nav-link" to="/admin">Admin Panel</Link>
              </li>
            )}
          </ul>
          <div className="d-flex align-items-center gap-3">
            <Link to="/profile" className="navbar-user-link text-decoration-none">
              {picUrl ? (
                <img src={picUrl} alt="Profile" className="navbar-avatar" />
              ) : (
                <div className="navbar-avatar navbar-avatar-placeholder">
                  {(displayName || '?').charAt(0).toUpperCase()}
                </div>
              )}
              <span className="text-light small">
                {displayName}
                <span className="role-badge ms-2">
                  {isAdmin ? 'ADMIN' : 'USER'}
                </span>
              </span>
            </Link>
            <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
}
