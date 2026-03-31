import React, { useState } from 'react'
import { Shield, CheckCircle2, AlertTriangle, Link, Hash } from 'lucide-react'

const DEMO_AUDIT = [
  { id: 'evt-001', entity: 'CONSENT', entityId: 'c-001', action: 'CREATED', actor: 'SYSTEM', time: '2024-03-15T10:00:00', hash: 'a3f2...9e1c' },
  { id: 'evt-002', entity: 'CONSENT', entityId: 'c-001', action: 'STATUS_CHANGE', actor: 'SYSTEM', time: '2024-03-15T10:00:05', hash: 'b7d1...4f2a', detail: 'DRAFT → NOTICE_PRESENTED' },
  { id: 'evt-003', entity: 'CONSENT', entityId: 'c-001', action: 'STATUS_CHANGE', actor: 'PRINCIPAL', time: '2024-03-15T10:02:30', hash: 'c1e3...8b5d', detail: 'NOTICE_PRESENTED → EXPLICIT_GRANTED' },
  { id: 'evt-004', entity: 'VOICE_CONSENT', entityId: 'vr-001', action: 'GRANT', actor: 'PRINCIPAL', time: '2024-03-14T14:30:00', hash: 'd5f4...2c7e', detail: 'Voice consent processed: GRANT' },
  { id: 'evt-005', entity: 'CONSENT', entityId: 'c-002', action: 'CREATED', actor: 'SYSTEM', time: '2024-03-14T14:29:00', hash: 'e8a2...1d9f' },
  { id: 'evt-006', entity: 'CONSENT', entityId: 'c-006', action: 'STATUS_CHANGE', actor: 'PRINCIPAL', time: '2024-03-12T09:15:00', hash: 'f2b3...5e4c', detail: 'EXPLICIT_GRANTED → REVOKED' },
  { id: 'evt-007', entity: 'CONSENT', entityId: 'c-003', action: 'CREATED', actor: 'SYSTEM', time: '2024-03-14T11:00:00', hash: 'g7c1...3a8b' },
  { id: 'evt-008', entity: 'CONSENT', entityId: 'c-003', action: 'STATUS_CHANGE', actor: 'SYSTEM', time: '2024-03-14T11:00:05', hash: 'h4d2...6f1e', detail: 'DRAFT → PARTIAL_GRANTED' },
]

export default function AuditTrail() {
  const [chainValid] = useState(true)

  return (
    <div>
      <div className="page-header">
        <h1>Audit Trail</h1>
        <p>Immutable, hash-chained audit log — tamper-evident compliance record</p>
      </div>

      {/* Chain Integrity Status */}
      <div className={`glass-card animate-in`} style={{
        marginBottom: 24,
        borderColor: chainValid ? 'rgba(34, 197, 94, 0.3)' : 'rgba(239, 68, 68, 0.3)',
        display: 'flex', alignItems: 'center', gap: 16
      }}>
        {chainValid ? <CheckCircle2 size={24} style={{ color: 'var(--success-400)' }} />
                     : <AlertTriangle size={24} style={{ color: 'var(--danger-400)' }} />}
        <div>
          <div style={{ fontWeight: 700, fontSize: 15, color: chainValid ? 'var(--success-400)' : 'var(--danger-400)' }}>
            {chainValid ? 'Audit Chain Integrity Verified' : 'Audit Chain Compromised!'}
          </div>
          <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
            {chainValid ? 'All entries verified — no tampering detected. SHA-256 hash chain intact.' : 'WARNING: Hash mismatch detected! Chain may have been tampered with.'}
          </div>
        </div>
        <button className="btn btn-sm btn-secondary" style={{ marginLeft: 'auto' }}>
          <Shield size={14} /> Verify Chain
        </button>
      </div>

      {/* Audit Log */}
      <div className="table-wrapper animate-in">
        <table>
          <thead>
            <tr>
              <th>Event ID</th>
              <th>Entity</th>
              <th>Entity ID</th>
              <th>Action</th>
              <th>Details</th>
              <th>Actor</th>
              <th>Timestamp</th>
              <th>Hash</th>
            </tr>
          </thead>
          <tbody>
            {DEMO_AUDIT.map((entry, i) => (
              <tr key={entry.id}>
                <td><code style={{ fontSize: 10, color: 'var(--accent-400)' }}>{entry.id}</code></td>
                <td><span className="tag">{entry.entity}</span></td>
                <td><code style={{ fontSize: 10 }}>{entry.entityId}</code></td>
                <td>
                  <span className={`badge ${
                    entry.action === 'CREATED' ? 'badge-blue' :
                    entry.action === 'GRANT' ? 'badge-green' :
                    entry.action.includes('REVOKE') ? 'badge-red' : 'badge-purple'
                  }`}>{entry.action}</span>
                </td>
                <td style={{ fontSize: 12, color: 'var(--text-muted)' }}>{entry.detail || '—'}</td>
                <td><span className="badge badge-gray">{entry.actor}</span></td>
                <td style={{ fontSize: 11 }}>{new Date(entry.time).toLocaleString()}</td>
                <td>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                    <Hash size={10} style={{ color: 'var(--text-muted)' }} />
                    <code style={{ fontSize: 10, color: 'var(--success-400)' }}>{entry.hash}</code>
                    {i > 0 && <Link size={10} style={{ color: 'var(--primary-400)' }} title="Linked to previous" />}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
