import React, { useState, useEffect } from 'react'
import { Lock, Eye, Shuffle, Binary, Cpu, Shield } from 'lucide-react'

export default function PrivacyTech() {
  const [stats, setStats] = useState({})
  const [dpResult, setDpResult] = useState(null)
  const [flResult, setFlResult] = useState(null)
  const [dpValue, setDpValue] = useState('1000')
  const [dpEpsilon, setDpEpsilon] = useState('1.0')

  useEffect(() => {
    fetch('/api/v1/pet/stats').then(r=>r.json()).then(setStats).catch(()=>{})
  }, [])

  const runDP = () => {
    fetch('/api/v1/pet/dp/laplace', { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ value: parseFloat(dpValue), epsilon: parseFloat(dpEpsilon), sensitivity: 1.0 })
    }).then(r=>r.json()).then(setDpResult)
  }

  const runFL = () => {
    fetch('/api/v1/pet/fl/round', { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ participants: 5, datasetId: 'consent-analytics', purpose: 'compliance' })
    }).then(r=>r.json()).then(setFlResult)
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #10b981, #059669)', borderRadius: 12, padding: 12 }}>
          <Lock size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>Privacy Enhancing Technology</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>Differential Privacy, Federated Learning, Zero-Knowledge Proofs</p>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Total Operations', value: stats.totalOperations || 0, icon: <Cpu size={18}/>, color: '#10b981' },
          { label: 'DP Operations', value: stats.dpOperations || 0, icon: <Shuffle size={18}/>, color: '#3b82f6' },
          { label: 'Privacy Level', value: 'FIPS-140', icon: <Shield size={18}/>, color: '#8b5cf6' },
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

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
        {/* Differential Privacy */}
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 12px', fontSize: 14, fontWeight: 600, display: 'flex', alignItems: 'center', gap: 8 }}>
            <Shuffle size={16} color="#3b82f6"/> Differential Privacy
          </h3>
          <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
            <input value={dpValue} onChange={e => setDpValue(e.target.value)} placeholder="Value"
              style={{ flex: 1, padding: '6px 10px', borderRadius: 6, border: '1px solid var(--border)', background: 'var(--bg-secondary)', color: 'var(--text-primary)', fontSize: 12 }} />
            <input value={dpEpsilon} onChange={e => setDpEpsilon(e.target.value)} placeholder="Epsilon"
              style={{ width: 80, padding: '6px 10px', borderRadius: 6, border: '1px solid var(--border)', background: 'var(--bg-secondary)', color: 'var(--text-primary)', fontSize: 12 }} />
            <button className="btn btn-primary" onClick={runDP}>Apply Noise</button>
          </div>
          {dpResult && (
            <div style={{ padding: 12, borderRadius: 8, background: '#10b98115', border: '1px solid #10b98130' }}>
              <div style={{ fontSize: 12 }}>Original: <b>{dpResult.originalValue}</b></div>
              <div style={{ fontSize: 12 }}>Noisy: <b>{dpResult.noisyValue}</b></div>
              <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>ε={dpResult.epsilon} • {dpResult.mechanism} • {dpResult.privacyGuarantee || 'Active'}</div>
            </div>
          )}
        </div>

        {/* Federated Learning */}
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 12px', fontSize: 14, fontWeight: 600, display: 'flex', alignItems: 'center', gap: 8 }}>
            <Binary size={16} color="#8b5cf6"/> Federated Learning
          </h3>
          <button className="btn btn-primary" onClick={runFL} style={{ marginBottom: 12 }}>Run FL Round (5 participants)</button>
          {flResult && (
            <div style={{ padding: 12, borderRadius: 8, background: '#8b5cf615', border: '1px solid #8b5cf630' }}>
              <div style={{ fontSize: 12 }}>Participants: <b>{flResult.participants}</b></div>
              <div style={{ fontSize: 12 }}>Avg Loss: <b>{flResult.averageLoss}</b></div>
              <div style={{ fontSize: 12 }}>Avg Accuracy: <b>{(flResult.averageAccuracy * 100).toFixed(1)}%</b></div>
              <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>Data exposed: {String(flResult.dataExposed)} • Privacy: {String(flResult.privacyPreserved)}</div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
