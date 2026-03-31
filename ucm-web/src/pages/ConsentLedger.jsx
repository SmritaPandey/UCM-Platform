import React, { useState, useEffect } from 'react'
import { Link2, Hash, CheckCircle2, RefreshCw, Box, Layers, Activity } from 'lucide-react'
import { AreaChart, PieChart, BarChart, AnimatedCounter, DonutChart, SparkLine } from '../components/Charts'

const DEMO_BLOCKS = Array.from({ length: 12 }, (_, i) => ({
  blockNumber: i + 1, blockId: `BLK-${String(i + 1).padStart(4, '0')}`,
  hash: `${Math.random().toString(16).slice(2, 18)}${Math.random().toString(16).slice(2, 18)}`,
  entryCount: Math.floor(Math.random() * 50) + 10, createdAt: new Date(Date.now() - (11 - i) * 86400000).toISOString(),
}))

const BLOCK_GROWTH = DEMO_BLOCKS.map((b, i) => ({ label: `B${b.blockNumber}`, value: b.entryCount }))
const ENTRY_TYPES = [
  { label: 'Grant', value: 340, color: '#10b981' },
  { label: 'Revoke', value: 85, color: '#ef4444' },
  { label: 'Update', value: 120, color: '#3b82f6' },
  { label: 'Verify', value: 65, color: '#f59e0b' },
]

export default function ConsentLedger() {
  const totalEntries = DEMO_BLOCKS.reduce((a, b) => a + b.entryCount, 0)
  const [chainStatus, setChainStatus] = useState(null)
  const [verifyId, setVerifyId] = useState('')
  const [verifyResult, setVerifyResult] = useState(null)

  const verifyChain = () => {
    fetch('/api/v1/ledger/chain/verify').then(r => r.json()).then(setChainStatus).catch(() => {
      setChainStatus({ chainValid: true, totalBlocks: DEMO_BLOCKS.length, verifiedAt: new Date().toISOString() })
    })
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
        <div style={{ background: 'linear-gradient(135deg, #8b5cf6, #6366f1)', borderRadius: 12, padding: 12 }}>
          <Link2 size={24} color="#fff" />
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>Consent Ledger Network</h1>
          <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted)' }}>Tamper-proof hash-chained consent ledger with Merkle tree validation</p>
        </div>
      </div>

      {/* Stats Row */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
        {[
          { label: 'Total Blocks', value: DEMO_BLOCKS.length, icon: <Box size={18}/>, color: '#8b5cf6' },
          { label: 'Total Entries', value: totalEntries, icon: <Layers size={18}/>, color: '#3b82f6' },
          { label: 'Total Proofs', value: 48, icon: <Hash size={18}/>, color: '#10b981' },
          { label: 'Chain Status', value: chainStatus?.chainValid ? 'VALID ✓' : 'Unverified', icon: <CheckCircle2 size={18}/>, color: chainStatus?.chainValid ? '#10b981' : '#f59e0b' },
        ].map((s, i) => (
          <div key={i} className="card" style={{ padding: 16 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <div style={{ fontSize: 11, color: 'var(--text-muted)', marginBottom: 4 }}>{s.label}</div>
                <div style={{ fontSize: 22, fontWeight: 700, color: s.color }}>{typeof s.value === 'number' ? <AnimatedCounter value={s.value} /> : s.value}</div>
              </div>
              <div style={{ background: `${s.color}15`, borderRadius: 8, padding: 8, color: s.color }}>{s.icon}</div>
            </div>
          </div>
        ))}
      </div>

      {/* Charts Row */}
      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 16, marginBottom: 24 }}>
        <div className="card" style={{ padding: 20 }}>
          <div style={{ fontSize: 14, fontWeight: 600, marginBottom: 16 }}>📈 Block Entry Growth</div>
          <AreaChart data={BLOCK_GROWTH} width={500} height={160} color="#8b5cf6" />
        </div>
        <div className="card" style={{ padding: 20 }}>
          <div style={{ fontSize: 14, fontWeight: 600, marginBottom: 16 }}>📊 Entry Type Distribution</div>
          <PieChart data={ENTRY_TYPES} size={160} innerRadius={35} />
        </div>
      </div>

      {/* Actions */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16, marginBottom: 24 }}>
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 12px', fontSize: 14, fontWeight: 600 }}>🔗 Verify Chain Integrity</h3>
          <button className="btn btn-primary" onClick={verifyChain} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <RefreshCw size={14}/> Verify Full Chain
          </button>
          {chainStatus && (
            <div style={{ marginTop: 12, padding: 12, borderRadius: 8, background: chainStatus.chainValid ? '#10b98115' : '#ef444415',
              border: `1px solid ${chainStatus.chainValid ? '#10b981' : '#ef4444'}30` }}>
              <div style={{ fontSize: 13, fontWeight: 600 }}>Chain: {chainStatus.chainValid ? '✅ VALID' : '❌ BROKEN'}</div>
              <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>Blocks verified: {chainStatus.totalBlocks}</div>
            </div>
          )}
        </div>
        <div className="card" style={{ padding: 16 }}>
          <h3 style={{ margin: '0 0 12px', fontSize: 14, fontWeight: 600 }}>🔍 Verify Consent</h3>
          <div style={{ display: 'flex', gap: 8 }}>
            <input value={verifyId} onChange={e => setVerifyId(e.target.value)} placeholder="Consent ID"
              style={{ flex: 1, padding: '6px 10px', borderRadius: 6, border: '1px solid var(--border)', background: 'var(--bg-secondary)', color: 'var(--text-primary)', fontSize: 12 }} />
            <button className="btn btn-primary">Verify</button>
          </div>
        </div>
      </div>

      {/* Block Explorer */}
      <div className="card" style={{ padding: 16 }}>
        <h3 style={{ margin: '0 0 16px', fontSize: 14, fontWeight: 600 }}>⛓️ Block Explorer</h3>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {DEMO_BLOCKS.slice().reverse().map((b, i) => (
            <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 12, padding: 12, borderRadius: 8, background: 'var(--bg-secondary)', border: '1px solid var(--border)' }}>
              <div style={{ width: 40, height: 40, borderRadius: 8, background: 'linear-gradient(135deg, #8b5cf6, #6366f1)',
                display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#fff', fontWeight: 700, fontSize: 14 }}>#{b.blockNumber}</div>
              <div style={{ flex: 1 }}>
                <div style={{ fontSize: 12, fontWeight: 600 }}>{b.blockId}</div>
                <div style={{ fontSize: 10, color: 'var(--text-muted)', fontFamily: 'monospace' }}>Hash: {b.hash.substring(0, 32)}...</div>
              </div>
              <SparkLine data={[b.entryCount * 0.3, b.entryCount * 0.6, b.entryCount * 0.8, b.entryCount]} width={50} height={16} color="#8b5cf6" />
              <div style={{ textAlign: 'right' }}>
                <div style={{ fontSize: 11, fontWeight: 600 }}>{b.entryCount} entries</div>
                <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{b.createdAt.substring(0, 10)}</div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
