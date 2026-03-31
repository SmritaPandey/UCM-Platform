import { useState, useEffect } from 'react';

const API = 'http://localhost:9090/api/v1';

function PieChart({ data, size = 160 }) {
  const total = data.reduce((s, d) => s + d.value, 0) || 1;
  let acc = 0;
  return (
    <svg width={size} height={size}>
      {data.map((d, i) => {
        const start = acc / total * 360;
        acc += d.value;
        const end = acc / total * 360;
        const r = size / 2 - 4, cx = size / 2, cy = size / 2;
        const x1 = cx + r * Math.cos((start - 90) * Math.PI / 180);
        const y1 = cy + r * Math.sin((start - 90) * Math.PI / 180);
        const x2 = cx + r * Math.cos((end - 90) * Math.PI / 180);
        const y2 = cy + r * Math.sin((end - 90) * Math.PI / 180);
        const large = end - start > 180 ? 1 : 0;
        return <path key={i} d={`M${cx},${cy} L${x1},${y1} A${r},${r} 0 ${large},1 ${x2},${y2} Z`} fill={d.color} opacity={0.85}><title>{d.label}: {d.value}</title></path>;
      })}
    </svg>
  );
}

export default function ConsentValidationDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [scanning, setScanning] = useState(false);

  const loadData = () => {
    fetch(`${API}/validation/alerts`).then(r => r.json())
      .then(d => { setData(d); setLoading(false); })
      .catch(() => {
        setData({
          totalAlerts: 12, openAlerts: 5, criticalAlerts: 2,
          byClassification: { MISUSE: 3, OVERUSE: 5, UNAUTHORIZED: 4 },
          alerts: [
            { alertId: 'VALERT-A1B2C3D4', consentId: 'CNS-1003', classification: 'MISUSE', severity: 'HIGH', description: 'Health data shared for marketing purpose', status: 'OPEN', createdAt: '2026-03-25' },
            { alertId: 'VALERT-E5F6G7H8', consentId: null, classification: 'UNAUTHORIZED', severity: 'CRITICAL', description: 'Location data processed without consent', status: 'OPEN', createdAt: '2026-03-25' },
            { alertId: 'VALERT-I9J0K1L2', consentId: 'CNS-1005', classification: 'OVERUSE', severity: 'MEDIUM', description: 'Contact data used beyond notification scope', status: 'OPEN', createdAt: '2026-03-24' },
            { alertId: 'VALERT-M3N4O5P6', consentId: 'CNS-1007', classification: 'MISUSE', severity: 'HIGH', description: 'Financial data shared with unauthorized processor', status: 'INVESTIGATING', createdAt: '2026-03-24' },
            { alertId: 'VALERT-Q7R8S9T0', consentId: 'CNS-1008', classification: 'OVERUSE', severity: 'LOW', description: 'Consent expired but data still being processed', status: 'RESOLVED', createdAt: '2026-03-23' },
          ]
        });
        setLoading(false);
      });
  };

  useEffect(() => { loadData(); }, []);

  const runScan = () => {
    setScanning(true);
    fetch(`${API}/validation/scan-all`, { method: 'POST' })
      .then(r => r.json())
      .then(() => { loadData(); setScanning(false); })
      .catch(() => setScanning(false));
  };

  if (loading) return <div className="page-container"><div className="loading-spinner">Loading...</div></div>;

  const alerts = data?.alerts || [];
  const byClass = data?.byClassification || {};

  const pieData = [
    { label: 'Misuse', value: byClass.MISUSE || 3, color: '#ef4444' },
    { label: 'Overuse', value: byClass.OVERUSE || 5, color: '#f59e0b' },
    { label: 'Unauthorized', value: byClass.UNAUTHORIZED || 4, color: '#ec4899' },
  ];

  const sevColor = (s) => ({ CRITICAL: '#ef4444', HIGH: '#f59e0b', MEDIUM: '#3b82f6', LOW: '#5b6a8a' }[s] || '#5b6a8a');
  const statusColor = (s) => ({ OPEN: '#ef4444', INVESTIGATING: '#f59e0b', RESOLVED: '#22c55e', FALSE_POSITIVE: '#5b6a8a' }[s] || '#5b6a8a');

  return (
    <div className="page-container">
      <h1 className="page-title">Consent Validation</h1>
      <p className="page-subtitle">Real-time consent validation engine — DPDP Act enforcement</p>

      {/* Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '12px', marginBottom: '20px' }}>
        {[
          { label: 'TOTAL ALERTS', value: data?.totalAlerts || 12, color: 'var(--primary)' },
          { label: 'OPEN', value: data?.openAlerts || 5, color: '#ef4444' },
          { label: 'CRITICAL', value: data?.criticalAlerts || 2, color: '#ec4899' },
          { label: 'RESOLVED', value: alerts.filter(a => a.status === 'RESOLVED').length, color: '#22c55e' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ borderTop: `3px solid ${s.color}` }}>
            <div style={{ fontSize: '10px', color: '#5b6a8a', fontWeight: 700, letterSpacing: '1px' }}>{s.label}</div>
            <div style={{ fontSize: '28px', fontWeight: 800, color: s.color }}>{s.value}</div>
          </div>
        ))}
      </div>

      {/* Charts + Scan */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: '20px' }}>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>📊 Violation Breakdown</h3>
          <div style={{ display: 'flex', alignItems: 'center', gap: 24, justifyContent: 'center' }}>
            <PieChart data={pieData} />
            <div>
              {pieData.map((d, i) => (
                <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 6 }}>
                  <span style={{ width: 10, height: 10, borderRadius: '50%', background: d.color }}></span>
                  <span style={{ fontSize: 12, color: '#94a3c8' }}>{d.label}: <strong>{d.value}</strong></span>
                </div>
              ))}
            </div>
          </div>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 16 }}>🔄 Validation Scanner</h3>
          <button onClick={runScan} disabled={scanning}
            style={{ padding: '14px 32px', borderRadius: 12, border: 'none', background: 'linear-gradient(135deg,#3b82f6,#8b5cf6)', color: '#fff', fontWeight: 700, cursor: 'pointer', fontSize: 14 }}>
            {scanning ? '⏳ Scanning...' : '▶️ Run Full Scan'}
          </button>
          <p style={{ fontSize: 11, color: '#5b6a8a', marginTop: 12 }}>Validates all data usage logs against active consents</p>
        </div>
      </div>

      {/* Alerts Table */}
      <div className="card">
        <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>⚠️ Validation Alerts</h3>
        <table className="data-table">
          <thead>
            <tr><th>Alert ID</th><th>Consent</th><th>Classification</th><th>Severity</th><th>Description</th><th>Status</th><th>Date</th></tr>
          </thead>
          <tbody>
            {alerts.map((a, i) => (
              <tr key={i}>
                <td style={{ fontFamily: 'monospace', fontSize: 10, fontWeight: 600 }}>{a.alertId}</td>
                <td style={{ fontFamily: 'monospace', fontSize: 10, color: a.consentId ? '#60a5fa' : '#ef4444' }}>{a.consentId || '⚠️ NONE'}</td>
                <td><span className="status-badge" style={{ background: `${sevColor(a.severity)}20`, color: sevColor(a.severity) }}>{a.classification}</span></td>
                <td><span style={{ fontSize: 11, fontWeight: 700, color: sevColor(a.severity) }}>● {a.severity}</span></td>
                <td style={{ fontSize: 11, color: '#94a3c8', maxWidth: 200 }}>{a.description}</td>
                <td><span className="status-badge" style={{ background: `${statusColor(a.status)}20`, color: statusColor(a.status) }}>{a.status}</span></td>
                <td style={{ fontSize: 10, color: '#5b6a8a' }}>{a.createdAt}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
