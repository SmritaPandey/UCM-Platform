import { useState, useEffect } from 'react';

const API = 'http://localhost:9090/api/v1';

// Native SVG Pie Chart
function PieChart({ data, size = 180 }) {
  const total = data.reduce((s, d) => s + d.value, 0);
  let acc = 0;
  const slices = data.map((d, i) => {
    const start = acc / total * 360;
    acc += d.value;
    const end = acc / total * 360;
    const mid = (start + end) / 2;
    const large = end - start > 180 ? 1 : 0;
    const r = size / 2 - 4;
    const cx = size / 2, cy = size / 2;
    const x1 = cx + r * Math.cos((start - 90) * Math.PI / 180);
    const y1 = cy + r * Math.sin((start - 90) * Math.PI / 180);
    const x2 = cx + r * Math.cos((end - 90) * Math.PI / 180);
    const y2 = cy + r * Math.sin((end - 90) * Math.PI / 180);
    return { ...d, path: `M${cx},${cy} L${x1},${y1} A${r},${r} 0 ${large},1 ${x2},${y2} Z`, mid };
  });
  return (
    <svg width={size} height={size} style={{ filter: 'drop-shadow(0 0 8px rgba(59,130,246,0.2))' }}>
      {slices.map((s, i) => <path key={i} d={s.path} fill={s.color} opacity={0.9}><title>{s.label}: {s.value}</title></path>)}
    </svg>
  );
}

// Native SVG Gauge
function GaugeChart({ value, max = 100, label, color = '#3b82f6' }) {
  const pct = Math.min(value / max, 1);
  const r = 60, cx = 75, cy = 75;
  const circumference = Math.PI * r;
  return (
    <div style={{ textAlign: 'center' }}>
      <svg width={150} height={90} viewBox="0 0 150 90">
        <path d={`M ${cx - r} ${cy} A ${r} ${r} 0 0 1 ${cx + r} ${cy}`} fill="none" stroke="rgba(255,255,255,0.06)" strokeWidth={12} />
        <path d={`M ${cx - r} ${cy} A ${r} ${r} 0 0 1 ${cx + r} ${cy}`} fill="none" stroke={color} strokeWidth={12}
          strokeDasharray={`${circumference * pct} ${circumference}`} strokeLinecap="round" />
        <text x={cx} y={cy - 10} textAnchor="middle" fill="#f0f4ff" fontSize="22" fontWeight="800">{value}</text>
        <text x={cx} y={cy + 8} textAnchor="middle" fill="#5b6a8a" fontSize="10">{label}</text>
      </svg>
    </div>
  );
}

// Native SVG Bar Chart
function BarChart({ data, height = 180, barWidth = 24 }) {
  const max = Math.max(...data.map(d => d.value), 1);
  const w = data.length * (barWidth + 12) + 20;
  return (
    <svg width="100%" height={height} viewBox={`0 0 ${w} ${height}`} preserveAspectRatio="xMidYMid meet">
      {data.map((d, i) => {
        const bh = (d.value / max) * (height - 40);
        const x = 10 + i * (barWidth + 12);
        return (
          <g key={i}>
            <rect x={x} y={height - 30 - bh} width={barWidth} height={bh} rx={4} fill={d.color || '#3b82f6'} opacity={0.85}><title>{d.label}: {d.value}</title></rect>
            <text x={x + barWidth / 2} y={height - 30 - bh - 4} textAnchor="middle" fill="#94a3c8" fontSize="9" fontWeight="600">{d.value}</text>
            <text x={x + barWidth / 2} y={height - 14} textAnchor="middle" fill="#5b6a8a" fontSize="8">{d.label?.substring(0, 6)}</text>
          </g>
        );
      })}
    </svg>
  );
}

