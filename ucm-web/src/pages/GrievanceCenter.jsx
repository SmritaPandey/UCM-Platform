import React, { useState } from 'react'
import { MessageSquare, AlertTriangle, CheckCircle2, ArrowUpRight, Clock, Search, Bot } from 'lucide-react'

const DEMO_GRIEVANCES = [
  { id: 'GRV-a1b2', principal: 'Rahul Kumar', category: 'CONSENT_VIOLATION', desc: 'Consent taken without clear notice for marketing data', aiClass: 'CONSENT_VIOLATION', aiConf: 0.92, priority: 'HIGH', status: 'OPEN', date: '2024-03-15' },
  { id: 'GRV-c3d4', principal: 'Priya Sharma', category: 'DATA_BREACH', desc: 'Personal health records exposed on public server', aiClass: 'DATA_BREACH', aiConf: 0.95, priority: 'CRITICAL', status: 'ESCALATED_DPO', date: '2024-03-14' },
  { id: 'GRV-e5f6', principal: 'Amit Das', category: 'DARK_PATTERN', desc: 'Pre-checked consent boxes, misleading UI for opt-out', aiClass: 'DARK_PATTERN', aiConf: 0.88, priority: 'HIGH', status: 'INVESTIGATING', date: '2024-03-14' },
  { id: 'GRV-g7h8', principal: 'Lakshmi S', category: 'DENIAL_OF_RIGHTS', desc: 'Data erasure request denied without valid reason', aiClass: 'DENIAL_OF_RIGHTS', aiConf: 0.80, priority: 'MEDIUM', status: 'ACKNOWLEDGED', date: '2024-03-13' },
  { id: 'GRV-i9j0', principal: 'Vikram Patel', category: 'UNAUTHORIZED_PROCESSING', desc: 'Financial data shared with third party without consent', aiClass: 'UNAUTHORIZED_PROCESSING', aiConf: 0.90, priority: 'HIGH', status: 'ESCALATED_REGULATOR', date: '2024-03-12' },
  { id: 'GRV-k1l2', principal: 'Anjali Mehta', category: 'OTHER', desc: 'Unable to change language preference in notification settings', aiClass: 'OTHER', aiConf: 0.65, priority: 'LOW', status: 'RESOLVED', date: '2024-03-11' },
]

const DEMO_RIGHTS = [
  { id: 'RR-m1n2', principal: 'Rahul Kumar', type: 'ACCESS', status: 'COMPLETED', sla: '2024-04-14', date: '2024-03-15' },
  { id: 'RR-o3p4', principal: 'Priya Sharma', type: 'ERASURE', status: 'IN_PROGRESS', sla: '2024-04-13', date: '2024-03-14' },
  { id: 'RR-q5r6', principal: 'Amit Das', type: 'CORRECTION', status: 'SUBMITTED', sla: '2024-04-13', date: '2024-03-14' },
  { id: 'RR-s7t8', principal: 'Lakshmi S', type: 'WITHDRAW_CONSENT', status: 'COMPLETED', sla: '2024-04-12', date: '2024-03-13' },
  { id: 'RR-u9v0', principal: 'Suresh Joshi', type: 'DATA_PORTABILITY', status: 'SUBMITTED', sla: '2024-04-11', date: '2024-03-12' },
]

const STATUS_COLOR = {
  OPEN: 'badge-yellow', ACKNOWLEDGED: 'badge-blue', INVESTIGATING: 'badge-purple',
  RESOLVED: 'badge-green', ESCALATED_DPO: 'badge-orange', ESCALATED_REGULATOR: 'badge-red',
  CLOSED: 'badge-gray', SUBMITTED: 'badge-yellow', IN_PROGRESS: 'badge-blue', COMPLETED: 'badge-green',
  REJECTED: 'badge-red',
}

