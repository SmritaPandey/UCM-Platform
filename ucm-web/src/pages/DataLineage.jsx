import React from 'react'
import { GitBranch, Database, ArrowRight, AlertTriangle, CheckCircle2, Eye } from 'lucide-react'

const LINEAGE_DATA = [
  { step: 1, source: 'BFSI Portal', processing: 'KYC Collection', destination: 'UCM Consent Engine', category: 'Identity', classification: 'VALID', consent: 'c-001' },
  { step: 2, source: 'UCM Consent Engine', processing: 'PII Tokenization', destination: 'Secure Vault', category: 'Identity', classification: 'VALID', consent: 'c-001' },
  { step: 3, source: 'Secure Vault', processing: 'Credit Bureau Check', destination: 'CIBIL API', category: 'Financial', classification: 'VALID', consent: 'c-001' },
  { step: 4, source: 'CIBIL API', processing: 'Score Storage', destination: 'Customer DB', category: 'Financial', classification: 'VALID', consent: 'c-001' },
  { step: 5, source: 'Customer DB', processing: 'Marketing Analytics', destination: 'Ad Platform', category: 'Behavioral', classification: 'OVERUSE', consent: 'c-001' },
]

const USAGE_LOGS = [
  { id: 'DUL-01', consent: 'c-001', category: 'Identity', purpose: 'KYC', action: 'COLLECTION', classification: 'VALID', time: '2024-03-15 10:00' },
  { id: 'DUL-02', consent: 'c-001', category: 'Financial', purpose: 'CREDIT_CHECK', action: 'SHARING', classification: 'VALID', time: '2024-03-15 10:02' },
  { id: 'DUL-03', consent: 'c-001', category: 'Behavioral', purpose: 'MARKETING', action: 'PROCESSING', classification: 'OVERUSE', time: '2024-03-15 10:05' },
  { id: 'DUL-04', consent: 'c-002', category: 'Health', purpose: 'TREATMENT', action: 'COLLECTION', classification: 'VALID', time: '2024-03-14 14:30' },
  { id: 'DUL-05', consent: 'c-003', category: 'Identity', purpose: 'SIM_ACTIVATION', action: 'STORAGE', classification: 'VALID', time: '2024-03-14 11:00' },
  { id: 'DUL-06', consent: null, category: 'Contact', purpose: 'UNKNOWN', action: 'SHARING', classification: 'UNAUTHORIZED', time: '2024-03-14 09:15' },
]

const CROSS_BORDER = [
  { id: 'CBT-01', destination: 'SG', risk: 35, status: 'APPROVED', mechanism: 'ADEQUACY_DECISION', categories: 'Financial' },
  { id: 'CBT-02', destination: 'US', risk: 75, status: 'FLAGGED', mechanism: 'PENDING_REVIEW', categories: 'Health, Identity' },
  { id: 'CBT-03', destination: 'GB', risk: 30, status: 'APPROVED', mechanism: 'ADEQUACY_DECISION', categories: 'Employment' },
  { id: 'CBT-04', destination: 'CN', risk: 95, status: 'FLAGGED', mechanism: 'NOT_APPROVED', categories: 'Biometric' },
]

const CLASS_COLOR = { VALID: 'badge-green', OVERUSE: 'badge-yellow', MISUSE: 'badge-red', UNAUTHORIZED: 'badge-red' }