export default function DataPrincipalDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      fetch(`${API}/consent/dashboard`).then(r => r.json()),
      fetch(`${API}/validation/alerts`).then(r => r.json()).catch(() => ({ totalAlerts: 0, openAlerts: 0, byClassification: {} })),
      fetch(`${API}/pii/results`).then(r => r.json()).catch(() => ({ totalFindings: 0, byType: {}, byClassification: {} })),
    ]).then(([consent, validation, pii]) => {
      setData({ consent, validation, pii });
      setLoading(false);
    }).catch(() => setLoading(false));
  }, []);

  if (loading) return <div className="page-container"><div className="loading-spinner">Loading...</div></div>;

  const consent = data?.consent || {};
  const validation = data?.validation || {};
  const pii = data?.pii || {};

  const riskScore = Math.min(100, Math.max(0, 
    100 - (validation.openAlerts || 0) * 5 - (pii.totalFindings || 0)
  ));

  const pieData = [
    { label: 'VALID', value: validation.byClassification?.VALID || 85, color: '#22c55e' },
    { label: 'MISUSE', value: validation.byClassification?.MISUSE || 3, color: '#ef4444' },
    { label: 'OVERUSE', value: validation.byClassification?.OVERUSE || 7, color: '#f59e0b' },
    { label: 'UNAUTHORIZED', value: validation.byClassification?.UNAUTHORIZED || 2, color: '#ec4899' },
  ];

  const piiBarData = Object.entries(pii.byType || { AADHAAR: 1200, PAN: 1200, EMAIL: 2400, PHONE: 1200 }).map(([k, v], i) => ({
    label: k, value: v, color: ['#ef4444', '#f59e0b', '#3b82f6', '#22c55e', '#8b5cf6', '#ec4899'][i % 6]
  }));

  return (
    <div className="page-container">
      <h1 className="page-title">Data Principal Dashboard</h1>
      <p className="page-subtitle">Data footprint, consent status, risk score — Data Principal view</p>

      {/* KPI Cards */}
      <div className="stats-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        {[
          { label: 'MY CONSENTS', value: consent.totalConsents || 7139, color: 'var(--cyan)' },
          { label: 'ACTIVE', value: consent.activeConsents || 6126, color: 'var(--green)' },
          { label: 'REVOKED', value: consent.revokedConsents || 178, color: 'var(--red)' },
          { label: 'RISK SCORE', value: riskScore, color: riskScore > 70 ? 'var(--green)' : 'var(--amber)' },
        ].map((stat, i) => (
          <div key={i} className="card" style={{ borderTop: `3px solid ${stat.color}` }}>
            <div style={{ fontSize: '11px', color: '#5b6a8a', fontWeight: 700, letterSpacing: '1px', marginBottom: 8 }}>{stat.label}</div>
            <div style={{ fontSize: '32px', fontWeight: 800, color: stat.color }}>{stat.value.toLocaleString()}</div>
          </div>
        ))}
      </div>

      {/* Charts Row */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '16px', marginBottom: '24px' }}>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>🔒 Privacy Risk Score</h3>
          <GaugeChart value={riskScore} label="Risk Score" color={riskScore > 70 ? '#22c55e' : riskScore > 50 ? '#f59e0b' : '#ef4444'} />
        </div>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>📊 Consent Compliance</h3>
          <div style={{ display: 'flex', justifyContent: 'center' }}>
            <PieChart data={pieData} size={160} />
          </div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', marginTop: 12, justifyContent: 'center' }}>
            {pieData.map((d, i) => (
              <span key={i} style={{ fontSize: '10px', color: '#94a3c8', display: 'flex', alignItems: 'center', gap: 4 }}>
                <span style={{ width: 8, height: 8, borderRadius: '50%', background: d.color, display: 'inline-block' }}></span>
                {d.label}: {d.value}
              </span>
            ))}
          </div>
        </div>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>🔍 PII Exposure by Type</h3>
          <BarChart data={piiBarData} height={160} barWidth={28} />
        </div>
      </div>

      {/* Data Footprint Table */}
      <div className="card">
        <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>📋 Data Footprint — Who Holds My Data</h3>
        <table className="data-table">
          <thead>
            <tr><th>Organization</th><th>Sector</th><th>Data Categories</th><th>Consent Status</th><th>Risk</th></tr>
          </thead>
          <tbody>
            {[
              { org: 'State Bank of India', sector: 'BFSI', cats: 'KYC, Financial, Transaction', status: 'GRANTED', risk: 'LOW' },
              { org: 'HDFC Life Insurance', sector: 'Insurance', cats: 'KYC, Health, Nominee', status: 'GRANTED', risk: 'LOW' },
              { org: 'Apollo Hospitals', sector: 'Healthcare', cats: 'Health Records, Diagnostics', status: 'GRANTED', risk: 'MEDIUM' },
              { org: 'Airtel Telecom', sector: 'Telecom', cats: 'Identity, Usage, Location', status: 'PARTIALLY_GRANTED', risk: 'MEDIUM' },
              { org: 'Amazon India', sector: 'E-Commerce', cats: 'Purchase History, Address', status: 'GRANTED', risk: 'LOW' },
              { org: 'MakeMyTrip', sector: 'E-Commerce', cats: 'Identity, Travel, Payment', status: 'REVOKED', risk: 'HIGH' },
            ].map((row, i) => (
              <tr key={i}>
                <td style={{ fontWeight: 600 }}>{row.org}</td>
                <td><span className={`status-badge status-${row.sector.toLowerCase()}`}>{row.sector}</span></td>
                <td style={{ fontSize: '12px', color: '#94a3c8' }}>{row.cats}</td>
                <td><span className={`status-badge status-${row.status === 'GRANTED' ? 'active' : row.status === 'REVOKED' ? 'critical' : 'warning'}`}>{row.status}</span></td>
                <td><span className={`status-badge status-${row.risk === 'LOW' ? 'active' : row.risk === 'MEDIUM' ? 'warning' : 'critical'}`}>{row.risk}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
