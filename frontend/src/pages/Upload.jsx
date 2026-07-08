import { useState, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import Navbar from '../components/Navbar';
import AnalysisSummary from '../components/AnalysisSummary';
import PriceChart from '../components/PriceChart';
import { stockApi } from '../services/api';

export default function Upload() {
  const [searchParams] = useSearchParams();
  const initialMode = searchParams.get('mode') === 'manual' ? 'manual' : 'csv';
  const [mode, setMode] = useState(initialMode);
  const [file, setFile] = useState(null);
  const [ticks, setTicks] = useState([{ time: '09:15', price: '' }]);
  const [analysis, setAnalysis] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
    setError('');
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.currentTarget.classList.remove('dragover');
    const dropped = e.dataTransfer.files[0];
    if (dropped) {
      setFile(dropped);
      setError('');
    }
  };

  const addTick = () => {
    setTicks([...ticks, { time: '', price: '' }]);
  };

  const removeTick = (index) => {
    if (ticks.length > 1) {
      setTicks(ticks.filter((_, i) => i !== index));
    }
  };

  const updateTick = (index, field, value) => {
    const updated = [...ticks];
    updated[index][field] = value;
    setTicks(updated);
  };

  const handleCsvUpload = async () => {
    if (!file) {
      setError('Please select a CSV file');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const { data } = await stockApi.uploadCsv(file);
      setAnalysis(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed');
    } finally {
      setLoading(false);
    }
  };

  const handleManualUpload = async () => {
    const validTicks = ticks.filter((t) => t.time && t.price);
    if (validTicks.length === 0) {
      setError('Enter at least one valid tick');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const payload = validTicks.map((t) => ({
        time: t.time,
        price: parseFloat(t.price),
      }));
      const { data } = await stockApi.uploadManual(payload);
      setAnalysis(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Submission failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container">
          <h2 className="page-title">Upload Stock Data</h2>
          <p className="page-subtitle">Upload a CSV file or enter tick data manually.</p>

          <ul className="nav nav-tabs mb-4">
            <li className="nav-item">
              <button
                className={`nav-link ${mode === 'csv' ? 'active' : ''}`}
                onClick={() => { setMode('csv'); setAnalysis(null); setError(''); }}
              >
                CSV Upload
              </button>
            </li>
            <li className="nav-item">
              <button
                className={`nav-link ${mode === 'manual' ? 'active' : ''}`}
                onClick={() => { setMode('manual'); setAnalysis(null); setError(''); }}
              >
                Manual Entry
              </button>
            </li>
          </ul>

          {error && <div className="alert alert-danger">{error}</div>}

          {!analysis ? (
            <>
              {mode === 'csv' ? (
                <div>
                  <div
                    className="upload-zone mb-3"
                    onClick={() => fileInputRef.current?.click()}
                    onDragOver={(e) => { e.preventDefault(); e.currentTarget.classList.add('dragover'); }}
                    onDragLeave={(e) => e.currentTarget.classList.remove('dragover')}
                    onDrop={handleDrop}
                  >
                    <input
                      ref={fileInputRef}
                      type="file"
                      accept=".csv"
                      className="d-none"
                      onChange={handleFileChange}
                    />
                    <div className="text-muted">
                      <strong>Click to browse</strong> or drag & drop a CSV file
                    </div>
                    <small className="text-muted">Format: Time,Price (e.g. 09:15,100)</small>
                    {file && <div className="mt-2 text-primary fw-semibold">{file.name}</div>}
                  </div>
                  <button
                    className="btn btn-primary"
                    onClick={handleCsvUpload}
                    disabled={loading || !file}
                  >
                    {loading ? 'Analyzing...' : 'Analyze CSV'}
                  </button>
                </div>
              ) : (
                <div>
                  {ticks.map((tick, index) => (
                    <div key={index} className="manual-tick-row row g-2 align-items-center">
                      <div className="col-md-4">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="Time (09:15)"
                          value={tick.time}
                          onChange={(e) => updateTick(index, 'time', e.target.value)}
                        />
                      </div>
                      <div className="col-md-4">
                        <input
                          type="number"
                          step="0.01"
                          className="form-control form-control-sm"
                          placeholder="Price"
                          value={tick.price}
                          onChange={(e) => updateTick(index, 'price', e.target.value)}
                        />
                      </div>
                      <div className="col-md-4">
                        <button
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => removeTick(index)}
                          disabled={ticks.length === 1}
                        >
                          Remove
                        </button>
                      </div>
                    </div>
                  ))}
                  <div className="mt-3 d-flex gap-2">
                    <button className="btn btn-outline-secondary btn-sm" onClick={addTick}>
                      + Add Tick
                    </button>
                    <button
                      className="btn btn-primary"
                      onClick={handleManualUpload}
                      disabled={loading}
                    >
                      {loading ? 'Analyzing...' : 'Analyze Data'}
                    </button>
                  </div>
                </div>
              )}
            </>
          ) : (
            <div>
              <div className="d-flex justify-content-between align-items-center mb-3">
                <h4 className="mb-0">Analysis Results</h4>
                <div className="d-flex gap-2">
                  <button className="btn btn-outline-secondary btn-sm" onClick={() => setAnalysis(null)}>
                    New Upload
                  </button>
                  <button
                    className="btn btn-primary btn-sm"
                    onClick={() => navigate(`/analysis/${analysis.uploadId}`)}
                  >
                    View Full Report
                  </button>
                </div>
              </div>
              <AnalysisSummary analysis={analysis} />
              <PriceChart ticks={analysis.ticks} />
              <div className="table-card mt-4">
                <div className="table-responsive">
                  <table className="table table-sm mb-0">
                    <thead className="table-light">
                      <tr>
                        <th>Index</th>
                        <th>Time</th>
                        <th>Price</th>
                      </tr>
                    </thead>
                    <tbody>
                      {analysis.ticks.map((t) => (
                        <tr key={t.index}>
                          <td>{t.index}</td>
                          <td>{t.time}</td>
                          <td>{Number(t.price).toFixed(2)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
