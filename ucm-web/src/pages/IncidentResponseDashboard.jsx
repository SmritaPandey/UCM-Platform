import React, { useState, useEffect } from 'react';
const API = 'http://localhost:9090/api/v1/incidents';

export default function IncidentResponseDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState(null);

  useEffect(() => { fetchData(); }, []);
  const fetchData = () => {
    setLoading(true);
    fetch(API).then(r => r.json()).then(d => { setData(d); setLoading(false); }).catch(() => setLoading(false));
  };

  const advanceState = async (incidentId) => {
    await fetch(`${API}/${incidentId}/advance`, { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ actor: 'admin', notes: 'Advanced via dashboard' }) });
    fetchData();
  };

  const generateCertIn = async (id) => {
    const res = await fetch(`${API}/${id}/cert-in`, { method: 'POST' });
    const d = await res.json(); alert(`CERT-In Report: ${d.reportId}`); fetchData();
  };

  const generateDPDPBoard = async (id) => {
    const res = await fetch(`${API}/${id}/dpdp-board`, { method: 'POST' });
    const d = await res.json(); alert(`DPDP Board Report: ${d.reportId}`); fetchData();
  };

  if (loading) return <div style={s.page}><div style={s.spinner}>Loading Incident Response Dashboard...</div></div>;
  if (!data) return <div style={s.page}><div style={s.error}>Failed to load</div></div>;

  const incidents = data.incidents || [];
  const states = data.workflowStates || [];
  const sevColors = { CRITICAL: '#dc2626', HIGH: '#ef4444', MEDIUM: '#f59e0b', LOW: '#10b981' };
  const stateColors = { DETECTED: '#ef4444', TRIAGED: '#f59e0b', CONTAINED: '#3b82f6', ERADICATED: '#8b5cf6', RECOVERED: '#10b981', POST_REVIEW: '#06b6d4', CLOSED: '#64748b' };

  return (
    <div style={s.page}>
      <h1 style={s.title}>🚨 Incident Response Center</h1>
      <p style={s.subtitle}>RBI Advisory Area 8 — CERT-In + DPDP Board 72-hour notification</p>

      <div style={s.kpiRow}>
        {[
          { label: 'TOTAL INCIDENTS', value: data.totalIncidents, color: '#6366f1' },
          { label: 'ACTIVE', value: data.activeIncidents, color: '#ef4444' },
          { label: 'PENDING CERT-IN', value: data.pendingCertIn, color: '#f59e0b' },
          { label: 'PENDING DPDP BOARD', value: data.pendingDPDPBoard, color: '#dc2626' },
        ].map((k, i) => (
          <div key={i} style={{ ...s.kpiCard, borderTop: `3px solid ${k.color}` }}>
            <div style={s.kpiLabel}>{k.label}</div>
            <div style={{ ...s.kpiValue, color: k.color }}>{k.value}</div>
          </div>
        ))}
      </div>

      {/* Workflow Pipeline SVG */}
      <div style={s.card}>
        <h3 style={s.cardTitle}>📋 Workflow Pipeline</h3>
        <svg viewBox="0 0 800 60" style={{ width: '100%', height: 60 }}>
          {states.map((st, i) => {
            const x = 10 + (i * 112);
            const count = incidents.filter(inc => inc.state === st).length;
            return (
              <g key={st}>
                <rect x={x} y={10} width={100} height={36} rx={8} fill={stateColors[st] || '#334155'} opacity={0.8} />
                <text x={x + 50} y={25} fill="white" fontSize="10" textAnchor="middle" fontWeight="700">{st}</text>
                <text x={x + 50} y={40} fill="white" fontSize="12" textAnchor="middle" fontWeight="800">{count}</text>
                {i < states.length - 1 && <line x1={x + 100} y1={28} x2={x + 112} y2={28} stroke="#475569" strokeWidth="2" markerEnd="url(#arrow)" />}
              </g>
            );
          })}
          <defs><marker id="arrow" markerWidth="6" markerHeight="6" refX="6" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6Z" fill="#475569" /></marker></defs>
        </svg>
      </div>

      {/* Incident Cards */}
      <div style={s.card}>
        <h3 style={s.cardTitle}>🔥 Active Incidents</h3>
        {incidents.map((inc, i) => (
          <div key={i} style={{ ...s.incCard, borderLeft: `4px solid ${sevColors[inc.severity] || '#64748b'}` }}
               onClick={() => setSelected(selected === i ? null : i)}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <span style={{ fontWeight: 700, color: '#f1f5f9' }}>{inc.incidentId}</span>
                <span style={{ ...s.badge, background: sevColors[inc.severity] + '20', color: sevColors[inc.severity], marginLeft: 8 }}>{inc.severity}</span>
                <span style={{ ...s.badge, background: stateColors[inc.state] + '20', color: stateColors[inc.state], marginLeft: 4 }}>{inc.state}</span>
              </div>
              <div style={{ display: 'flex', gap: 6 }}>
                {inc.state !== 'CLOSED' && <button style={s.btn} onClick={(e) => { e.stopPropagation(); advanceState(inc.incidentId); }}>▶ Advance</button>}
                {inc.certInRequired && !inc.certInNotified && <button style={{ ...s.btn, background: '#f59e0b20', color: '#f59e0b' }} onClick={(e) => { e.stopPropagation(); generateCertIn(inc.incidentId); }}>CERT-In</button>}
                {inc.dpdpBoardRequired && !inc.dpdpBoardNotified && <button style={{ ...s.btn, background: '#dc262620', color: '#dc2626' }} onClick={(e) => { e.stopPropagation(); generateDPDPBoard(inc.incidentId); }}>DPDP Board</button>}
              </div>
            </div>
            <div style={{ color: '#94a3b8', fontSize: 13, marginTop: 6 }}>{inc.description}</div>
            <div style={{ color: '#64748b', fontSize: 12, marginTop: 4 }}>
              Affected: {inc.affectedSystem} • Records: {inc.affectedRecords} • Detection: {inc.detectionSource}
            </div>
            {selected === i && (
              <div style={{ marginTop: 12, padding: 12, background: '#0f172a', borderRadius: 8 }}>
                <div style={{ fontSize: 13, color: '#94a3b8', marginBottom: 8 }}><b>Containment Steps:</b></div>
                {(inc.containmentSteps || []).map((step, si) => <div key={si} style={{ color: '#64748b', fontSize: 12, paddingLeft: 12 }}>• {step}</div>)}
                <div style={{ fontSize: 13, color: '#94a3b8', marginTop: 8 }}><b>Root Causes:</b></div>
                {(inc.rootCauses || []).map((rc, ri) => <div key={ri} style={{ color: '#64748b', fontSize: 12, paddingLeft: 12 }}>• {rc}</div>)}
              </div>
            )}
          </div>
        ))}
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
  incCard: { background: '#1e293b', borderRadius: 10, padding: 14, marginBottom: 10, cursor: 'pointer' },
  badge: { padding: '2px 8px', borderRadius: 20, fontSize: 11, fontWeight: 700 },
  btn: { padding: '4px 12px', borderRadius: 6, border: 'none', cursor: 'pointer', fontSize: 11, fontWeight: 600, background: '#6366f120', color: '#6366f1' },
};