export default function GrievanceCenter() {
  const [tab, setTab] = useState('grievances')
  const [search, setSearch] = useState('')

  return (
    <div>
      <div className="page-header">
        <h1>Rights & Grievance Center</h1>
        <p>Data Principal rights management and grievance redressal with AI classification — DPDP Section 11</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card orange animate-in">
          <div className="stat-label">Open Grievances</div>
          <div className="stat-value">{DEMO_GRIEVANCES.filter(g => g.status === 'OPEN').length}</div>
        </div>
        <div className="stat-card red animate-in">
          <div className="stat-label">Escalated</div>
          <div className="stat-value">{DEMO_GRIEVANCES.filter(g => g.status.includes('ESCALATED')).length}</div>
        </div>
        <div className="stat-card blue animate-in">
          <div className="stat-label">Rights Requests</div>
          <div className="stat-value">{DEMO_RIGHTS.length}</div>
        </div>
        <div className="stat-card green animate-in">
          <div className="stat-label">Resolved</div>
          <div className="stat-value">{DEMO_GRIEVANCES.filter(g => g.status === 'RESOLVED').length + DEMO_RIGHTS.filter(r => r.status === 'COMPLETED').length}</div>
        </div>
      </div>

      {/* Tabs */}
      <div style={{ display: 'flex', gap: 4, marginBottom: 20 }}>
        <button className={`btn ${tab === 'grievances' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setTab('grievances')}>
          <MessageSquare size={14} /> Grievances
        </button>
        <button className={`btn ${tab === 'rights' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setTab('rights')}>
          <CheckCircle2 size={14} /> Rights Requests
        </button>
      </div>

      {tab === 'grievances' && (
        <div className="table-wrapper animate-in">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Principal</th>
                <th>Category</th>
                <th>Description</th>
                <th>AI Classification</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {DEMO_GRIEVANCES.map(g => (
                <tr key={g.id}>
                  <td><code style={{ fontSize: 10, color: 'var(--accent-400)' }}>{g.id}</code></td>
                  <td style={{ fontWeight: 500 }}>{g.principal}</td>
                  <td><span className="tag">{g.category}</span></td>
                  <td style={{ fontSize: 12, maxWidth: 240 }}>{g.desc}</td>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                      <Bot size={12} style={{ color: 'var(--primary-400)' }} />
                      <span style={{ fontSize: 11 }}>{g.aiClass}</span>
                      <span style={{ fontSize: 10, color: 'var(--text-muted)' }}>({(g.aiConf * 100).toFixed(0)}%)</span>
                    </div>
                  </td>
                  <td><span className={`badge ${g.priority === 'CRITICAL' ? 'badge-red' : g.priority === 'HIGH' ? 'badge-orange' : g.priority === 'MEDIUM' ? 'badge-yellow' : 'badge-gray'}`}>{g.priority}</span></td>
                  <td><span className={`badge ${STATUS_COLOR[g.status]}`}>{g.status.replace(/_/g, ' ')}</span></td>
                  <td style={{ fontSize: 12 }}>{g.date}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'rights' && (
        <div className="table-wrapper animate-in">
          <table>
            <thead>
              <tr>
                <th>Request ID</th>
                <th>Principal</th>
                <th>Right Type</th>
                <th>Status</th>
                <th>SLA Deadline</th>
                <th>Submitted</th>
              </tr>
            </thead>
            <tbody>
              {DEMO_RIGHTS.map(r => (
                <tr key={r.id}>
                  <td><code style={{ fontSize: 10, color: 'var(--primary-400)' }}>{r.id}</code></td>
                  <td style={{ fontWeight: 500 }}>{r.principal}</td>
                  <td><span className="tag">{r.type.replace(/_/g, ' ')}</span></td>
                  <td><span className={`badge ${STATUS_COLOR[r.status]}`}>{r.status.replace(/_/g, ' ')}</span></td>
                  <td style={{ fontSize: 12 }}>{r.sla}</td>
                  <td style={{ fontSize: 12 }}>{r.date}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
