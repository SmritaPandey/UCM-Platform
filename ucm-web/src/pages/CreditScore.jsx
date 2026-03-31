import React, { useState, useEffect } from 'react'
import { Award, TrendingUp, Shield, AlertTriangle, BarChart3, Star } from 'lucide-react'
import { GaugeChart, DonutChart, BarChart, AnimatedCounter, PieChart, SparkLine } from '../components/Charts'

const DEMO_SCORES = [
  { org: 'HDFC Bank', sector: 'BFSI', score: 92, risk: 'LOW', trust: 'PLATINUM', cert: 'Level 5' },
  { org: 'Apollo Hospitals', sector: 'HEALTHCARE', score: 87, risk: 'LOW', trust: 'GOLD', cert: 'Level 4' },
  { org: 'Flipkart', sector: 'ECOMMERCE', score: 74, risk: 'MEDIUM', trust: 'GOLD', cert: 'Level 3' },
  { org: 'Jio Telecom', sector: 'TELECOM', score: 81, risk: 'LOW', trust: 'GOLD', cert: 'Level 4' },
  { org: 'ICICI Prudential', sector: 'INSURANCE', score: 68, risk: 'MEDIUM', trust: 'STANDARD', cert: 'Level 2' },
  { org: 'Paytm', sector: 'FINTECH', score: 55, risk: 'MEDIUM', trust: 'STANDARD', cert: 'Level 2' },
  { org: 'BharatPe', sector: 'PAYMENTS', score: 42, risk: 'HIGH', trust: 'AT_RISK', cert: 'Level 1' },
  { org: 'Govt Portal', sector: 'GOVERNMENT', score: 95, risk: 'LOW', trust: 'PLATINUM', cert: 'Level 5' },
]

export default function CreditScore() {
  const avgScore = Math.round(DEMO_SCORES.reduce((a, s) => a + s.score, 0) / DEMO_SCORES.length)
  const riskColor = (l) => l === 'LOW' ? '#10b981' : l === 'MEDIUM' ? '#f59e0b' : '#ef4444'
  const trustColor = (t) => t === 'PLATINUM' ? '#8b5cf6' : t === 'GOLD' ? '#f59e0b' : t === 'STANDARD' ? '#3b82f6' : '#ef4444'
  const riskCounts = { LOW: DEMO_SCORES.filter(s => s.risk === 'LOW').length, MEDIUM: DEMO_SCORES.filter(s => s.risk === 'MEDIUM').length, HIGH: DEMO_SCORES.filter(s => s.risk === 'HIGH').length }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #f59e0b, #f97316)', borderRadius: 12, padding: 12 }}>
          <Award size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>Consent Credit Score</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>Organization compliance trust index (0–100) with DPDP certification</p>
        </div>
      </div>

      {/* Top Row: Gauge + Risk Donut + Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 16, marginBottom: 24 }}>
        <div className="card" style={{ padding: 20, textAlign: 'center' }}>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 8 }}>Average Credit Score</div>
          <GaugeChart value={avgScore} max={100} size={180} label="National Average" />
        </div>
        <div className="card" style={{ padding: 20, display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 12 }}>Risk Distribution</div>
          <DonutChart
            data={[
              { label: 'Low Risk', value: riskCounts.LOW, color: '#10b981' },
              { label: 'Medium Risk', value: riskCounts.MEDIUM, color: '#f59e0b' },
              { label: 'High Risk', value: riskCounts.HIGH, color: '#ef4444' },
            ]}
            size={140} thickness={22} centerValue={DEMO_SCORES.length.toString()} centerLabel="Total"
          />
          <div style={{ display: 'flex', gap: 16, marginTop: 12 }}>
            {Object.entries(riskCounts).map(([k, v]) => (
              <div key={k} style={{ textAlign: 'center' }}>
                <div style={{ fontSize: 18, fontWeight: 700, color: riskColor(k) }}>{v}</div>
                <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{k}</div>
              </div>
            ))}
          </div>
        </div>
        <div className="card" style={{ padding: 20 }}>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 12 }}>Trust Index Breakdown</div>
          <PieChart
            data={[
              { label: 'Platinum', value: DEMO_SCORES.filter(s => s.trust === 'PLATINUM').length, color: '#8b5cf6' },
              { label: 'Gold', value: DEMO_SCORES.filter(s => s.trust === 'GOLD').length, color: '#f59e0b' },
              { label: 'Standard', value: DEMO_SCORES.filter(s => s.trust === 'STANDARD').length, color: '#3b82f6' },
              { label: 'At Risk', value: DEMO_SCORES.filter(s => s.trust === 'AT_RISK').length, color: '#ef4444' },
            ]}
            size={140} innerRadius={30}
          />
        </div>
      </div>

      {/* Score Bar Chart */}
      <div className="card" style={{ padding: 20, marginBottom: 24 }}>
        <div style={{ fontSize: 14, fontWeight: 600, marginBottom: 16 }}>📊 Organization Scores Comparison</div>
        <BarChart
          data={DEMO_SCORES.map(s => ({ label: s.org.split(' ')[0], value: s.score, color: riskColor(s.risk) }))}
          height={200} showValues
        />
      </div>

      {/* Score Table */}
      <div className="card" style={{ padding: 16 }}>
        <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>📋 Organization Scores</h3>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 12 }}>
          <thead>
            <tr style={{ borderBottom: '1px solid var(--border)', textAlign: 'left' }}>
              <th style={{ padding: '8px 12px' }}>Organization</th>
              <th style={{ padding: '8px 12px' }}>Sector</th>
              <th style={{ padding: '8px 12px' }}>Score</th>
              <th style={{ padding: '8px 12px' }}>Risk</th>
              <th style={{ padding: '8px 12px' }}>Trust</th>
              <th style={{ padding: '8px 12px' }}>Trend</th>
            </tr>
          </thead>
          <tbody>
            {DEMO_SCORES.map((s, i) => (
              <tr key={i} style={{ borderBottom: '1px solid var(--border)' }}>
                <td style={{ padding: '8px 12px', fontWeight: 600 }}>{s.org}</td>
                <td style={{ padding: '8px 12px' }}>{s.sector}</td>
                <td style={{ padding: '8px 12px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <span style={{ fontSize: 16, fontWeight: 700, color: riskColor(s.risk) }}>{s.score}</span>
                    <div style={{ flex: 1, height: 6, borderRadius: 3, background: 'var(--bg-primary)' }}>
                      <div style={{ width: `${s.score}%`, height: '100%', borderRadius: 3, background: riskColor(s.risk), transition: 'width 1s' }} />
                    </div>
                  </div>
                </td>
                <td style={{ padding: '8px 12px' }}>
                  <span style={{ padding: '2px 8px', borderRadius: 4, fontSize: 10, fontWeight: 700, background: `${riskColor(s.risk)}15`, color: riskColor(s.risk) }}>{s.risk}</span>
                </td>
                <td style={{ padding: '8px 12px' }}>
                  <span style={{ padding: '2px 8px', borderRadius: 4, fontSize: 10, fontWeight: 700, background: `${trustColor(s.trust)}15`, color: trustColor(s.trust) }}>{s.trust}</span>
                </td>
                <td style={{ padding: '8px 12px' }}>
                  <SparkLine data={[s.score - 15, s.score - 8, s.score - 12, s.score - 3, s.score - 6, s.score].map(v => Math.max(0, v))} width={60} height={20} color={riskColor(s.risk)} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
