import React, { useState, useEffect } from 'react'
import { Wallet, Bell, Shield, CheckCircle2, Eye, Activity } from 'lucide-react'

export default function ConsentWallet() {
  const [wallets, setWallets] = useState([])
  const [notifications, setNotifications] = useState([])
  const [stats, setStats] = useState({})
  const [notifStats, setNotifStats] = useState({})

  useEffect(() => {
    fetch('/api/v1/wallet').then(r=>r.json()).then(setWallets).catch(()=>{})
    fetch('/api/v1/wallet/stats').then(r=>r.json()).then(setStats).catch(()=>{})
    fetch('/api/v1/notifications').then(r=>r.json()).then(setNotifications).catch(()=>{})
    fetch('/api/v1/notifications/stats').then(r=>r.json()).then(setNotifStats).catch(()=>{})
  }, [])

  const severityColor = (s) => s === 'CRITICAL' ? '#ef4444' : s === 'WARNING' ? '#f59e0b' : s === 'INFO' ? '#3b82f6' : '#10b981'

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #06b6d4, #0891b2)', borderRadius: 12, padding: 12 }}>
          <Wallet size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>Consent Wallet</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>Data Principal's central consent store & notification center</p>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Total Wallets', value: stats.totalWallets || 0, icon: <Wallet size={18}/>, color: '#06b6d4' },
          { label: 'Consents Managed', value: stats.totalConsentsManaged || 0, icon: <Shield size={18}/>, color: '#3b82f6' },
          { label: 'Notifications', value: notifStats.total || 0, icon: <Bell size={18}/>, color: '#f59e0b' },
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
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>👛 Wallets</h3>
          {wallets.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 32, color: 'var(--text-muted)' }}>
              <Wallet size={32} style={{ marginBottom: 8, opacity: 0.5 }}/>
              <p>No wallets created yet. Create a wallet via the API.</p>
            </div>
          ) : (
            wallets.map((w, i) => (
              <div key={i} style={{ padding: 12, borderRadius: 8, background: 'var(--bg-secondary)', border: '1px solid var(--border)', marginBottom: 8 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <div style={{ fontSize: 13, fontWeight: 600 }}>{w.principalName || w.walletId}</div>
                  <span style={{ fontSize: 10, color: '#06b6d4' }}>{w.walletId}</span>
                </div>
                <div style={{ display: 'flex', gap: 16, marginTop: 8, fontSize: 11, color: 'var(--text-muted)' }}>
                  <span>Total: {w.totalConsents}</span>
                  <span>Active: {w.activeConsents}</span>
                  <span style={{ color: '#ef4444' }}>Revoked: {w.revokedCount}</span>
                </div>
              </div>
            ))
          )}
        </div>

        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>🔔 Notifications</h3>
          {notifications.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 32, color: 'var(--text-muted)' }}>
              <Bell size={32} style={{ marginBottom: 8, opacity: 0.5 }}/>
              <p>No notifications. Consent events will generate alerts.</p>
            </div>
          ) : (
            notifications.slice(0, 15).map((n, i) => (
              <div key={i} style={{ padding: 10, borderRadius: 8, background: 'var(--bg-secondary)', border: '1px solid var(--border)',
                borderLeft: `3px solid ${severityColor(n.severity)}`, marginBottom: 8 }}>
                <div style={{ fontSize: 12, fontWeight: 600 }}>{n.title}</div>
                <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>{n.message}</div>
                <div style={{ display: 'flex', gap: 8, marginTop: 4, fontSize: 10, color: 'var(--text-muted)' }}>
                  <span style={{ color: severityColor(n.severity) }}>{n.severity}</span>
                  <span>{n.eventType}</span>
                  <span>{n.readStatus ? '✓ Read' : '● Unread'}</span>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
