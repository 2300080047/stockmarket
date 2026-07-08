import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import Navbar from '../components/Navbar';
import AnalysisSummary from '../components/AnalysisSummary';
import PriceChart from '../components/PriceChart';
import { useAuth } from '../context/AuthContext';
import { stockApi, adminApi } from '../services/api';

export default function AnalysisDetail() {
  const { id } = useParams();
  const { isAdmin } = useAuth();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchAnalysis = isAdmin
      ? adminApi.getAnalysis(id)
      : stockApi.getAnalysis(id);

    fetchAnalysis
      .then((res) => setAnalysis(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load analysis'))
      .finally(() => setLoading(false));
  }, [id, isAdmin]);

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container">
          <div className="d-flex justify-content-between align-items-start mb-3">
            <div>
              <h2 className="page-title">Analysis Report</h2>
              <p className="page-subtitle mb-0">
                {analysis ? `Uploaded ${new Date(analysis.uploadedAt).toLocaleString()} by ${analysis.uploadedBy}` : 'Loading...'}
              </p>
            </div>
            <Link to="/history" className="btn btn-outline-secondary btn-sm">Back to History</Link>
          </div>

          {loading && <div className="text-center text-muted py-5">Loading analysis...</div>}
          {error && <div className="alert alert-danger">{error}</div>}

          {analysis && (
            <>
              <div className="mb-3">
                <span className="badge bg-primary me-2">{analysis.uploadSource}</span>
                <span className="text-muted">{analysis.fileName}</span>
              </div>
              <AnalysisSummary analysis={analysis} />
              <PriceChart ticks={analysis.ticks} />
              <div className="table-card mt-4">
                <div className="p-3 border-bottom">
                  <h5 className="mb-0">Tick Data</h5>
                </div>
                <div className="table-responsive">
                  <table className="table table-hover mb-0">
                    <thead className="table-light">
                      <tr>
                        <th>Index</th>
                        <th>Time</th>
                        <th>Price</th>
                      </tr>
                    </thead>
                    <tbody>
                      {analysis.ticks.map((t) => (
                        <tr
                          key={t.index}
                          className={
                            t.index === analysis.highPriceIndex
                              ? 'table-success'
                              : t.index === analysis.lowPriceIndex
                              ? 'table-danger'
                              : ''
                          }
                        >
                          <td>{t.index}</td>
                          <td>{t.time}</td>
                          <td>{Number(t.price).toFixed(2)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
