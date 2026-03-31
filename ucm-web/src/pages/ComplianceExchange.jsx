import React, { useState, useEffect } from 'react'
import { ArrowLeftRight, Building2, CheckCircle2, Clock, Activity, Zap } from 'lucide-react'

export default function ComplianceExchange() {
  const [transactions, setTransactions] = useState([])
  const [orgs, setOrgs] = useState([])
  const [stats, setStats] = useState({})

  useEffect(() => {
    fetch('/api/v1/ndce/transactions').then(r=>r.json()).then(setTransactions).catch(()=>{})
    fetch('/api/v1/ndce/organizations').then(r=>r.json()).then(setOrgs).catch(()=>{})
    fetch('/api/v1/ndce/stats').then(r=>r.json()).then(setStats).catch(()=>{})
  }, [])

  const statusColor = (s) => s === 'COMPLETED' || s === 'VERIFIED' ? '#10b981' : s === 'SHARED' ? '#3b82f6' : s === 'PROPAGATED' ? '#8b5cf6' : '#f59e0b'

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #3b82f6, #2563eb)', borderRadius: 12, padding: 12 }}>
          <ArrowLeftRight size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>National DPDP Compliance Exchange</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>UPI-like consent exchange for inter-fiduciary validation</p>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Total Transactions', value: stats.totalTransactions || 0, icon: <Activity size={18}/>, color: '#3b82f6' },
          { label: 'Active Organizations', value: stats.activeOrganizations || 0, icon: <Building2 size={18}/>, color: '#10b981' },
          { label: 'Pending', value: stats.pendingTransactions || 0, icon: <Clock size={18}/>, color: '#f59e0b' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ padding: 16 }}>
            <div style={{ fontSize: 11, color: 'var(--text-muted)', marginBottom: 4 }}>{s.label}</div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div style={{ fontSize: 24, fontWeight: 700, color: s.color }}>{s.value}</div>
              {React.cloneElement(s.icon, { color: s.color })}
            </div>
          </div>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 16 }}>
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>📡 Transaction Log</h3>
          {transactions.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 32, color: 'var(--text-muted)' }}>
              <Zap size={32} style={{ marginBottom: 8, opacity: 0.5 }}/>
              <p>No transactions yet. Exchange operations will appear here.</p>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {transactions.slice(0, 20).map((tx, i) => (
                <div key={i} style={{ padding: 10, borderRadius: 8, background: 'var(--bg-secondary)', border: '1px solid var(--border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <div style={{ fontSize: 12, fontWeight: 600 }}>{tx.transactionId}</div>
                    <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{tx.sourceOrgId} → {tx.targetOrgId}</div>
                  </div>
                  <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                    <span style={{ padding: '2px 8px', borderRadius: 4, fontSize: 10, fontWeight: 700,
                      background: `${statusColor(tx.status)}15`, color: statusColor(tx.status) }}>{tx.transactionType}</span>
                    <span style={{ fontSize: 10, color: 'var(--text-muted)' }}>{tx.latencyMs}ms</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>🏢 Trust Registry</h3>
          {orgs.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 24, color: 'var(--text-muted)', fontSize: 12 }}>No registered organizations</div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {orgs.map((o, i) => (
                <div key={i} style={{ padding: 10, borderRadius: 8, background: 'var(--bg-secondary)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: 12, fontWeight: 600 }}>{o.orgName}</div>
                  <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{o.orgId} • {o.trustLevel}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
