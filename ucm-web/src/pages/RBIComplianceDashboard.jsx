import { useState, useEffect } from 'react';

const API = 'http://localhost:9090/api/v1';

// Spider/Radar Chart for 12 domains
function RadarChart({ domains, size = 280 }) {
  const cx = size / 2, cy = size / 2, r = size / 2 - 40;
  const n = domains.length;
  const points = domains.map((d, i) => {
    const angle = (i / n) * Math.PI * 2 - Math.PI / 2;
    const val = (d.complianceScore || 0) / 100;
    return {
      x: cx + r * val * Math.cos(angle),
      y: cy + r * val * Math.sin(angle),
      lx: cx + (r + 20) * Math.cos(angle),
      ly: cy + (r + 20) * Math.sin(angle),
      bx: cx + r * Math.cos(angle),
      by: cy + r * Math.sin(angle),
      label: d.domainCode,
      score: d.complianceScore
    };
  });
  const polygon = points.map(p => `${p.x},${p.y}`).join(' ');

  return (
    <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>
      {/* Grid circles */}
      {[0.25, 0.5, 0.75, 1].map((f, i) => (
        <circle key={i} cx={cx} cy={cy} r={r * f} fill="none" stroke="rgba(255,255,255,0.05)" strokeWidth={1} />
      ))}
      {/* Axis lines */}
      {points.map((p, i) => (
        <line key={i} x1={cx} y1={cy} x2={p.bx} y2={p.by} stroke="rgba(255,255,255,0.06)" strokeWidth={1} />
      ))}
      {/* Data polygon */}
      <polygon points={polygon} fill="rgba(59,130,246,0.15)" stroke="#3b82f6" strokeWidth={2} />
      {/* Data points */}
      {points.map((p, i) => (
        <g key={i}>
          <circle cx={p.x} cy={p.y} r={4} fill="#3b82f6" />
          <text x={p.lx} y={p.ly} textAnchor="middle" dominantBaseline="middle" fill="#94a3c8" fontSize="9" fontWeight="600">{p.label}</text>
        </g>
      ))}
    </svg>
  );
}

function GaugeChart({ value, max = 100, label, color = '#3b82f6' }) {
  const pct = Math.min(value / max, 1);
  const r = 50, cx = 65, cy = 65;
  return (
    <svg width={130} height={80} viewBox="0 0 130 80">
      <path d={`M ${cx - r} ${cy} A ${r} ${r} 0 0 1 ${cx + r} ${cy}`} fill="none" stroke="rgba(255,255,255,0.06)" strokeWidth={10} />
      <path d={`M ${cx - r} ${cy} A ${r} ${r} 0 0 1 ${cx + r} ${cy}`} fill="none" stroke={color} strokeWidth={10}
        strokeDasharray={`${Math.PI * r * pct} ${Math.PI * r}`} strokeLinecap="round" />
      <text x={cx} y={cy - 8} textAnchor="middle" fill="#f0f4ff" fontSize="20" fontWeight="800">{Math.round(value)}%</text>
      <text x={cx} y={cy + 8} textAnchor="middle" fill="#5b6a8a" fontSize="8">{label}</text>
    </svg>
  );
}

