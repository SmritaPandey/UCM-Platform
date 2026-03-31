import React, { useState, useEffect } from 'react'
import { Brain, AlertTriangle, CheckCircle2, Eye, BarChart3, Shield } from 'lucide-react'

export default function AIGovernance() {
  const [models, setModels] = useState([])
  const [stats, setStats] = useState({})

  useEffect(() => {
    fetch('/api/v1/ai-governance/models').then(r=>r.json()).then(setModels).catch(()=>{})
    fetch('/api/v1/ai-governance/stats').then(r=>r.json()).then(setStats).catch(()=>{})
  }, [])

  const riskColor = (l) => l === 'LOW' ? '#10b981' : l === 'MEDIUM' ? '#f59e0b' : '#ef4444'

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #ec4899, #be185d)', borderRadius: 12, padding: 12 }}>
          <Brain size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>AI Governance Engine</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>Model registry, decision audit, bias detection, explainability (XAI)</p>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Registered Models', value: stats.totalModels || 0, icon: <Brain size={18}/>, color: '#ec4899' },
          { label: 'Total Decisions', value: stats.totalDecisions || 0, icon: <BarChart3 size={18}/>, color: '#3b82f6' },
          { label: 'Bias Reports', value: stats.totalBiasReports || 0, icon: <AlertTriangle size={18}/>, color: '#f59e0b' },
          { label: 'High-Risk Models', value: stats.highRiskModels || 0, icon: <Shield size={18}/>, color: '#ef4444' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ padding: 16 }}>
            <div style={{ fontSize: 11, color: 'var(--text-muted)', marginBottom: 4 }}>{s.label}</div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div style={{ fontSize: 22, fontWeight: 700, color: s.color }}>{s.value}</div>
              {React.cloneElement(s.icon, { color: s.color })}
            </div>
          </div>
        ))}
      </div>

      <div className="card" style={{ padding: 16 }}>
        <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>🤖 Model Registry</h3>
        {models.length === 0 ? (
          <div style={{ textAlign: 'center', padding: 32, color: 'var(--text-muted)' }}>
            <Brain size={32} style={{ marginBottom: 8, opacity: 0.5 }}/>
            <p>No AI models registered. Use the API to register models for governance tracking.</p>
          </div>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 12 }}>
            <thead>
              <tr style={{ borderBottom: '1px solid var(--border)', textAlign: 'left' }}>
                <th style={{ padding: '8px 12px' }}>Model</th>
                <th style={{ padding: '8px 12px' }}>Type</th>
                <th style={{ padding: '8px 12px' }}>Version</th>
                <th style={{ padding: '8px 12px' }}>Risk</th>
                <th style={{ padding: '8px 12px' }}>Accuracy</th>
                <th style={{ padding: '8px 12px' }}>Fairness</th>
                <th style={{ padding: '8px 12px' }}>Status</th>
              </tr>
            </thead>
            <tbody>
              {models.map((m, i) => (
                <tr key={i} style={{ borderBottom: '1px solid var(--border)' }}>
                  <td style={{ padding: '8px 12px', fontWeight: 600 }}>{m.modelName}</td>
                  <td style={{ padding: '8px 12px' }}>{m.modelType || '–'}</td>
                  <td style={{ padding: '8px 12px' }}>{m.modelVersion || '1.0'}</td>
                  <td style={{ padding: '8px 12px' }}>
                    <span style={{ padding: '2px 8px', borderRadius: 4, fontSize: 10, fontWeight: 700,
                      background: `${riskColor(m.riskLevel)}15`, color: riskColor(m.riskLevel) }}>{m.riskLevel}</span>
                  </td>
                  <td style={{ padding: '8px 12px' }}>{m.accuracy ? `${(m.accuracy * 100).toFixed(1)}%` : '–'}</td>
                  <td style={{ padding: '8px 12px' }}>{m.fairnessScore ? m.fairnessScore.toFixed(2) : '–'}</td>
                  <td style={{ padding: '8px 12px' }}>
                    <span style={{ padding: '2px 8px', borderRadius: 4, fontSize: 10, fontWeight: 700,
                      background: '#10b98115', color: '#10b981' }}>{m.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
