import React, { useState, useEffect } from 'react';
const API = 'http://localhost:9090/api/v1/simulation';

export default function BreachSimulationPage() {
  const [scenarios, setScenarios] = useState({});
  const [results, setResults] = useState([]);
  const [gapReport, setGapReport] = useState(null);
  const [auditResult, setAuditResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);

  useEffect(() => {
    Promise.all([
      fetch(`${API}/scenarios`).then(r => r.json()),
      fetch(`${API}/results`).then(r => r.json()),
    ]).then(([sc, res]) => { setScenarios(sc); setResults(res.simulations || []); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  const runSim = async (type) => {
    setRunning(true);
    const res = await fetch(`${API}/run`, { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ scenario: type, executedBy: 'admin' }) });
    const d = await res.json();
    setResults(prev => [d, ...prev]);
    setRunning(false);
  };

  const runGap = async () => {
    const res = await fetch(`${API}/gap-analysis`, { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sector: 'BFSI' }) });
    setGapReport(await res.json());
  };

  const runAudit = async () => {
    const res = await fetch(`${API}/audit-rehearsal`, { method: 'POST' });
    setAuditResult(await res.json());
  };

  if (loading) return <div style={s.page}><div style={s.spinner}>Loading Breach Simulation Engine...</div></div>;

  const sevColors = { CRITICAL: '#dc2626', HIGH: '#ef4444', MEDIUM: '#f59e0b', LOW: '#10b981' };
  const gradeColors = { A: '#10b981', B: '#3b82f6', C: '#f59e0b', F: '#ef4444' };

  return (
    <div style={s.page}>
      <h1 style={s.title}>💥 Breach Simulation & Audit Engine</h1>
      <p style={s.subtitle}>Phase 6, 13-14 — 8 scenarios, DPDP Board audit rehearsal, ISO Gap Analysis</p>

      {/* Action Buttons */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 24, flexWrap: 'wrap' }}>
        <button style={s.primaryBtn} onClick={runGap}>📊 Run ISO Gap Analysis</button>
        <button style={{ ...s.primaryBtn, background: '#f59e0b' }} onClick={runAudit}>🏛️ DPDP Board Audit Rehearsal</button>
      </div>

      {/* Scenario Cards */}
      <div style={s.card}>
        <h3 style={s.cardTitle}>🎯 Breach Scenarios — Click to Simulate</h3>
        <div style={s.scenarioGrid}>
          {Object.entries(scenarios).map(([key, sc]) => (
            <div key={key} style={{ ...s.scenarioCard, borderLeft: `4px solid ${sevColors[sc.severity]}` }}
                 onClick={() => !running && runSim(key)}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontWeight: 700, color: '#f1f5f9', fontSize: 14 }}>{sc.name}</span>
                <span style={{ ...s.badge, background: sevColors[sc.severity] + '20', color: sevColors[sc.severity] }}>{sc.severity}</span>
              </div>
              <div style={{ color: '#94a3b8', fontSize: 12, marginTop: 6 }}>{sc.description}</div>
              <div style={{ color: '#64748b', fontSize: 11, marginTop: 6 }}>
                Vector: {sc.attackVector} • Records: {sc.affectedRecords?.toLocaleString()}
              </div>
              <button style={{ ...s.simBtn, marginTop: 8 }} disabled={running}>
                {running ? '⏳ Running...' : '▶ Run Simulation'}
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Simulation Results */}
      {results.length > 0 && (
        <div style={s.card}>
          <h3 style={s.cardTitle}>📈 Simulation Results</h3>
          {results.map((r, i) => (
            <div key={i} style={{ ...s.resultCard, borderLeft: `4px solid ${gradeColors[r.grade] || '#64748b'}` }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <span style={{ fontWeight: 700, color: '#f1f5f9' }}>{r.scenarioName}</span>
                  <span style={{ ...s.badge, background: sevColors[r.severity] + '20', color: sevColors[r.severity], marginLeft: 8 }}>{r.severity}</span>
                </div>
                <div style={{ fontSize: 32, fontWeight: 800, color: gradeColors[r.grade] }}>{r.grade}</div>
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 12, marginTop: 12 }}>
                {r.scores && Object.entries(r.scores).filter(([k]) => k !== 'overall').map(([k, v]) => (
                  <div key={k} style={s.scoreBox}>
                    <div style={{ fontSize: 11, color: '#64748b', textTransform: 'uppercase' }}>{k}</div>
                    <div style={{ fontSize: 24, fontWeight: 800, color: v >= 80 ? '#10b981' : v >= 60 ? '#f59e0b' : '#ef4444' }}>{v}</div>
                  </div>
                ))}
              </div>
              <div style={{ marginTop: 8, fontSize: 12, color: '#64748b' }}>
                Detection: {r.detectionTimeMinutes}min • Containment: {r.containmentTimeMinutes}min • Notification: {r.notificationTimeHours}hrs
              </div>
              {r.findings && r.findings.map((f, fi) => <div key={fi} style={{ fontSize: 12, color: '#f59e0b', marginTop: 4 }}>⚠️ {f}</div>)}
            </div>
          ))}
        </div>
      )}

      {/* Gap Analysis Report */}
      {gapReport && (
        <div style={s.card}>
          <h3 style={s.cardTitle}>📊 ISO 27001 Gap Analysis — {gapReport.sector}</h3>
          <div style={s.kpiRow}>
            <div style={s.kpiCard}><div style={s.kpiLabel}>MATURITY</div><div style={{ ...s.kpiValue, color: '#6366f1' }}>{gapReport.maturityLevel}</div></div>
            <div style={s.kpiCard}><div style={s.kpiLabel}>SCORE</div><div style={{ ...s.kpiValue, color: '#10b981' }}>{gapReport.maturityScore}%</div></div>
            <div style={s.kpiCard}><div style={s.kpiLabel}>IMPLEMENTED</div><div style={{ ...s.kpiValue, color: '#10b981' }}>{gapReport.implemented}</div></div>
            <div style={s.kpiCard}><div style={s.kpiLabel}>CRITICAL GAPS</div><div style={{ ...s.kpiValue, color: '#ef4444' }}>{gapReport.criticalGaps}</div></div>
          </div>
          {/* Gap bar chart SVG */}
          <svg viewBox="0 0 500 100" style={{ width: '100%', height: 100 }}>
            {['implemented', 'partial', 'notImplemented'].map((key, i) => {
              const val = gapReport[key] || 0;
              const total = gapReport.totalControls || 1;
              const colors = ['#10b981', '#f59e0b', '#ef4444'];
              const prevWidth = ['implemented', 'partial', 'notImplemented'].slice(0, i).reduce((s, k) => s + ((gapReport[k] || 0) / total * 480), 0);
              return <rect key={key} x={10 + prevWidth} y={20} width={val / total * 480} height={40} fill={colors[i]} rx={4} />;
            })}
            <text x={250} y={80} fill="#94a3b8" fontSize="11" textAnchor="middle">
              ✅ {gapReport.implemented} Implemented • 🟡 {gapReport.partial} Partial • ❌ {gapReport.notImplemented} Not Implemented
            </text>
          </svg>
        </div>
      )}

      {/* DPDP Audit Result */}
      {auditResult && (
        <div style={s.card}>
          <h3 style={s.cardTitle}>🏛️ DPDP Board Audit Rehearsal — Score: {auditResult.overallScore}%</h3>
          <table style={s.table}>
            <thead><tr><th style={s.th}>CHECKLIST ITEM</th><th style={s.th}>DPDP SECTION</th><th style={s.th}>STATUS</th></tr></thead>
            <tbody>
              {(auditResult.checklist || []).map((item, i) => (
                <tr key={i}>
                  <td style={s.td}>{item.item}</td>
                  <td style={{ ...s.td, color: '#64748b', fontSize: 12 }}>{item.section}</td>
                  <td style={s.td}><span style={{ color: item.status === 'PASS' ? '#10b981' : '#f59e0b', fontWeight: 700 }}>
                    {item.status === 'PASS' ? '✅ PASS' : '🟡 PARTIAL'}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

const s = {
  page: { padding: 24, minHeight: '100vh', color: '#e2e8f0' },
  title: { fontSize: 28, fontWeight: 800, margin: 0, color: '#f1f5f9' },
  subtitle: { color: '#94a3b8', marginTop: 4, marginBottom: 24 },
  spinner: { textAlign: 'center', padding: 60, color: '#6366f1', fontSize: 18 },
  kpiRow: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: 12, marginBottom: 16 },
  kpiCard: { background: '#1e293b', borderRadius: 8, padding: '10px 14px' },
  kpiLabel: { fontSize: 10, fontWeight: 600, color: '#64748b', letterSpacing: 1 },
  kpiValue: { fontSize: 24, fontWeight: 800, marginTop: 2 },
  card: { background: '#0f172a', borderRadius: 12, padding: 20, marginBottom: 20 },
  cardTitle: { color: '#e2e8f0', fontSize: 18, fontWeight: 700, marginTop: 0, marginBottom: 16 },
  primaryBtn: { padding: '10px 24px', borderRadius: 8, border: 'none', cursor: 'pointer', fontSize: 14, fontWeight: 700, background: '#6366f1', color: 'white' },
  scenarioGrid: { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 16 },
  scenarioCard: { background: '#1e293b', borderRadius: 10, padding: 16, cursor: 'pointer' },
  simBtn: { padding: '5px 14px', borderRadius: 6, border: 'none', cursor: 'pointer', fontSize: 12, fontWeight: 600, background: '#6366f120', color: '#6366f1', width: '100%' },
  resultCard: { background: '#1e293b', borderRadius: 10, padding: 14, marginBottom: 10 },
  scoreBox: { background: '#0f172a', borderRadius: 8, padding: 10, textAlign: 'center' },
  badge: { padding: '2px 8px', borderRadius: 20, fontSize: 11, fontWeight: 700 },
  table: { width: '100%', borderCollapse: 'collapse' },
  th: { textAlign: 'left', padding: '10px 12px', borderBottom: '1px solid #334155', color: '#64748b', fontSize: 11, fontWeight: 600, letterSpacing: 1 },
  td: { padding: '10px 12px', borderBottom: '1px solid #1e293b', fontSize: 13 },
};
