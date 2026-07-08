import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import { useAuth } from '../context/AuthContext';
import { stockApi } from '../services/api';

export default function Dashboard() {
  const { user } = useAuth();
  const [history, setHistory] = useState([]);
  const [totalCount, setTotalCount] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    stockApi.getHistory()
      .then((res) => {
        setHistory(res.data.slice(0, 5));
        setTotalCount(res.data.length);
      })
      .catch(() => setHistory([]))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container">
          <h2 className="page-title">Welcome, {user?.username}</h2>
          <p className="page-subtitle">
            Upload stock tick data and get instant statistical analysis.
          </p>

          <div className="row g-4 mb-4">
            <div className="col-md-4">
              <div className="stat-card text-center">
                <div className="stat-label">Quick Action</div>
                <h5 className="mt-2">Upload CSV</h5>
                <p className="text-muted small">Analyze tick data from a CSV file</p>
                <Link to="/upload" className="btn btn-primary btn-sm">Upload Now</Link>
              </div>
            </div>
            <div className="col-md-4">
              <div className="stat-card text-center">
                <div className="stat-label">Quick Action</div>
                <h5 className="mt-2">Manual Entry</h5>
                <p className="text-muted small">Enter prices one tick at a time</p>
                <Link to="/upload?mode=manual" className="btn btn-outline-primary btn-sm">Enter Data</Link>
              </div>
            </div>
            <div className="col-md-4">
              <div className="stat-card text-center">
                <div className="stat-label">Total Analyses</div>
                <div className="stat-value">{loading ? '...' : totalCount}</div>
                <p className="text-muted small mb-2">View your upload history</p>
                <Link to="/history" className="btn btn-outline-secondary btn-sm">View History</Link>
              </div>
            </div>
          </div>

          <div className="table-card">
            <div className="p-3 border-bottom">
              <h5 className="mb-0">Recent Analyses</h5>
            </div>
            {loading ? (
              <div className="p-4 text-center text-muted">Loading...</div>
            ) : history.length === 0 ? (
              <div className="p-4 text-center text-muted">
                No analyses yet. <Link to="/upload">Upload your first dataset</Link>
              </div>
            ) : (
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>Date</th>
                      <th>Source</th>
                      <th>High</th>
                      <th>Low</th>
                      <th>Avg</th>
                      <th>Feed</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {history.map((item) => (
                      <tr key={item.uploadId} className="history-row">
                        <td>{new Date(item.uploadedAt).toLocaleString()}</td>
                        <td><span className="badge bg-secondary">{item.uploadSource}</span></td>
                        <td>{Number(item.highestPrice).toFixed(2)}</td>
                        <td>{Number(item.lowestPrice).toFixed(2)}</td>
                        <td>{Number(item.averagePrice).toFixed(2)}</td>
                        <td>
                          <span className={item.feedStatus?.includes('Stale') ? 'feed-badge-stale' : 'feed-badge-normal'}>
                            {item.feedStatus?.includes('Stale') ? 'Stale' : 'Normal'}
                          </span>
                        </td>
                        <td>
                          <Link to={`/analysis/${item.uploadId}`} className="btn btn-sm btn-link">View</Link>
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
