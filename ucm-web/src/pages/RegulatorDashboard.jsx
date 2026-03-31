import React from 'react'
import { AlertTriangle, CheckCircle2, FileText, Globe, Shield } from 'lucide-react'
import { GaugeChart, PieChart, BarChart, DonutChart, AreaChart, AnimatedCounter, SparkLine, ProgressRing } from '../components/Charts'

const SECTOR_COMPLIANCE = [
  { sector: 'BFSI', score: 97, consents: 12470, grievances: 3, breaches: 0, crossBorder: 2 },
  { sector: 'Healthcare', score: 94, consents: 8920, grievances: 5, breaches: 1, crossBorder: 0 },
  { sector: 'Telecom', score: 96, consents: 21030, grievances: 2, breaches: 0, crossBorder: 1 },
  { sector: 'E-commerce', score: 91, consents: 15600, grievances: 8, breaches: 1, crossBorder: 3 },
  { sector: 'Government', score: 99, consents: 5670, grievances: 1, breaches: 0, crossBorder: 0 },
  { sector: 'Social Media', score: 88, consents: 4560, grievances: 12, breaches: 2, crossBorder: 5 },
  { sector: 'Fintech', score: 95, consents: 6780, grievances: 4, breaches: 0, crossBorder: 2 },
  { sector: 'Insurance', score: 93, consents: 3450, grievances: 3, breaches: 0, crossBorder: 1 },
  { sector: 'Education', score: 92, consents: 2340, grievances: 2, breaches: 0, crossBorder: 0 },
]

const QUARTERLY_TREND = [
  { label: 'Q1-23', value: 72 }, { label: 'Q2-23', value: 78 }, { label: 'Q3-23', value: 83 },
  { label: 'Q4-23', value: 87 }, { label: 'Q1-24', value: 91 }, { label: 'Q2-24', value: 94 },
]

const NATIONAL_STATS = [
  { label: 'Total Consents', value: '1.2M', numValue: 1200000, icon: '📋' },
  { label: 'Active Sectors', value: '19', numValue: 19, icon: '🏢' },
  { label: 'Rights Requests', value: '8,423', numValue: 8423, icon: '✋' },
  { label: 'Grievances', value: '342', numValue: 342, icon: '📝' },
  { label: 'Breach Incidents', value: '7', numValue: 7, icon: '🛡️' },
  { label: 'Voice Consents', value: '42.3K', numValue: 42300, icon: '🎤' },
  { label: 'Languages', value: '23', numValue: 23, icon: '🌐' },
  { label: 'Audit Chain', value: '100%', numValue: 100, icon: '🔗' },
]

