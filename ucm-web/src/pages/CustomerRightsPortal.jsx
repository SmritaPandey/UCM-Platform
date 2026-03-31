import React, { useState, useEffect } from 'react';
const API = 'http://localhost:9090/api/v1/rights';

export default function CustomerRightsPortal() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ rightType: 'ACCESS', principalId: '', description: '', sector: 'BFSI' });

  useEffect(() => { fetchData(); }, []);
  const fetchData = () => {
    setLoading(true);
    fetch(API).then(r => r.json()).then(d => { setData(d); setLoading(false); }).catch(() => setLoading(false));
  };

  const submitRequest = async () => {
    await fetch(API, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(form) });
    setShowForm(false); setForm({ rightType: 'ACCESS', principalId: '', description: '', sector: 'BFSI' }); fetchData();
  };

  const advanceRequest = async (id) => {
    await fetch(`${API}/${id}/advance`, { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ actor: 'DPO', notes: 'Processed' }) });
    fetchData();
  };

  if (loading) return <div style={s.page}><div style={s.spinner}>Loading Customer Rights Portal...</div></div>;
  if (!data) return <div style={s.page}><div style={s.error}>Failed to load</div></div>;

  const requests = data.requests || [];
  const typeIcons = { ACCESS: '📋', CORRECTION: '✏️', DELETION: '🗑️', PORTABILITY: '📤', RESTRICT_PROCESSING: '🔒', OBJECT_PROFILING: '🚫' };
  const stateColors = { SUBMITTED: '#f59e0b', ACKNOWLEDGED: '#3b82f6', IN_PROGRESS: '#8b5cf6', COMPLETED: '#10b981', REJECTED: '#ef4444' };

  return (
    <div style={s.page}>
      <h1 style={s.title}>🧑‍⚖️ Data Principal Rights Portal</h1>
      <p style={s.subtitle}>DPDP Act Sections 8, 11, 12 — Access, Correction, Deletion, Portability</p>

      <div style={s.kpiRow}>
        {[
          { label: 'TOTAL REQUESTS', value: data.totalRequests, color: '#6366f1' },
          { label: 'OPEN', value: data.openRequests, color: '#f59e0b' },
          { label: 'COMPLETED', value: data.completedRequests, color: '#10b981' },
          { label: 'SLA COMPLIANCE', value: data.slaCompliance + '%', color: data.slaCompliance >= 90 ? '#10b981' : '#ef4444' },
        ].map((k, i) => (
          <div key={i} style={{ ...s.kpiCard, borderTop: `3px solid ${k.color}` }}>
            <div style={s.kpiLabel}>{k.label}</div>
            <div style={{ ...s.kpiValue, color: k.color }}>{k.value}</div>
          </div>
        ))}
      </div>

      {/* New Request Button */}
      <div style={{ marginBottom: 20 }}>
        <button style={s.primaryBtn} onClick={() => setShowForm(!showForm)}>
          {showForm ? '✕ Cancel' : '+ Submit Rights Request'}
        </button>
      </div>

      {/* New Request Form */}
      {showForm && (
        <div style={s.card}>
          <h3 style={s.cardTitle}>📝 New Rights Request</h3>
          <div style={s.formGrid}>
            <div>
              <label style={s.label}>Right Type</label>
              <select style={s.input} value={form.rightType} onChange={e => setForm({ ...form, rightType: e.target.value })}>
                {(data.rightTypes || []).map(t => <option key={t} value={t}>{t}</option>)}
              </select>
            </div>
            <div>
              <label style={s.label}>Principal ID</label>
              <input style={s.input} type="number" placeholder="1001" value={form.principalId} onChange={e => setForm({ ...form, principalId: e.target.value })} />
            </div>
            <div>
              <label style={s.label}>Sector</label>
              <select style={s.input} value={form.sector} onChange={e => setForm({ ...form, sector: e.target.value })}>
                {['BFSI', 'HEALTHCARE', 'INSURANCE', 'TELECOM', 'E_COMMERCE', 'GOVERNMENT'].map(s => <option key={s}>{s}</option>)}
              </select>
            </div>
            <div style={{ gridColumn: '1 / -1' }}>
              <label style={s.label}>Description</label>
              <textarea style={{ ...s.input, height: 60 }} placeholder="Describe your request..." value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
            </div>
          </div>
          <button style={{ ...s.primaryBtn, marginTop: 12 }} onClick={submitRequest}>Submit Request</button>
        </div>
      )}

      {/* Rights Type Distribution (SVG Pie) */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: 20, marginBottom: 20 }}>
        <div style={s.card}>
          <h3 style={s.cardTitle}>📊 By Right Type</h3>
          <svg viewBox="0 0 200 200" style={{ width: '100%', maxWidth: 200, margin: '0 auto', display: 'block' }}>
            {(() => {
              const types = [...new Set(requests.map(r => r.rightType))];
              const colors = ['#6366f1', '#10b981', '#ef4444', '#f59e0b', '#8b5cf6', '#06b6d4'];
              let startAngle = 0;
              return types.map((t, i) => {
                const count = requests.filter(r => r.rightType === t).length;
                const slice = (count / Math.max(requests.length, 1)) * 360;
                const endAngle = startAngle + slice;
                const x1 = 100 + 80 * Math.cos((startAngle * Math.PI) / 180);
                const y1 = 100 + 80 * Math.sin((startAngle * Math.PI) / 180);
                const x2 = 100 + 80 * Math.cos((endAngle * Math.PI) / 180);
                const y2 = 100 + 80 * Math.sin((endAngle * Math.PI) / 180);
                const large = slice > 180 ? 1 : 0;
                const path = `M100,100 L${x1},${y1} A80,80 0 ${large},1 ${x2},${y2} Z`;
                startAngle = endAngle;
                return <path key={i} d={path} fill={colors[i % colors.length]} opacity={0.8} />;
              });
            })()}
          </svg>
          <div style={{ marginTop: 12 }}>
            {[...new Set(requests.map(r => r.rightType))].map((t, i) => (
              <div key={t} style={{ fontSize: 12, color: '#94a3b8', marginBottom: 4 }}>
                {typeIcons[t] || '📋'} {t}: {requests.filter(r => r.rightType === t).length}
              </div>
            ))}
          </div>
        </div>

        {/* SLA Gauge */}
        <div style={s.card}>
          <h3 style={s.cardTitle}>⏰ SLA Compliance — 30-Day DPDP Requirement</h3>
          <svg viewBox="0 0 200 120" style={{ width: 200, margin: '0 auto', display: 'block' }}>
            <path d="M20,100 A80,80 0 0,1 180,100" fill="none" stroke="#1e293b" strokeWidth="12" strokeLinecap="round" />
            <path d={`M20,100 A80,80 0 0,1 ${20 + 160 * (data.slaCompliance / 100)},${100 - Math.sin(Math.acos(1 - 2 * data.slaCompliance / 100)) * 80}`}
              fill="none" stroke={data.slaCompliance >= 90 ? '#10b981' : data.slaCompliance >= 70 ? '#f59e0b' : '#ef4444'} strokeWidth="12" strokeLinecap="round" />
            <text x="100" y="90" fill="#f1f5f9" fontSize="28" textAnchor="middle" fontWeight="800">{data.slaCompliance}%</text>
            <text x="100" y="110" fill="#64748b" fontSize="10" textAnchor="middle">SLA Target: 100%</text>
          </svg>
          <div style={{ textAlign: 'center', marginTop: 12, color: '#94a3b8', fontSize: 13 }}>
            {data.overdueRequests > 0 ? `⚠️ ${data.overdueRequests} overdue requests` : '✅ All requests within SLA'}
          </div>
        </div>
      </div>

      {/* Request Table */}
      <div style={s.card}>
        <h3 style={s.cardTitle}>📑 All Rights Requests</h3>
        <table style={s.table}>
          <thead><tr>
            <th style={s.th}>REQ ID</th><th style={s.th}>TYPE</th><th style={s.th}>PRINCIPAL</th>
            <th style={s.th}>SECTOR</th><th style={s.th}>STATE</th><th style={s.th}>DPDP</th><th style={s.th}>ACTION</th>
          </tr></thead>
          <tbody>
            {requests.map((r, i) => (
              <tr key={i}>
                <td style={s.td}><span style={{ fontFamily: 'monospace', fontSize: 12 }}>{r.requestId}</span></td>
                <td style={s.td}>{typeIcons[r.rightType]} {r.rightType}</td>
                <td style={s.td}>{r.principalId}</td>
                <td style={s.td}>{r.sector}</td>
                <td style={s.td}><span style={{ ...s.badge, background: (stateColors[r.state] || '#64748b') + '20', color: stateColors[r.state] }}>{r.state}</span></td>
                <td style={{ ...s.td, fontSize: 11, color: '#64748b' }}>{r.dpdpSection}</td>
                <td style={s.td}>
                  {r.state !== 'COMPLETED' && r.state !== 'REJECTED' &&
                    <button style={s.tblBtn} onClick={() => advanceRequest(r.requestId)}>▶ Advance</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

const s = {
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
  primaryBtn: { padding: '10px 24px', borderRadius: 8, border: 'none', cursor: 'pointer', fontSize: 14, fontWeight: 700, background: '#6366f1', color: 'white' },
  formGrid: { display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 12 },
  label: { display: 'block', fontSize: 11, color: '#64748b', fontWeight: 600, marginBottom: 4, letterSpacing: 1 },
  input: { width: '100%', padding: '8px 12px', borderRadius: 6, border: '1px solid #334155', background: '#1e293b', color: '#e2e8f0', fontSize: 13, boxSizing: 'border-box' },
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { textAlign: 'left', padding: '10px 12px', borderBottom: '1px solid #334155', color: '#64748b', fontSize: 11, fontWeight: 600, letterSpacing: 1 },
  td: { padding: '10px 12px', borderBottom: '1px solid #1e293b', fontSize: 13 },
  badge: { padding: '2px 8px', borderRadius: 20, fontSize: 11, fontWeight: 700 },
  tblBtn: { padding: '3px 10px', borderRadius: 5, border: 'none', cursor: 'pointer', fontSize: 11, fontWeight: 600, background: '#6366f120', color: '#6366f1' },
};