export default function DataLineage() {
  return (
    <div>
      <div className="page-header">
        <h1>Data Lineage & Governance</h1>
        <p>Real-time data flow tracking, usage classification, and cross-border transfer monitoring</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card green animate-in">
          <div className="stat-label">Valid Usages</div>
          <div className="stat-value">{USAGE_LOGS.filter(l => l.classification === 'VALID').length}</div>
        </div>
        <div className="stat-card yellow animate-in">
          <div className="stat-label">Overuse Detected</div>
          <div className="stat-value">{USAGE_LOGS.filter(l => l.classification === 'OVERUSE').length}</div>
        </div>
        <div className="stat-card red animate-in">
          <div className="stat-label">Unauthorized</div>
          <div className="stat-value">{USAGE_LOGS.filter(l => l.classification === 'UNAUTHORIZED').length}</div>
        </div>
        <div className="stat-card orange animate-in">
          <div className="stat-label">Flagged Transfers</div>
          <div className="stat-value">{CROSS_BORDER.filter(t => t.status === 'FLAGGED').length}</div>
        </div>
      </div>

      {/* Lineage Graph Visualization */}
      <div className="card animate-in" style={{ marginBottom: 24 }}>
        <div className="card-header">
          <div className="card-title"><GitBranch size={16} /> Data Lineage Flow — Consent c-001</div>
          <span className="badge badge-blue">Live Trace</span>
        </div>
        <div className="card-body">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, overflowX: 'auto', padding: '12px 0' }}>
            {LINEAGE_DATA.map((step, i) => (
              <React.Fragment key={step.step}>
                <div style={{
                  minWidth: 160, padding: 14, borderRadius: 10,
                  background: step.classification === 'VALID' ? 'rgba(34,197,94,0.08)' : 'rgba(239,68,68,0.08)',
                  border: `1px solid ${step.classification === 'VALID' ? 'rgba(34,197,94,0.3)' : 'rgba(239,68,68,0.3)'}`,
                  textAlign: 'center'
                }}>
                  <div style={{ fontSize: 10, color: 'var(--text-muted)', marginBottom: 4 }}>Step {step.step}</div>
                  <div style={{ fontWeight: 600, fontSize: 12, marginBottom: 2 }}>{step.source}</div>
                  <div style={{ fontSize: 10, color: 'var(--primary-400)', marginBottom: 4 }}>{step.processing}</div>
                  <span className={`badge ${CLASS_COLOR[step.classification]}`} style={{ fontSize: 9 }}>{step.classification}</span>
                </div>
                {i < LINEAGE_DATA.length - 1 && <ArrowRight size={16} style={{ color: 'var(--text-muted)', flexShrink: 0 }} />}
              </React.Fragment>
            ))}
          </div>
        </div>
      </div>

      <div className="grid-2">
        {/* Usage Logs */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Database size={16} /> Data Usage Log</div>
          </div>
          <div className="card-body" style={{ padding: 0 }}>
            <table>
              <thead>
                <tr><th>ID</th><th>Category</th><th>Action</th><th>Classification</th><th>Time</th></tr>
              </thead>
              <tbody>
                {USAGE_LOGS.map(log => (
                  <tr key={log.id}>
                    <td><code style={{ fontSize: 10 }}>{log.id}</code></td>
                    <td style={{ fontSize: 12 }}>{log.category}</td>
                    <td><span className="tag">{log.action}</span></td>
                    <td><span className={`badge ${CLASS_COLOR[log.classification]}`}>{log.classification}</span></td>
                    <td style={{ fontSize: 11 }}>{log.time}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Cross-Border Transfers */}
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title">Cross-Border Transfers</div>
            <span className="badge badge-purple">DPDP §16</span>
          </div>
          <div className="card-body" style={{ padding: 0 }}>
            <table>
              <thead>
                <tr><th>ID</th><th>Country</th><th>Risk</th><th>Status</th><th>Categories</th></tr>
              </thead>
              <tbody>
                {CROSS_BORDER.map(t => (
                  <tr key={t.id}>
                    <td><code style={{ fontSize: 10 }}>{t.id}</code></td>
                    <td style={{ fontWeight: 600 }}>{t.destination}</td>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <div style={{ width: 40, height: 4, background: 'var(--surface-4)', borderRadius: 2, overflow: 'hidden' }}>
                          <div style={{ width: `${t.risk}%`, height: '100%', background: t.risk > 70 ? 'var(--danger-500)' : t.risk > 40 ? 'var(--warning-500)' : 'var(--success-500)', borderRadius: 2 }} />
                        </div>
                        <span style={{ fontSize: 11, fontWeight: 600 }}>{t.risk}</span>
                      </div>
                    </td>
                    <td><span className={`badge ${t.status === 'APPROVED' ? 'badge-green' : 'badge-red'}`}>{t.status}</span></td>
                    <td style={{ fontSize: 12 }}>{t.categories}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  )
}
