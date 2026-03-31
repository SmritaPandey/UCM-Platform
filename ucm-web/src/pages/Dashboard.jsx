import React, { useState, useEffect } from 'react'
import { Shield, Users, FileText, Building2, TrendingUp, AlertTriangle, CheckCircle2, Clock, Mic } from 'lucide-react'
import { PieChart, BarChart, SparkLine, AreaChart, AnimatedCounter, DonutChart, ProgressRing } from '../components/Charts'

const DEMO_SECTORS = [
  { code: 'BFSI', name: 'Banking & Finance', consents: 1247, risk: 'HIGH' },
  { code: 'HEALTHCARE', name: 'Healthcare', consents: 892, risk: 'HIGH' },
  { code: 'TELECOM', name: 'Telecom', consents: 2103, risk: 'HIGH' },
  { code: 'ECOMMERCE', name: 'E-Commerce', consents: 3456, risk: 'MEDIUM' },
  { code: 'GOVERNMENT', name: 'Government', consents: 567, risk: 'HIGH' },
  { code: 'EDUCATION', name: 'Education', consents: 234, risk: 'MEDIUM' },
]

const LIFECYCLE_STATES = [
  { key: 'EXPLICIT_GRANTED', label: 'Granted', count: 5234, color: '#10b981' },
  { key: 'PARTIAL_GRANTED', label: 'Partial', count: 892, color: '#3b82f6' },
  { key: 'DENIED', label: 'Denied', count: 345, color: '#ef4444' },
  { key: 'REVOKED', label: 'Revoked', count: 178, color: '#f59e0b' },
  { key: 'EXPIRED', label: 'Expired', count: 67, color: '#64748b' },
  { key: 'VOICE_CAPTURED', label: 'Voice', count: 423, color: '#8b5cf6' },
]

const MONTHLY_TREND = [
  { label: 'Jan', value: 420 }, { label: 'Feb', value: 580 }, { label: 'Mar', value: 750 },
  { label: 'Apr', value: 690 }, { label: 'May', value: 920 }, { label: 'Jun', value: 1100 },
  { label: 'Jul', value: 1340 }, { label: 'Aug', value: 1250 }, { label: 'Sep', value: 1580 },
  { label: 'Oct', value: 1720 }, { label: 'Nov', value: 1890 }, { label: 'Dec', value: 2100 },
]

const RISK_DISTRIBUTION = [
  { label: 'High', value: 11, color: '#ef4444' },
  { label: 'Medium', value: 5, color: '#f59e0b' },
  { label: 'Low', value: 3, color: '#10b981' },
]

export default function Dashboard() {
  const [animateIn, setAnimateIn] = useState(false)
  useEffect(() => { setAnimateIn(true) }, [])
  const totalConsents = LIFECYCLE_STATES.reduce((a, b) => a + b.count, 0)

  return (
    <div className={animateIn ? 'animate-in' : ''}>
      <div className="page-header">
        <h1>Consent Dashboard</h1>
        <p>Universal Consent & Compliance Management — Real-time overview</p>
      </div>

      {/* Stats Grid with Animated Counters + Sparklines */}
      <div className="stats-grid">
        <div className="stat-card blue animate-in">
          <div className="stat-label">Total Consents</div>
          <div className="stat-value"><AnimatedCounter value={totalConsents} /></div>
          <SparkLine data={[320, 450, 520, 680, 750, 890, 1020, 1150, 1340, 1500, 1680, totalConsents]} color="#3b82f6" width={100} height={24} />
        </div>
        <div className="stat-card green animate-in">
          <div className="stat-label">Active Consents</div>
          <div className="stat-value"><AnimatedCounter value={6126} /></div>
          <SparkLine data={[2100, 2800, 3400, 3900, 4500, 5100, 5600, 5900, 6126]} color="#10b981" width={100} height={24} />
        </div>
        <div className="stat-card purple animate-in">
          <div className="stat-label">Voice Consents</div>
          <div className="stat-value"><AnimatedCounter value={423} /></div>
          <SparkLine data={[20, 45, 80, 120, 180, 250, 310, 370, 423]} color="#8b5cf6" width={100} height={24} />
        </div>
        <div className="stat-card orange animate-in">
          <div className="stat-label">Sectors Active</div>
          <div className="stat-value"><AnimatedCounter value={19} /></div>
          <SparkLine data={[5, 8, 10, 12, 14, 16, 17, 18, 19]} color="#f59e0b" width={100} height={24} />
        </div>
      </div>

      <div className="grid-2">
        {/* Consent Lifecycle — PIE CHART */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">📊 Consent Lifecycle Distribution</div>
          </div>
          <div className="card-body" style={{ display: 'flex', justifyContent: 'center', padding: 20 }}>
            <PieChart
              data={LIFECYCLE_STATES.map(s => ({ label: s.label, value: s.count, color: s.color }))}
              size={220} innerRadius={50}
            />
          </div>
        </div>

        {/* Sector-Wise — BAR CHART */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">📈 Sector-Wise Consents</div>
          </div>
          <div className="card-body" style={{ padding: 20 }}>
            <BarChart
              data={DEMO_SECTORS.map(s => ({
                label: s.code, value: s.consents,
                color: s.risk === 'HIGH' ? '#ef4444' : s.risk === 'MEDIUM' ? '#f59e0b' : '#10b981'
              }))}
              height={180}
            />
          </div>
        </div>
      </div>

      {/* Monthly Consent Trend — AREA CHART */}
      <div className="card animate-in" style={{ marginTop: 20 }}>
        <div className="card-header">
          <div className="card-title">📉 Monthly Consent Volume Trend</div>
        </div>
        <div className="card-body" style={{ padding: 20 }}>
          <AreaChart data={MONTHLY_TREND} width={700} height={180} color="#3b82f6" />
        </div>
      </div>

      <div className="grid-2" style={{ marginTop: 20 }}>
        {/* Sector Risk — DONUT */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">🎯 Sector Risk Distribution</div>
          </div>
          <div className="card-body" style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: 24, padding: 20 }}>
            <DonutChart data={RISK_DISTRIBUTION} size={140} thickness={24} centerValue="19" centerLabel="Sectors" />
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {RISK_DISTRIBUTION.map((d, i) => (
                <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <div style={{ width: 12, height: 12, borderRadius: 3, background: d.color }} />
                  <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>{d.label}: <strong>{d.value}</strong></span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Compliance Status */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">🛡️ DPDP Act 2023 — Compliance</div>
            <span className="badge badge-green">✓ Fully Compliant</span>
          </div>
          <div className="card-body" style={{ padding: 20 }}>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 12 }}>
              {[
                { label: 'Consent Capture', pct: 100, color: '#10b981' },
                { label: 'Voice Consent', pct: 100, color: '#8b5cf6' },
                { label: 'Multi-Language', pct: 100, color: '#3b82f6' },
                { label: 'Audit Trail', pct: 100, color: '#06b6d4' },
                { label: 'Dark Pattern Free', pct: 100, color: '#f59e0b' },
                { label: 'Air-Gap Ready', pct: 100, color: '#ec4899' },
              ].map((item, i) => (
                <div key={i} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 6 }}>
                  <ProgressRing value={item.pct} size={48} strokeWidth={5} color={item.color} />
                  <span style={{ fontSize: 10, color: 'var(--text-muted)', textAlign: 'center' }}>{item.label}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
