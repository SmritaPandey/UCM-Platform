import { useState, useEffect } from 'react';

const API = 'http://localhost:9090/api/v1';

export default function ConnectorDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', sectorCode: 'BFSI', connectorType: 'REST', baseUrl: '', authType: 'NONE' });

  const loadData = () => {
    fetch(`${API}/connectors`).then(r => r.json())
      .then(d => { setData(d); setLoading(false); })
      .catch(() => {
        setData({
          total: 5, healthy: 3, active: 5,
          bySector: { BFSI: 2, HEALTHCARE: 1, TELECOM: 1, GOVERNMENT: 1 },
          connectors: [
            { connectorId: 'CONN-SBI01234', name: 'SBI Core Banking', sectorCode: 'BFSI', connectorType: 'REST', baseUrl: 'https://sbi-cbs.internal/api', healthStatus: 'HEALTHY', syncCount: 342, status: 'ACTIVE', lastSyncAt: '2026-03-25T14:30:00Z' },
            { connectorId: 'CONN-UPI98765', name: 'UPI Gateway', sectorCode: 'BFSI', connectorType: 'REST', baseUrl: 'https://upi.npci.org.in/gateway', healthStatus: 'HEALTHY', syncCount: 1205, status: 'ACTIVE', lastSyncAt: '2026-03-25T14:25:00Z' },
            { connectorId: 'CONN-ABDM4567', name: 'ABDM Health Stack', sectorCode: 'HEALTHCARE', connectorType: 'REST', baseUrl: 'https://abdm.gov.in/api/v1', healthStatus: 'DEGRADED', syncCount: 87, status: 'ACTIVE', lastSyncAt: '2026-03-25T13:00:00Z' },
            { connectorId: 'CONN-TRAI1234', name: 'TRAI Telecom API', sectorCode: 'TELECOM', connectorType: 'REST', baseUrl: 'https://trai.gov.in/consumer/api', healthStatus: 'HEALTHY', syncCount: 56, status: 'ACTIVE', lastSyncAt: '2026-03-25T12:00:00Z' },
            { connectorId: 'CONN-DIGI5678', name: 'DigiLocker Integration', sectorCode: 'GOVERNMENT', connectorType: 'REST', baseUrl: 'https://api.digitallocker.gov.in/v2', healthStatus: 'DOWN', syncCount: 12, status: 'ACTIVE', lastSyncAt: '2026-03-24T18:00:00Z' },
          ]
        });
        setLoading(false);
      });
  };

  useEffect(() => { loadData(); }, []);

  const testConnector = (id) => {
    fetch(`${API}/connectors/${id}/test`, { method: 'POST' })
      .then(r => r.json()).then(() => loadData()).catch(() => {});
  };

  const syncConnector = (id) => {
    fetch(`${API}/connectors/${id}/sync`, { method: 'POST' })
      .then(r => r.json()).then(() => loadData()).catch(() => {});
  };

  const registerConnector = () => {
    fetch(`${API}/connectors`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(form) })
      .then(r => r.json()).then(() => { setShowForm(false); loadData(); }).catch(() => {});
  };

  if (loading) return <div className="page-container"><div className="loading-spinner">Loading...</div></div>;

  const connectors = data?.connectors || [];
  const healthColor = (h) => ({ HEALTHY: '#22c55e', DEGRADED: '#f59e0b', DOWN: '#ef4444', UNKNOWN: '#5b6a8a' }[h] || '#5b6a8a');
  const sectorIcon = (s) => ({ BFSI: '🏦', HEALTHCARE: '🏥', TELECOM: '📡', GOVERNMENT: '🏛️', INSURANCE: '💳' }[s] || '🔗');

  return (
    <div className="page-container">
      <h1 className="page-title">API Connector Dashboard</h1>
      <p className="page-subtitle">External system integration — Plug-and-play sector connectors</p>

      {/* Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '12px', marginBottom: '20px' }}>
        {[
          { label: 'TOTAL CONNECTORS', value: data?.total || 0, color: 'var(--primary)' },
          { label: 'HEALTHY', value: data?.healthy || 0, color: '#22c55e' },
          { label: 'ACTIVE', value: data?.active || 0, color: '#3b82f6' },
          { label: 'SECTORS', value: Object.keys(data?.bySector || {}).length, color: '#8b5cf6' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ borderTop: `3px solid ${s.color}` }}>
            <div style={{ fontSize: '10px', color: '#5b6a8a', fontWeight: 700, letterSpacing: '1px' }}>{s.label}</div>
            <div style={{ fontSize: '28px', fontWeight: 800, color: s.color }}>{s.value}</div>
          </div>
        ))}
      </div>

      {/* Register Button */}
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 12 }}>
        <button onClick={() => setShowForm(!showForm)}
          style={{ padding: '8px 20px', borderRadius: 8, border: 'none', background: 'linear-gradient(135deg,#3b82f6,#8b5cf6)', color: '#fff', fontWeight: 700, cursor: 'pointer', fontSize: 12 }}>
          {showForm ? '✕ Cancel' : '➕ Register Connector'}
        </button>
      </div>

      {/* Registration Form */}
      {showForm && (
        <div className="card" style={{ marginBottom: 16 }}>
          <h3 style={{ fontSize: 14, fontWeight: 700, marginBottom: 12 }}>🔌 Register New Connector</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 12 }}>
            <input placeholder="Connector Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}
              style={{ padding: '8px 12px', borderRadius: 6, border: '1px solid rgba(255,255,255,0.1)', background: 'rgba(255,255,255,0.04)', color: '#f0f4ff', fontSize: 12 }} />
            <select value={form.sectorCode} onChange={e => setForm({ ...form, sectorCode: e.target.value })}
              style={{ padding: '8px 12px', borderRadius: 6, border: '1px solid rgba(255,255,255,0.1)', background: 'rgba(255,255,255,0.04)', color: '#f0f4ff', fontSize: 12 }}>
              {['BFSI', 'HEALTHCARE', 'INSURANCE', 'TELECOM', 'GOVERNMENT'].map(s => <option key={s}>{s}</option>)}
            </select>
            <input placeholder="Base URL" value={form.baseUrl} onChange={e => setForm({ ...form, baseUrl: e.target.value })}
              style={{ padding: '8px 12px', borderRadius: 6, border: '1px solid rgba(255,255,255,0.1)', background: 'rgba(255,255,255,0.04)', color: '#f0f4ff', fontSize: 12 }} />
          </div>
          <button onClick={registerConnector} style={{ marginTop: 12, padding: '8px 24px', borderRadius: 8, border: 'none', background: '#22c55e', color: '#fff', fontWeight: 700, cursor: 'pointer', fontSize: 12 }}>
            ✅ Register
          </button>
        </div>
      )}

      {/* Connectors Table */}
      <div className="card">
        <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>🔗 Registered Connectors</h3>
        <table className="data-table">
          <thead><tr><th>Connector</th><th>Sector</th><th>Type</th><th>Health</th><th>Syncs</th><th>Last Sync</th><th>Actions</th></tr></thead>
          <tbody>
            {connectors.map((c, i) => (
              <tr key={i}>
                <td>
                  <div style={{ fontWeight: 600 }}>{c.name}</div>
                  <div style={{ fontSize: 10, color: '#5b6a8a', fontFamily: 'monospace' }}>{c.connectorId}</div>
                </td>
                <td>{sectorIcon(c.sectorCode)} {c.sectorCode}</td>
                <td><span className="status-badge" style={{ background: 'rgba(59,130,246,0.1)', color: '#60a5fa' }}>{c.connectorType}</span></td>
                <td>
                  <span style={{ display: 'flex', alignItems: 'center', gap: 6, fontWeight: 700, color: healthColor(c.healthStatus), fontSize: 12 }}>
                    <span style={{ width: 8, height: 8, borderRadius: '50%', background: healthColor(c.healthStatus), animation: c.healthStatus === 'HEALTHY' ? 'none' : 'pulse 2s infinite' }}></span>
                    {c.healthStatus}
                  </span>
                </td>
                <td style={{ fontWeight: 700, color: '#f0f4ff' }}>{c.syncCount}</td>
                <td style={{ fontSize: 10, color: '#5b6a8a' }}>{c.lastSyncAt?.split('T')[0]}</td>
                <td>
                  <div style={{ display: 'flex', gap: 6 }}>
                    <button onClick={() => testConnector(c.connectorId)} style={{ padding: '4px 10px', borderRadius: 4, border: '1px solid rgba(255,255,255,0.1)', background: 'transparent', color: '#60a5fa', fontSize: 10, cursor: 'pointer' }}>🔍 Test</button>
                    <button onClick={() => syncConnector(c.connectorId)} style={{ padding: '4px 10px', borderRadius: 4, border: '1px solid rgba(255,255,255,0.1)', background: 'transparent', color: '#22c55e', fontSize: 10, cursor: 'pointer' }}>🔄 Sync</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
