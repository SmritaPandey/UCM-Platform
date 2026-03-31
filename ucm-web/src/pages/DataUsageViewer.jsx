import { useState, useEffect } from 'react';

const API = 'http://localhost:9090/api/v1';

export default function DataUsageViewer() {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');

  useEffect(() => {
    fetch(`${API}/governance/usage-logs`).then(r => r.json())
      .then(d => { setData(Array.isArray(d) ? d : []); setLoading(false); })
      .catch(() => {
        // Demo data
        setData([
          { logId: 'DUL-001', consentId: 'CNS-1001', dataCategory: 'KYC', purposeCode: 'ACCOUNT_MGMT', actionType: 'COLLECTION', classification: 'VALID', destination: 'CBS', createdAt: '2026-03-25' },
          { logId: 'DUL-002', consentId: 'CNS-1002', dataCategory: 'FINANCIAL', purposeCode: 'CREDIT_SCORE', actionType: 'PROCESSING', classification: 'VALID', destination: 'CIBIL', createdAt: '2026-03-25' },
          { logId: 'DUL-003', consentId: 'CNS-1003', dataCategory: 'HEALTH', purposeCode: 'MARKETING', actionType: 'SHARING', classification: 'MISUSE', destination: 'AdNetwork', createdAt: '2026-03-24' },
          { logId: 'DUL-004', consentId: null, dataCategory: 'LOCATION', purposeCode: 'ANALYTICS', actionType: 'PROCESSING', classification: 'UNAUTHORIZED', destination: 'Internal', createdAt: '2026-03-24' },
          { logId: 'DUL-005', consentId: 'CNS-1004', dataCategory: 'BIOMETRIC', purposeCode: 'AUTH', actionType: 'STORAGE', classification: 'VALID', destination: 'Vault', createdAt: '2026-03-24' },
          { logId: 'DUL-006', consentId: 'CNS-1005', dataCategory: 'CONTACT', purposeCode: 'NOTIFICATION', actionType: 'PROCESSING', classification: 'OVERUSE', destination: 'SMS-GW', createdAt: '2026-03-23' },
          { logId: 'DUL-007', consentId: 'CNS-1001', dataCategory: 'KYC', purposeCode: 'REGULATORY', actionType: 'SHARING', classification: 'VALID', destination: 'RBI', createdAt: '2026-03-23' },
          { logId: 'DUL-008', consentId: 'CNS-1006', dataCategory: 'TRANSACTION', purposeCode: 'FRAUD_CHECK', actionType: 'PROCESSING', classification: 'VALID', destination: 'FraudEngine', createdAt: '2026-03-22' },
        ]);
        setLoading(false);
      });
  }, []);

  const filtered = filter === 'ALL' ? data : data.filter(d => d.classification === filter);

  const stats = {
    total: data.length,
    valid: data.filter(d => d.classification === 'VALID').length,
    misuse: data.filter(d => d.classification === 'MISUSE').length,
    overuse: data.filter(d => d.classification === 'OVERUSE').length,
    unauthorized: data.filter(d => d.classification === 'UNAUTHORIZED').length,
  };

  const classColor = (c) => {
    switch(c) {
      case 'VALID': return '#22c55e';
      case 'MISUSE': return '#ef4444';
      case 'OVERUSE': return '#f59e0b';
      case 'UNAUTHORIZED': return '#ec4899';
      default: return '#5b6a8a';
    }
  };

  if (loading) return <div className="page-container"><div className="loading-spinner">Loading...</div></div>;

  return (
    <div className="page-container">
      <h1 className="page-title">Data Usage Viewer</h1>
      <p className="page-subtitle">Real-time monitoring of data usage against consent — DPDP Section 8</p>

      {/* Stats Row */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '12px', marginBottom: '20px' }}>
        {[
          { label: 'TOTAL LOGS', value: stats.total, color: 'var(--primary)' },
          { label: 'VALID', value: stats.valid, color: '#22c55e' },
          { label: 'MISUSE', value: stats.misuse, color: '#ef4444' },
          { label: 'OVERUSE', value: stats.overuse, color: '#f59e0b' },
          { label: 'UNAUTHORIZED', value: stats.unauthorized, color: '#ec4899' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ borderTop: `3px solid ${s.color}`, cursor: 'pointer', opacity: filter === 'ALL' || filter === s.label.split(' ')[0] ? 1 : 0.5 }}
               onClick={() => setFilter(s.label === 'TOTAL LOGS' ? 'ALL' : s.label)}>
            <div style={{ fontSize: '10px', color: '#5b6a8a', fontWeight: 700, letterSpacing: '1px' }}>{s.label}</div>
            <div style={{ fontSize: '28px', fontWeight: 800, color: s.color }}>{s.value}</div>
          </div>
        ))}
      </div>

      {/* Usage Table */}
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
          <h3 style={{ fontSize: '14px', fontWeight: 700 }}>📊 Usage Log {filter !== 'ALL' ? `— Filtered: ${filter}` : ''}</h3>
          {filter !== 'ALL' && <button onClick={() => setFilter('ALL')} style={{ padding: '4px 12px', borderRadius: 6, border: '1px solid rgba(255,255,255,0.1)', background: 'transparent', color: '#94a3c8', fontSize: 11, cursor: 'pointer' }}>Clear Filter</button>}
        </div>
        <table className="data-table">
          <thead>
            <tr><th>Log ID</th><th>Consent</th><th>Data Category</th><th>Purpose</th><th>Action</th><th>Classification</th><th>Destination</th><th>Date</th></tr>
          </thead>
          <tbody>
            {filtered.map((row, i) => (
              <tr key={i}>
                <td style={{ fontWeight: 600, fontFamily: 'monospace', fontSize: 11 }}>{row.logId}</td>
                <td style={{ fontFamily: 'monospace', fontSize: 11, color: row.consentId ? '#60a5fa' : '#ef4444' }}>{row.consentId || '⚠️ NONE'}</td>
                <td>{row.dataCategory}</td>
                <td style={{ fontSize: 11, color: '#94a3c8' }}>{row.purposeCode}</td>
                <td><span className="status-badge" style={{ background: 'rgba(59,130,246,0.1)', color: '#60a5fa' }}>{row.actionType}</span></td>
                <td><span className="status-badge" style={{ background: `${classColor(row.classification)}20`, color: classColor(row.classification) }}>{row.classification}</span></td>
                <td style={{ fontSize: 11, color: '#94a3c8' }}>{row.destination}</td>
                <td style={{ fontSize: 11, color: '#5b6a8a' }}>{row.createdAt}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
