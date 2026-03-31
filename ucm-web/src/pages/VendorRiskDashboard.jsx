import React, { useState, useEffect } from 'react';
const API = 'http://localhost:9090/api/v1/vendor-risk';

export default function VendorRiskDashboard() {
  const [data, setData] = useState(null);
  const [selectedVendor, setSelectedVendor] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => { fetchData(); }, []);
  const fetchData = () => {
    setLoading(true);
    fetch(API).then(r => r.json()).then(d => { setData(d); setLoading(false); }).catch(() => setLoading(false));
  };

  if (loading) return <div style={styles.page}><div style={styles.spinner}>Loading Vendor Risk Dashboard...</div></div>;
  if (!data) return <div style={styles.page}><div style={styles.error}>Failed to load vendor data</div></div>;

  const vendors = data.vendors || [];
  const heatMap = data.heatMap || [];
  const dims = ['SECURITY', 'PRIVACY', 'COMPLIANCE', 'SLA_PERFORMANCE', 'INCIDENT_HISTORY'];
  const riskColors = { LOW: '#10b981', MEDIUM: '#f59e0b', HIGH: '#ef4444', CRITICAL: '#dc2626' };

  return (
    <div style={styles.page}>
      <h1 style={styles.title}>🛡️ Third-Party Vendor Risk Management</h1>
      <p style={styles.subtitle}>RBI Advisory Area 7 — Vendor scoring, continuous monitoring, DPDP compliance</p>

      {/* KPI Cards */}
      <div style={styles.kpiRow}>
        {[
          { label: 'TOTAL VENDORS', value: data.totalVendors, color: '#6366f1' },
          { label: 'DPDP COMPLIANT', value: data.dpdpCompliant, color: '#10b981' },
          { label: 'NON-COMPLIANT', value: data.nonCompliant, color: '#ef4444' },
          { label: 'AVG SCORE', value: Math.round(data.averageScore || 0), color: '#f59e0b' },
        ].map((k, i) => (
          <div key={i} style={{ ...styles.kpiCard, borderTop: `3px solid ${k.color}` }}>
            <div style={styles.kpiLabel}>{k.label}</div>
            <div style={{ ...styles.kpiValue, color: k.color }}>{k.value}</div>
          </div>
        ))}
      </div>

      {/* Heat Map */}
      <div style={styles.card}>
        <h3 style={styles.cardTitle}>🔥 Vendor Risk Heat Map</h3>
        <div style={{ overflowX: 'auto' }}>
          <table style={styles.table}>
            <thead>
              <tr>
                <th style={styles.th}>Vendor</th>
                {dims.map(d => <th key={d} style={styles.th}>{d.replace('_', ' ')}</th>)}
                <th style={styles.th}>Overall</th>
              </tr>
            </thead>
            <tbody>
              {heatMap.map((row, i) => (
                <tr key={i} style={{ cursor: 'pointer' }} onClick={() => setSelectedVendor(vendors[i])}>
                  <td style={styles.td}>{row.vendorName}</td>
                  {dims.map(d => {
                    const v = row[d] || 0;
                    const bg = v >= 80 ? '#065f4620' : v >= 60 ? '#f59e0b20' : '#ef444420';
                    const color = v >= 80 ? '#10b981' : v >= 60 ? '#f59e0b' : '#ef4444';
                    return <td key={d} style={{ ...styles.td, background: bg, color, fontWeight: 700 }}>{v}</td>;
                  })}
                  <td style={{ ...styles.td, fontWeight: 700, color: row.overall >= 80 ? '#10b981' : row.overall >= 60 ? '#f59e0b' : '#ef4444' }}>
                    {row.overall}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Vendor Cards */}
      <div style={styles.card}>
        <h3 style={styles.cardTitle}>📋 Vendor Registry</h3>
        <div style={styles.vendorGrid}>
          {vendors.map((v, i) => (
            <div key={i} style={{ ...styles.vendorCard, borderLeft: `4px solid ${riskColors[v.riskLevel] || '#6366f1'}` }}
                 onClick={() => setSelectedVendor(v)}>
              <div style={styles.vendorName}>{v.name}</div>
              <div style={styles.vendorMeta}>{v.category} • {v.sector}</div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 8 }}>
                <span style={{ ...styles.badge, background: riskColors[v.riskLevel] + '20', color: riskColors[v.riskLevel] }}>
                  {v.riskLevel}
                </span>
                <span style={{ color: '#94a3b8', fontSize: 13 }}>Score: <b style={{ color: '#e2e8f0' }}>{v.overallScore}</b></span>
              </div>
              <div style={{ marginTop: 6, fontSize: 12, color: v.dpdpCompliant ? '#10b981' : '#ef4444' }}>
                {v.dpdpCompliant ? '✅ DPDP Compliant' : '⚠️ Non-Compliant'}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Radar Chart (SVG) for selected vendor */}
      {selectedVendor && (
        <div style={styles.card}>
          <h3 style={styles.cardTitle}>📊 {selectedVendor.name} — Risk Profile</h3>
          <div style={{ display: 'flex', gap: 24, flexWrap: 'wrap' }}>
            <svg viewBox="0 0 300 300" style={{ width: 300, height: 300 }}>
              {/* Pentagon grid */}
              {[1, 0.75, 0.5, 0.25].map((scale, gi) => (
                <polygon key={gi} points={dims.map((_, i) => {
                  const angle = (Math.PI * 2 * i) / dims.length - Math.PI / 2;
                  return `${150 + 120 * scale * Math.cos(angle)},${150 + 120 * scale * Math.sin(angle)}`;
                }).join(' ')} fill="none" stroke="#334155" strokeWidth="1" />
              ))}
              {/* Data polygon */}
              <polygon points={dims.map((d, i) => {
                const val = (selectedVendor.scores?.[d] || 0) / 100;
                const angle = (Math.PI * 2 * i) / dims.length - Math.PI / 2;
                return `${150 + 120 * val * Math.cos(angle)},${150 + 120 * val * Math.sin(angle)}`;
              }).join(' ')} fill="#6366f140" stroke="#6366f1" strokeWidth="2" />
              {/* Labels */}
              {dims.map((d, i) => {
                const angle = (Math.PI * 2 * i) / dims.length - Math.PI / 2;
                return <text key={d} x={150 + 140 * Math.cos(angle)} y={150 + 140 * Math.sin(angle)}
                  fill="#94a3b8" fontSize="9" textAnchor="middle" dominantBaseline="middle">{d.replace('_', '\n')}</text>;
              })}
            </svg>
            <div style={{ flex: 1, minWidth: 200 }}>
              <h4 style={{ color: '#e2e8f0' }}>Score Breakdown</h4>
              {dims.map(d => {
                const v = selectedVendor.scores?.[d] || 0;
                return (
                  <div key={d} style={{ marginBottom: 8 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13, color: '#94a3b8' }}>
                      <span>{d.replace('_', ' ')}</span><span style={{ color: v >= 80 ? '#10b981' : v >= 60 ? '#f59e0b' : '#ef4444' }}>{v}%</span>
                    </div>
                    <div style={{ height: 6, background: '#1e293b', borderRadius: 3 }}>
                      <div style={{ height: 6, borderRadius: 3, width: `${v}%`, background: v >= 80 ? '#10b981' : v >= 60 ? '#f59e0b' : '#ef4444' }} />
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

const styles = {
  page: { padding: 24, minHeight: '100vh', color: '#e2e8f0' },
  title: { fontSize: 28, fontWeight: 800, margin: 0, color: '#f1f5f9' },
  subtitle: { color: '#94a3b8', marginTop: 4, marginBottom: 24 },
  spinner: { textAlign: 'center', padding: 60, color: '#6366f1', fontSize: 18 },
  error: { textAlign: 'center', padding: 60, color: '#ef4444', fontSize: 18 },
  kpiRow: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: 16, marginBottom: 24 },
  kpiCard: { background: '#0f172a', borderRadius: 12, padding: '16px 20px' },
  kpiLabel: { fontSize: 11, fontWeight: 600, color: '#64748b', letterSpacing: 1 },
  kpiValue: { fontSize: 32, fontWeight: 800, marginTop: 4 },
  card: { background: '#0f172a', borderRadius: 12, padding: 20, marginBottom: 20 },
  cardTitle: { color: '#e2e8f0', fontSize: 18, fontWeight: 700, marginTop: 0, marginBottom: 16 },
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { textAlign: 'left', padding: '10px 12px', borderBottom: '1px solid #334155', color: '#64748b', fontSize: 11, fontWeight: 600, letterSpacing: 1 },
  td: { padding: '10px 12px', borderBottom: '1px solid #1e293b', fontSize: 14 },
  vendorGrid: { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))', gap: 16 },
  vendorCard: { background: '#1e293b', borderRadius: 10, padding: 16, cursor: 'pointer', transition: 'transform 0.2s' },
  vendorName: { fontSize: 16, fontWeight: 700, color: '#f1f5f9' },
  vendorMeta: { fontSize: 12, color: '#64748b', marginTop: 4 },
  badge: { padding: '3px 10px', borderRadius: 20, fontSize: 11, fontWeight: 700 },
};
