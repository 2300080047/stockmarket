export default function AnalysisSummary({ analysis }) {
  if (!analysis) return null;

  const isStale = analysis.feedStatus?.includes('Stale');

  return (
    <div className="row g-3">
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Highest Price</div>
          <div className="stat-value text-success">{Number(analysis.highestPrice).toFixed(2)}</div>
          <small className="text-muted">at {analysis.highPriceTime}</small>
        </div>
      </div>
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Lowest Price</div>
          <div className="stat-value text-danger">{Number(analysis.lowestPrice).toFixed(2)}</div>
          <small className="text-muted">at {analysis.lowPriceTime}</small>
        </div>
      </div>
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Average Price</div>
          <div className="stat-value">{Number(analysis.averagePrice).toFixed(2)}</div>
        </div>
      </div>
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Largest Swing</div>
          <div className="stat-value">{Number(analysis.largestSwing).toFixed(2)}</div>
        </div>
      </div>
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Highest Tick Index</div>
          <div className="stat-value">{analysis.highPriceIndex}</div>
        </div>
      </div>
      <div className="col-md-4 col-6">
        <div className="stat-card">
          <div className="stat-label">Lowest Tick Index</div>
          <div className="stat-value">{analysis.lowPriceIndex}</div>
        </div>
      </div>
      <div className="col-12">
        <div className="stat-card d-flex align-items-center justify-content-between">
          <div>
            <div className="stat-label">Feed Status</div>
            <div className="stat-value" style={{ fontSize: '1.1rem' }}>{analysis.feedStatus}</div>
          </div>
          <span className={isStale ? 'feed-badge-stale' : 'feed-badge-normal'}>
            {isStale ? 'Stale' : 'Normal'}
          </span>
        </div>
      </div>
    </div>
  );
}
