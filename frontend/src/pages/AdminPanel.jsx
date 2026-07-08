import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import { adminApi } from '../services/api';

export default function AdminPanel() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    adminApi.getAllHistory()
      .then((res) => setHistory(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load admin data'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container">
          <h2 className="page-title">Admin Panel</h2>
          <p className="page-subtitle">View all user uploads across the platform.</p>

          {error && <div className="alert alert-danger">{error}</div>}

          <div className="table-card">
            {loading ? (
              <div className="p-4 text-center text-muted">Loading...</div>
            ) : history.length === 0 ? (
              <div className="p-4 text-center text-muted">No uploads found.</div>
            ) : (
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>#</th>
                      <th>User</th>
                      <th>Uploaded At</th>
                      <th>Source</th>
                      <th>High</th>
                      <th>Low</th>
                      <th>Avg</th>
                      <th>Feed</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {history.map((item, idx) => (
                      <tr key={item.uploadId}>
                        <td>{idx + 1}</td>
                        <td><strong>{item.uploadedBy}</strong></td>
                        <td>{new Date(item.uploadedAt).toLocaleString()}</td>
                        <td>
                          {item.fileName}
                          <span className="badge bg-secondary ms-1">{item.uploadSource}</span>
                        </td>
                        <td>{Number(item.highestPrice).toFixed(2)}</td>
                        <td>{Number(item.lowestPrice).toFixed(2)}</td>
                        <td>{Number(item.averagePrice).toFixed(2)}</td>
                        <td>
                          <span className={item.feedStatus?.includes('Stale') ? 'feed-badge-stale' : 'feed-badge-normal'}>
                            {item.feedStatus?.includes('Stale') ? 'Stale' : 'Normal'}
                          </span>
                        </td>
                        <td>
                          <Link to={`/analysis/${item.uploadId}`} className="btn btn-sm btn-outline-primary">
                            View
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