export default function RegulatorDashboard() {
  const avgScore = Math.round(SECTOR_COMPLIANCE.reduce((s, c) => s + c.score, 0) / SECTOR_COMPLIANCE.length)
  const totalConsents = SECTOR_COMPLIANCE.reduce((a, s) => a + s.consents, 0)
  const totalGrievances = SECTOR_COMPLIANCE.reduce((a, s) => a + s.grievances, 0)
  const totalBreaches = SECTOR_COMPLIANCE.reduce((a, s) => a + s.breaches, 0)

  return (
    <div>
      <div className="page-header">
        <h1>DPDP Board — Regulator Dashboard</h1>
        <p>National-level compliance monitoring, sector benchmarking, and enforcement overview</p>
      </div>

      {/* National Stats Grid */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: 12, marginBottom: 24 }}>
        {NATIONAL_STATS.map((s, i) => (
          <div key={i} className="glass-card animate-in" style={{ padding: 16, textAlign: 'center' }}>
            <div style={{ fontSize: 24, marginBottom: 4 }}>{s.icon}</div>
            <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>{s.label}</div>
            <div style={{ fontFamily: 'Outfit', fontSize: 20, fontWeight: 700, margin: '4px 0' }}>{s.value}</div>
            <SparkLine data={Array.from({length: 6}, () => Math.random() * s.numValue * 0.3 + s.numValue * 0.7)} width={60} height={16} color="#3b82f6" />
          </div>
        ))}
      </div>

      {/* Charts Row: Gauge + Compliance Trend + Sector Pie */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.5fr 1fr', gap: 16, marginBottom: 24 }}>
        <div className="card animate-in" style={{ padding: 20, textAlign: 'center' }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 8 }}>🏛️ National DPDP Score</div>
          <GaugeChart value={avgScore} max={100} size={180} label="All Sectors Avg" />
        </div>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>📈 Compliance Trend (Quarterly)</div>
          <AreaChart data={QUARTERLY_TREND} width={400} height={140} color="#10b981" />
        </div>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>📊 Consent by Sector</div>
          <DonutChart
            data={SECTOR_COMPLIANCE.slice(0, 6).map((s, i) => ({
              label: s.sector, value: s.consents,
              color: ['#3b82f6', '#10b981', '#8b5cf6', '#f59e0b', '#06b6d4', '#ec4899'][i]
            }))}
            size={130} thickness={20} centerValue={`${(totalConsents / 1000).toFixed(0)}K`} centerLabel="Total"
          />
        </div>
      </div>

      {/* Sector Scores Bar Chart */}
      <div className="card animate-in" style={{ marginBottom: 24, padding: 20 }}>
        <div style={{ fontSize: 14, fontWeight: 600, marginBottom: 16 }}>📊 Sector Compliance Scores</div>
        <BarChart
          data={SECTOR_COMPLIANCE.map(s => ({
            label: s.sector.substring(0, 5), value: s.score,
            color: s.score >= 95 ? '#10b981' : s.score >= 90 ? '#f59e0b' : '#ef4444'
          }))}
          height={180}
        />
      </div>

      {/* Grievances & Breaches Pie Charts */}
      <div className="grid-2" style={{ marginBottom: 24 }}>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>📋 Grievances by Sector</div>
          <BarChart
            data={SECTOR_COMPLIANCE.map(s => ({
              label: s.sector.substring(0, 5), value: s.grievances,
              color: s.grievances > 5 ? '#ef4444' : s.grievances > 2 ? '#f59e0b' : '#10b981'
            }))}
            height={140} horizontal
          />
        </div>
        <div className="card animate-in" style={{ padding: 20 }}>
          <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>🛡️ Breach Status</div>
          <PieChart data={[
            { label: 'No Breach', value: SECTOR_COMPLIANCE.filter(s => s.breaches === 0).length, color: '#10b981' },
            { label: 'Active Breach', value: SECTOR_COMPLIANCE.filter(s => s.breaches > 0).length, color: '#ef4444' },
          ]} size={130} innerRadius={30} />
        </div>
      </div>

      {/* Sector Table */}
      <div className="card animate-in">
        <div className="card-header">
          <div className="card-title">Sector-wise Compliance Benchmarking</div>
          <button className="btn btn-sm btn-primary"><FileText size={14} /> Export to Board</button>
        </div>
        <div className="card-body" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>Sector</th><th>Score</th><th>Consents</th><th>Grievances</th><th>Breaches</th><th>Cross-Border</th><th>Trend</th><th>Status</th>
              </tr>
            </thead>
            <tbody>
              {SECTOR_COMPLIANCE.map(s => (
                <tr key={s.sector}>
                  <td style={{ fontWeight: 600 }}>{s.sector}</td>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                      <ProgressRing value={s.score} size={32} strokeWidth={3} color={s.score >= 95 ? '#10b981' : s.score >= 90 ? '#f59e0b' : '#ef4444'} label={`${s.score}`} />
                    </div>
                  </td>
                  <td>{s.consents.toLocaleString()}</td>
                  <td><span className={`badge ${s.grievances > 5 ? 'badge-red' : s.grievances > 2 ? 'badge-yellow' : 'badge-green'}`}>{s.grievances}</span></td>
                  <td><span className={`badge ${s.breaches > 0 ? 'badge-red' : 'badge-green'}`}>{s.breaches}</span></td>
                  <td>{s.crossBorder}</td>
                  <td><SparkLine data={[s.score-8, s.score-5, s.score-3, s.score-1, s.score]} width={50} height={16} color={s.score >= 95 ? '#10b981' : '#f59e0b'} /></td>
                  <td>
                    {s.score >= 95
                      ? <span className="badge badge-green"><CheckCircle2 size={10} /> Compliant</span>
                      : s.score >= 90
                        ? <span className="badge badge-yellow"><AlertTriangle size={10} /> Attention</span>
                        : <span className="badge badge-red"><AlertTriangle size={10} /> At Risk</span>
                    }
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
