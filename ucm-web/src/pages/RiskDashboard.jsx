import React, { useState, useEffect } from 'react'
import { AlertTriangle, Shield, TrendingUp, ChevronRight, Filter } from 'lucide-react'

const HEATMAP_COLORS = [
  ['#22c55e', '#86efac', '#fde047', '#fb923c', '#ef4444'],
  ['#86efac', '#fde047', '#fb923c', '#ef4444', '#dc2626'],
  ['#fde047', '#fb923c', '#ef4444', '#dc2626', '#991b1b'],
  ['#fb923c', '#ef4444', '#dc2626', '#991b1b', '#7f1d1d'],
  ['#ef4444', '#dc2626', '#991b1b', '#7f1d1d', '#450a0a'],
]

const LEVEL_COLORS = { CRITICAL: 'badge-red', HIGH: 'badge-yellow', MEDIUM: 'badge-blue', LOW: 'badge-green' }

export default function RiskDashboard() {
  const [risks, setRisks] = useState([])
  const [heatmap, setHeatmap] = useState(null)
  const [stats, setStats] = useState({})
  const [selected, setSelected] = useState(null)
  const [sectorFilter, setSectorFilter] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      fetch('/api/v1/grc/risks').then(r => r.json()),
      fetch('/api/v1/grc/heatmap').then(r => r.json()),
      fetch('/api/v1/grc/stats').then(r => r.json()),
    ]).then(([risksData, heatmapData, statsData]) => {
      setRisks(risksData)
      setHeatmap(heatmapData)
      setStats(statsData)
      setLoading(false)
    }).catch(() => setLoading(false))
  }, [])

  const filtered = risks.filter(r => !sectorFilter || r.sectorCode === sectorFilter || r.sectorCode === 'ALL')
  const sectors = [...new Set(risks.map(r => r.sectorCode))]

  return (
    <div>
      <div className="page-header">
        <h1>GRC — Risk & Compliance Dashboard</h1>
        <p>Enterprise risk register, 5×5 risk heatmap, sector-specific DPDP compliance risks with mitigation tracking</p>
      </div>

      {/* Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 12, marginBottom: 20 }}>
        {[
          { label: 'Total Risks', value: stats.totalRisks || 0, icon: '⚠️', color: 'var(--warning-400)' },
          { label: 'Critical', value: stats.critical || 0, icon: '🔴', color: '#ef4444' },
          { label: 'High', value: stats.high || 0, icon: '🟠', color: '#f97316' },
          { label: 'Open', value: stats.open || 0, icon: '📋', color: 'var(--primary-400)' },
          { label: 'Avg Score', value: (stats.avgRiskScore || 0).toFixed(1), icon: '📊', color: 'var(--text-primary)' },
        ].map((s, i) => (
          <div key={i} className="glass-card animate-in" style={{ padding: 16, textAlign: 'center' }}>
            <div style={{ fontSize: 20 }}>{s.icon}</div>
            <div style={{ fontFamily: 'Outfit', fontSize: 24, fontWeight: 700, color: s.color }}>{s.value}</div>
            <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>{s.label}</div>
          </div>
        ))}
      </div>

      <div style={{ display: 'flex', gap: 16, marginBottom: 20 }}>
        {/* 5x5 Risk Heatmap */}
        <div className="card animate-in" style={{ flex: '0 0 320px' }}>
          <div className="card-header">
            <div className="card-title">Risk Heatmap (5×5)</div>
          </div>
          <div className="card-body" style={{ padding: 16 }}>
            {heatmap && (
              <div>
                <div style={{ display: 'flex', gap: 2, marginBottom: 4 }}>
                  <div style={{ width: 30 }} />
                  {[1,2,3,4,5].map(i => (
                    <div key={i} style={{ flex: 1, textAlign: 'center', fontSize: 9, color: 'var(--text-muted)' }}>{i}</div>
                  ))}
                </div>
                {[4,3,2,1,0].map(l => (
                  <div key={l} style={{ display: 'flex', gap: 2, marginBottom: 2 }}>
                    <div style={{ width: 30, display: 'flex', alignItems: 'center', justifyContent: 'flex-end', paddingRight: 4, fontSize: 9, color: 'var(--text-muted)' }}>{l + 1}</div>
                    {[0,1,2,3,4].map(i => (
                      <div key={i} style={{
                        flex: 1, aspectRatio: '1', borderRadius: 4,
                        background: HEATMAP_COLORS[l][i],
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        fontSize: 12, fontWeight: 700, color: '#fff',
                        opacity: heatmap.matrix[l][i] > 0 ? 1 : 0.3,
                        cursor: 'pointer'
                      }}>
                        {heatmap.matrix[l][i] > 0 ? heatmap.matrix[l][i] : ''}
                      </div>
                    ))}
                  </div>
                ))}
                <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 8, fontSize: 9, color: 'var(--text-muted)' }}>
                  <span>← Impact →</span>
                  <span>↑ Likelihood</span>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Risk Level Distribution */}
        <div className="card animate-in" style={{ flex: 1 }}>
          <div className="card-header">
            <div className="card-title">Risk Distribution</div>
            <select value={sectorFilter} onChange={e => setSectorFilter(e.target.value)}
              style={{ padding: '6px 10px', background: 'var(--surface-3)', border: '1px solid var(--border)', borderRadius: 6, color: 'var(--text-primary)', fontSize: 12 }}>
              <option value="">All Sectors</option>
              {sectors.map(s => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div className="card-body">
            {['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].map(level => {
              const count = filtered.filter(r => r.riskLevel === level).length
              const pct = filtered.length > 0 ? (count / filtered.length) * 100 : 0
              return (
                <div key={level} style={{ marginBottom: 12 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12, marginBottom: 4 }}>
                    <span className={`badge ${LEVEL_COLORS[level]}`}>{level}</span>
                    <span style={{ fontWeight: 600 }}>{count} risks ({pct.toFixed(0)}%)</span>
                  </div>
                  <div style={{ height: 8, background: 'var(--surface-4)', borderRadius: 4 }}>
                    <div style={{
                      width: `${pct}%`, height: '100%', borderRadius: 4, transition: 'width 0.3s',
                      background: level === 'CRITICAL' ? '#ef4444' : level === 'HIGH' ? '#f97316' : level === 'MEDIUM' ? '#3b82f6' : '#22c55e'
                    }} />
                  </div>
                </div>
              )
            })}
            {/* Category breakdown */}
            <div style={{ marginTop: 16, fontSize: 12, fontWeight: 700 }}>By Category</div>
            {stats.byCategory && Object.entries(stats.byCategory).map(([cat, count]) => (
              <div key={cat} style={{ display: 'flex', justifyContent: 'space-between', padding: '6px 0', fontSize: 12, borderBottom: '1px solid var(--border)' }}>
                <span>{cat}</span>
                <span className="badge badge-blue">{String(count)}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Risk Register Table */}
      <div className="card animate-in">
        <div className="card-header">
          <div className="card-title">Risk Register ({filtered.length} risks)</div>
        </div>
        <div className="card-body" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>Risk</th>
                <th>Sector</th>
                <th>DPDP Section</th>
                <th>L × I</th>
                <th>Score</th>
                <th>Level</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(r => (
                <tr key={r.riskId} style={{ cursor: 'pointer' }} onClick={() => setSelected(selected?.riskId === r.riskId ? null : r)}>
                  <td>
                    <div style={{ fontWeight: 600, fontSize: 13 }}>{r.title}</div>
                    <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{r.riskId}</div>
                  </td>
                  <td><span className="badge badge-blue">{r.sectorCode}</span></td>
                  <td style={{ fontSize: 12 }}>{r.dpdpSection}</td>
                  <td style={{ fontFamily: 'Outfit', fontSize: 13 }}>{r.likelihood} × {r.impact}</td>
                  <td style={{ fontFamily: 'Outfit', fontWeight: 700, fontSize: 14 }}>{r.riskScore}</td>
                  <td><span className={`badge ${LEVEL_COLORS[r.riskLevel]}`}>{r.riskLevel}</span></td>
                  <td><span className="badge">{r.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Risk Detail Modal */}
      {selected && (
        <div className="card animate-in" style={{ marginTop: 16 }}>
          <div className="card-header">
            <div className="card-title">{selected.title}</div>
            <button className="btn btn-sm" onClick={() => setSelected(null)}>✕</button>
          </div>
          <div className="card-body">
            <div style={{ fontSize: 13, lineHeight: 1.6, marginBottom: 16 }}>{selected.description}</div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 10 }}>
              <div style={{ padding: 10, background: 'var(--surface-3)', borderRadius: 6 }}>
                <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>Risk Source</div>
                <div style={{ fontSize: 12, fontWeight: 600 }}>{selected.riskSource}</div>
              </div>
              <div style={{ padding: 10, background: 'var(--surface-3)', borderRadius: 6 }}>
                <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>Owner</div>
                <div style={{ fontSize: 12, fontWeight: 600 }}>{selected.owner}</div>
              </div>
              <div style={{ padding: 10, background: 'var(--surface-3)', borderRadius: 6 }}>
                <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>Category</div>
                <div style={{ fontSize: 12, fontWeight: 600 }}>{selected.category}</div>
              </div>
            </div>
            <div style={{ marginTop: 12, padding: 14, background: 'var(--surface-3)', borderRadius: 8, borderLeft: '3px solid var(--success-500)' }}>
              <div style={{ fontSize: 12, fontWeight: 700, marginBottom: 6, color: 'var(--success-400)' }}>🛡️ Mitigation Plan</div>
              <div style={{ fontSize: 12, lineHeight: 1.6 }}>{selected.mitigation}</div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
