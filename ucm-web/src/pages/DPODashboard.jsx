import React from 'react'
import { Shield, AlertTriangle, TrendingUp, FileText, Users, CheckCircle2, Clock, BarChart3, Mic } from 'lucide-react'
import { GaugeChart, PieChart, BarChart, DonutChart, AreaChart, AnimatedCounter, ProgressRing, SparkLine } from '../components/Charts'

const RISK_SECTORS = [
  { name: 'BFSI', risk: 98, compliance: 97, consents: 1247, issues: 2 },
  { name: 'Healthcare', risk: 95, compliance: 94, consents: 892, issues: 3 },
  { name: 'Telecom', risk: 92, compliance: 96, consents: 2103, issues: 1 },
  { name: 'Social Media', risk: 89, compliance: 91, consents: 456, issues: 5 },
  { name: 'Fintech', risk: 96, compliance: 98, consents: 678, issues: 0 },
  { name: 'Government', risk: 94, compliance: 99, consents: 567, issues: 1 },
]

const ALERTS = [
  { type: 'warning', msg: 'Re-consent required for 23 expired BFSI consents', time: '2 hours ago' },
  { type: 'info', msg: 'Audit chain verification completed — all entries valid', time: '5 hours ago' },
  { type: 'success', msg: 'Healthcare sector template updated to v3.2', time: '1 day ago' },
  { type: 'danger', msg: 'Potential breach detected — investigating ECOM-2024-003', time: '1 day ago' },
]

const MONTHLY_ISSUES = [
  { label: 'Jul', value: 8 }, { label: 'Aug', value: 12 }, { label: 'Sep', value: 6 },
  { label: 'Oct', value: 15 }, { label: 'Nov', value: 9 }, { label: 'Dec', value: 12 },
]

