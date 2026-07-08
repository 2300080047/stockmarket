import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import { stockApi } from '../services/api';

export default function History() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    stockApi.getHistory()
      .then((res) => setHistory(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load history'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container">
          <h2 className="page-title">Upload History</h2>
          <p className="page-subtitle">Review all your previous stock data analyses.</p>

          {error && <div className="alert alert-danger">{error}</div>}

          <div className="table-card">
            {loading ? (
              <div className="p-4 text-center text-muted">Loading...</div>
            ) : history.length === 0 ? (
              <div className="p-4 text-center text-muted">
                No upload history found. <Link to="/upload">Upload data</Link>
              </div>
            ) : (
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>#</th>
                      <th>Uploaded At</th>
                      <th>File / Source</th>
                      <th>Highest</th>
                      <th>Lowest</th>
                      <th>Average</th>
                      <th>Feed Status</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {history.map((item, idx) => (
                      <tr key={item.uploadId}>
                        <td>{idx + 1}</td>
                        <td>{new Date(item.uploadedAt).toLocaleString()}</td>
                        <td>
                          {item.fileName}
                          <span className="badge bg-secondary ms-2">{item.uploadSource}</span>
                        </td>
                        <td className="text-success">{Number(item.highestPrice).toFixed(2)}</td>
                        <td className="text-danger">{Number(item.lowestPrice).toFixed(2)}</td>
                        <td>{Number(item.averagePrice).toFixed(2)}</td>
                        <td>
                          <span className={item.feedStatus?.includes('Stale') ? 'feed-badge-stale' : 'feed-badge-normal'}>
                            {item.feedStatus}
                          </span>
                        </td>
                        <td>
                          <Link to={`/analysis/${item.uploadId}`} className="btn btn-sm btn-outline-primary">
                            Details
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