export default function RBIComplianceDashboard() {
  const [data, setData] = useState(null);
  const [raci, setRaci] = useState([]);
  const [loading, setLoading] = useState(true);
  const [assessing, setAssessing] = useState(false);

  const loadData = () => {
    Promise.all([
      fetch(`${API}/rbi/score`).then(r => r.json()),
      fetch(`${API}/rbi/raci`).then(r => r.json()),
    ]).then(([score, raciData]) => {
      setData(score);
      setRaci(raciData);
      setLoading(false);
    }).catch(() => {
      // Demo data
      const domains = [
        { domainCode: 'GOV', name: 'IT Governance', complianceScore: 72, maturityLevel: 'MANAGED', controlCount: 15, implementedCount: 11 },
        { domainCode: 'DCLS', name: 'Data Classification', complianceScore: 58, maturityLevel: 'DEFINED', controlCount: 12, implementedCount: 7 },
        { domainCode: 'ACTL', name: 'Access Control', complianceScore: 85, maturityLevel: 'MANAGED', controlCount: 18, implementedCount: 15 },
        { domainCode: 'DLP', name: 'Data Loss Prevention', complianceScore: 45, maturityLevel: 'DEVELOPING', controlCount: 10, implementedCount: 5 },
        { domainCode: 'IRES', name: 'Incident Response', complianceScore: 68, maturityLevel: 'DEFINED', controlCount: 14, implementedCount: 10 },
        { domainCode: 'AUDT', name: 'Audit & Logging', complianceScore: 82, maturityLevel: 'MANAGED', controlCount: 16, implementedCount: 13 },
        { domainCode: 'RETN', name: 'Data Retention', complianceScore: 55, maturityLevel: 'DEFINED', controlCount: 8, implementedCount: 4 },
        { domainCode: 'ENCR', name: 'Encryption', complianceScore: 90, maturityLevel: 'OPTIMIZED', controlCount: 12, implementedCount: 11 },
        { domainCode: 'TPRD', name: 'Third-Party Risk', complianceScore: 40, maturityLevel: 'DEVELOPING', controlCount: 10, implementedCount: 4 },
        { domainCode: 'TRNG', name: 'Training', complianceScore: 62, maturityLevel: 'DEFINED', controlCount: 8, implementedCount: 5 },
        { domainCode: 'BCM', name: 'Business Continuity', complianceScore: 48, maturityLevel: 'DEVELOPING', controlCount: 10, implementedCount: 5 },
        { domainCode: 'MNTR', name: 'Monitoring', complianceScore: 75, maturityLevel: 'MANAGED', controlCount: 14, implementedCount: 11 },
      ];
      setData({ overallScore: 65.2, maturityLevel: 'DEFINED', totalDomains: 12, totalControls: 147, implementedControls: 101, implementationRate: 69, domains });
      setRaci(domains.map(d => ({ domainCode: d.domainCode, name: d.name, responsible: 'CISO', accountable: 'CTO', consulted: 'DPO, Legal', informed: 'Board, CEO' })));
      setLoading(false);
    });
  };

  useEffect(() => { loadData(); }, []);

  const runAssessment = () => {
    setAssessing(true);
    fetch(`${API}/rbi/assess`, { method: 'POST' }).then(r => r.json())
      .then(d => { setData(d); setAssessing(false); })
      .catch(() => setAssessing(false));
  };

  if (loading) return <div className="page-container"><div className="loading-spinner">Loading...</div></div>;

  const domains = data?.domains || [];
  const matColor = (m) => ({ OPTIMIZED: '#22c55e', MANAGED: '#3b82f6', DEFINED: '#f59e0b', DEVELOPING: '#ef4444', INITIAL: '#ec4899' }[m] || '#5b6a8a');

  return (
    <div className="page-container">
      <h1 className="page-title">RBI Advisory 3/2026 Compliance</h1>
      <p className="page-subtitle">12-Domain compliance assessment — Board-level dashboard</p>

      {/* KPI */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '12px', marginBottom: '20px' }}>
        {[
          { label: 'OVERALL SCORE', value: `${data?.overallScore || 0}%`, color: 'var(--primary)' },
          { label: 'MATURITY', value: data?.maturityLevel, color: matColor(data?.maturityLevel) },
          { label: 'DOMAINS', value: data?.totalDomains, color: '#22c55e' },
          { label: 'CONTROLS', value: `${data?.implementedControls}/${data?.totalControls}`, color: '#f59e0b' },
          { label: 'IMPL RATE', value: `${data?.implementationRate}%`, color: '#8b5cf6' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ borderTop: `3px solid ${s.color}` }}>
            <div style={{ fontSize: '10px', color: '#5b6a8a', fontWeight: 700, letterSpacing: '1px' }}>{s.label}</div>
            <div style={{ fontSize: '24px', fontWeight: 800, color: s.color }}>{s.value}</div>
          </div>
        ))}
      </div>

      {/* Radar + Assess */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: '20px' }}>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12, textAlign: 'center' }}>🕸️ 12-Domain Radar</h3>
          <div style={{ display: 'flex', justifyContent: 'center' }}>
            <RadarChart domains={domains} />
          </div>
        </div>
        <div className="card">
          <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 16, textAlign: 'center' }}>📊 Domain Scores</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 8 }}>
            {domains.map((d, i) => (
              <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <GaugeChart value={d.complianceScore} label={d.domainCode} color={matColor(d.maturityLevel)} />
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Domain Table */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
          <h3 style={{ fontSize: '14px', fontWeight: 700 }}>📋 Domain Assessment Details</h3>
          <button onClick={runAssessment} disabled={assessing}
            style={{ padding: '8px 20px', borderRadius: 8, border: 'none', background: 'linear-gradient(135deg,#3b82f6,#8b5cf6)', color: '#fff', fontWeight: 700, cursor: 'pointer', fontSize: 12 }}>
            {assessing ? '⏳ Assessing...' : '🔄 Re-Assess'}
          </button>
        </div>
        <table className="data-table">
          <thead><tr><th>Domain</th><th>Name</th><th>Score</th><th>Maturity</th><th>Controls</th><th>Status</th></tr></thead>
          <tbody>
            {domains.map((d, i) => (
              <tr key={i}>
                <td style={{ fontWeight: 700, fontFamily: 'monospace' }}>{d.domainCode}</td>
                <td>{d.name}</td>
                <td style={{ fontWeight: 700, color: matColor(d.maturityLevel) }}>{d.complianceScore}%</td>
                <td><span className="status-badge" style={{ background: `${matColor(d.maturityLevel)}20`, color: matColor(d.maturityLevel) }}>{d.maturityLevel}</span></td>
                <td>{d.implementedCount}/{d.controlCount}</td>
                <td>{d.complianceScore >= 70 ? '✅' : d.complianceScore >= 50 ? '⚠️' : '❌'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* RACI Matrix */}
      <div className="card">
        <h3 style={{ fontSize: '14px', fontWeight: 700, marginBottom: 12 }}>👥 RACI Matrix</h3>
        <table className="data-table">
          <thead><tr><th>Domain</th><th>Responsible</th><th>Accountable</th><th>Consulted</th><th>Informed</th></tr></thead>
          <tbody>
            {raci.map((r, i) => (
              <tr key={i}>
                <td style={{ fontWeight: 600 }}>{r.name}</td>
                <td style={{ color: '#22c55e' }}>{r.responsible}</td>
                <td style={{ color: '#3b82f6' }}>{r.accountable}</td>
                <td style={{ color: '#f59e0b', fontSize: 11 }}>{r.consulted}</td>
                <td style={{ color: '#94a3c8', fontSize: 11 }}>{r.informed}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