export default function DPODashboard() {
  const avgCompliance = Math.round(RISK_SECTORS.reduce((a, s) => a + s.compliance, 0) / RISK_SECTORS.length)

  return (
    <div>
      <div className="page-header">
        <h1>DPO Dashboard</h1>
        <p>Data Protection Officer — Compliance overview, risk indicators, and audit readiness</p>
      </div>

      {/* Stats with animated counters + sparklines */}
      <div className="stats-grid">
        <div className="stat-card green animate-in">
          <div className="stat-label">Overall Compliance</div>
          <div className="stat-value"><AnimatedCounter value={96} suffix="%" /></div>
          <SparkLine data={[82, 85, 88, 90, 92, 94, 96]} color="#10b981" width={80} height={20} />
        </div>
        <div className="stat-card blue animate-in">
          <div className="stat-label">Active Sectors</div>
          <div className="stat-value"><AnimatedCounter value={19} /></div>
          <SparkLine data={[10, 12, 14, 16, 18, 19]} color="#3b82f6" width={80} height={20} />
        </div>
        <div className="stat-card purple animate-in">
          <div className="stat-label">Voice Consents</div>
          <div className="stat-value"><AnimatedCounter value={423} /></div>
          <SparkLine data={[50, 120, 200, 290, 350, 423]} color="#8b5cf6" width={80} height={20} />
        </div>
        <div className="stat-card orange animate-in">
          <div className="stat-label">Open Issues</div>
          <div className="stat-value"><AnimatedCounter value={12} /></div>
          <SparkLine data={[25, 20, 18, 15, 14, 12]} color="#f59e0b" width={80} height={20} />
        </div>
      </div>

      {/* Charts Row: Compliance Gauge + Issue Trend + Issue Pie */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.5fr 1fr', gap: 16, marginBottom: 24 }}>
        <div className="card animate-in" style={{ padding: 20, textAlign: 'center' }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 8 }}>🛡️ Overall Compliance</div>
          <GaugeChart value={avgCompliance} max={100} size={160} label="DPDP Score" />
        </div>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>📉 Monthly Issues Trend</div>
          <AreaChart data={MONTHLY_ISSUES} width={400} height={130} color="#f59e0b" />
        </div>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>📊 Issue Categories</div>
          <PieChart data={[
            { label: 'Consent Expiry', value: 5, color: '#f59e0b' },
            { label: 'Breach Alert', value: 2, color: '#ef4444' },
            { label: 'Config Error', value: 3, color: '#3b82f6' },
            { label: 'Access Request', value: 2, color: '#8b5cf6' },
          ]} size={120} innerRadius={25} />
        </div>
      </div>

      <div className="grid-2">
        {/* Sector Compliance — BAR CHART + TABLE */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">Sector Compliance Matrix</div>
            <span className="badge badge-green">Live</span>
          </div>
          <div className="card-body" style={{ padding: 16 }}>
            <BarChart
              data={RISK_SECTORS.map(s => ({
                label: s.name.substring(0, 6), value: s.compliance,
                color: s.compliance >= 95 ? '#10b981' : s.compliance >= 90 ? '#f59e0b' : '#ef4444'
              }))}
              height={150}
            />
            <div style={{ marginTop: 16, fontSize: 11, color: 'var(--text-muted)' }}>
              {RISK_SECTORS.map(s => (
                <div key={s.name} style={{ display: 'flex', justifyContent: 'space-between', padding: '4px 0', borderBottom: '1px solid var(--border)' }}>
                  <span style={{ fontWeight: 600 }}>{s.name}</span>
                  <div style={{ display: 'flex', gap: 12 }}>
                    <span>Risk: {s.risk}%</span>
                    <span>{s.consents.toLocaleString()} consents</span>
                    <span className={`badge ${s.issues === 0 ? 'badge-green' : s.issues <= 2 ? 'badge-yellow' : 'badge-red'}`}>{s.issues} issues</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* AI Alerts */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">AI Alerts & Notifications</div>
          </div>
          <div className="card-body">
            {ALERTS.map((alert, i) => (
              <div key={i} style={{ display: 'flex', gap: 12, padding: '14px 0', borderBottom: i < ALERTS.length - 1 ? '1px solid var(--border)' : 'none' }}>
                {alert.type === 'warning' && <AlertTriangle size={16} style={{ color: 'var(--warning-400)', marginTop: 2, flexShrink: 0 }} />}
                {alert.type === 'info' && <Shield size={16} style={{ color: 'var(--primary-400)', marginTop: 2, flexShrink: 0 }} />}
                {alert.type === 'success' && <CheckCircle2 size={16} style={{ color: 'var(--success-400)', marginTop: 2, flexShrink: 0 }} />}
                {alert.type === 'danger' && <AlertTriangle size={16} style={{ color: 'var(--danger-400)', marginTop: 2, flexShrink: 0 }} />}
                <div style={{ flex: 1 }}>
                  <div style={{ fontSize: 13, color: 'var(--text-secondary)', lineHeight: 1.4 }}>{alert.msg}</div>
                  <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 4 }}>{alert.time}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Audit Readiness with Progress Rings */}
      <div className="card animate-in" style={{ marginTop: 20 }}>
        <div className="card-header">
          <div className="card-title">Audit Readiness Report</div>
          <button className="btn btn-sm btn-primary"><FileText size={14} /> Export Report</button>
        </div>
        <div className="card-body">
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(120px, 1fr))', gap: 16 }}>
            {[
              { label: 'Consent Records', value: 100, count: '7,139', color: '#3b82f6' },
              { label: 'Audit Entries', value: 100, count: '24,567', color: '#10b981' },
              { label: 'Voice Artifacts', value: 100, count: '423', color: '#8b5cf6' },
              { label: 'Data Principals', value: 100, count: '5,892', color: '#06b6d4' },
              { label: 'Breach Reports', value: 100, count: '3', color: '#f59e0b' },
              { label: 'Chain Integrity', value: 100, count: '100%', color: '#ec4899' },
            ].map((item, i) => (
              <div key={i} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 8 }}>
                <ProgressRing value={item.value} size={56} strokeWidth={5} color={item.color} />
                <div style={{ fontSize: 14, fontWeight: 700 }}>{item.count}</div>
                <div style={{ fontSize: 10, color: 'var(--text-muted)', textAlign: 'center' }}>{item.label}</div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
