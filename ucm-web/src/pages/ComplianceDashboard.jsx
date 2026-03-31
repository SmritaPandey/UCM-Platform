import React, { useState } from 'react'
import { Scale, CheckCircle2, AlertTriangle, ExternalLink, Search } from 'lucide-react'

const COMPLIANCE_MAPPINGS = [
  { refId: 'CMP-001', module: 'CONSENT', action: 'CONSENT_CREATED', section: 'Section 6', clause: 'Section 6(1)', justification: 'Notice required before processing', gdpr: 'Art. 6(1)(a)' },
  { refId: 'CMP-002', module: 'CONSENT', action: 'CONSENT_GRANTED', section: 'Section 6', clause: 'Section 6(1)', justification: 'Valid consent: free, specific, informed, unambiguous', gdpr: 'Art. 7' },
  { refId: 'CMP-003', module: 'CONSENT', action: 'CONSENT_REVOKED', section: 'Section 6', clause: 'Section 6(6)', justification: 'Data principal may withdraw consent at any time', gdpr: 'Art. 7(3)' },
  { refId: 'CMP-004', module: 'RIGHTS', action: 'DATA_ACCESS', section: 'Section 11', clause: 'Section 11(1)(a)', justification: 'Right to obtain summary of personal data', gdpr: 'Art. 15' },
  { refId: 'CMP-005', module: 'RIGHTS', action: 'DATA_CORRECTION', section: 'Section 11', clause: 'Section 11(1)(b)', justification: 'Right to correction of inaccurate data', gdpr: 'Art. 16' },
  { refId: 'CMP-006', module: 'RIGHTS', action: 'DATA_ERASURE', section: 'Section 11', clause: 'Section 11(1)(c)', justification: 'Right to erasure of personal data', gdpr: 'Art. 17' },
  { refId: 'CMP-007', module: 'BREACH', action: 'BREACH_DETECTED', section: 'Section 8', clause: 'Section 8(6)', justification: 'Fiduciary must notify Board of data breach', gdpr: 'Art. 33' },
  { refId: 'CMP-008', module: 'FIDUCIARY', action: 'OBLIGATION_TRACKED', section: 'Section 8', clause: 'Section 8(1)-(5)', justification: 'Purpose limitation, data minimization, accuracy', gdpr: 'Art. 5' },
  { refId: 'CMP-009', module: 'CONSENT', action: 'NOTICE_PRESENTED', section: 'Section 5', clause: 'Section 5(1)', justification: 'Notice must describe data, purpose, rights', gdpr: 'Art. 13' },
  { refId: 'CMP-010', module: 'CHILD', action: 'CHILD_CONSENT', section: 'Section 9', clause: 'Section 9(1)', justification: 'Requires verifiable guardian consent', gdpr: 'Art. 8' },
  { refId: 'CMP-011', module: 'CROSS_BORDER', action: 'DATA_TRANSFER', section: 'Section 16', clause: 'Section 16(1)', justification: 'Approved jurisdictions or Central Government approval', gdpr: 'Art. 44-49' },
  { refId: 'CMP-012', module: 'CONSENT', action: 'VOICE_CONSENT', section: 'Section 6', clause: 'Section 6(1)', justification: 'Voice consent valid if intent clearly captured', gdpr: 'Art. 7' },
  { refId: 'CMP-013', module: 'GRIEVANCE', action: 'GRIEVANCE_FILED', section: 'Section 11', clause: 'Section 11(2)', justification: 'Data principal may file grievance', gdpr: 'Art. 77' },
  { refId: 'CMP-014', module: 'AUDIT', action: 'AUDIT_CHAIN_VERIFIED', section: 'Section 8', clause: 'Section 8(4)', justification: 'Reasonable security safeguards', gdpr: 'Art. 32' },
]

const MODULE_COLORS = {
  CONSENT: 'badge-blue', RIGHTS: 'badge-purple', BREACH: 'badge-red',
  FIDUCIARY: 'badge-yellow', CHILD: 'badge-green', CROSS_BORDER: 'badge-orange',
  GRIEVANCE: 'badge-gray', AUDIT: 'badge-green',
}

export default function ComplianceDashboard() {
  const [search, setSearch] = useState('')
  const [moduleFilter, setModuleFilter] = useState(null)

  const filtered = COMPLIANCE_MAPPINGS.filter(m => {
    const match = m.justification.toLowerCase().includes(search.toLowerCase()) ||
                  m.section.toLowerCase().includes(search.toLowerCase()) ||
                  m.action.toLowerCase().includes(search.toLowerCase())
    return match && (!moduleFilter || m.module === moduleFilter)
  })

  const modules = [...new Set(COMPLIANCE_MAPPINGS.map(m => m.module))]

  return (
    <div>
      <div className="page-header">
        <h1>Legal Compliance Mapping</h1>
        <p>Every system action mapped to DPDP Act 2023 sections and GDPR articles — machine-readable, auditable</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card blue animate-in">
          <div className="stat-label">Total Mappings</div>
          <div className="stat-value">{COMPLIANCE_MAPPINGS.length}</div>
        </div>
        <div className="stat-card green animate-in">
          <div className="stat-label">DPDP Sections</div>
          <div className="stat-value">{new Set(COMPLIANCE_MAPPINGS.map(m => m.section)).size}</div>
        </div>
        <div className="stat-card purple animate-in">
          <div className="stat-label">GDPR Articles</div>
          <div className="stat-value">{new Set(COMPLIANCE_MAPPINGS.map(m => m.gdpr)).size}</div>
        </div>
        <div className="stat-card orange animate-in">
          <div className="stat-label">Modules Covered</div>
          <div className="stat-value">{modules.length}</div>
        </div>
      </div>

      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap' }}>
        <div style={{ flex: 1, minWidth: 240, position: 'relative' }}>
          <Search size={16} style={{ position: 'absolute', left: 14, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="form-input" placeholder="Search by section, action, or justification..." value={search} onChange={e => setSearch(e.target.value)} style={{ paddingLeft: 38 }} />
        </div>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <button className={`btn btn-sm ${!moduleFilter ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setModuleFilter(null)}>All</button>
          {modules.map(m => (
            <button key={m} className={`btn btn-sm ${moduleFilter === m ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setModuleFilter(m)}>{m}</button>
          ))}
        </div>
      </div>

      <div className="table-wrapper animate-in">
        <table>
          <thead>
            <tr>
              <th>Ref ID</th>
              <th>Module</th>
              <th>System Action</th>
              <th>DPDP Section</th>
              <th>DPDP Clause</th>
              <th>Legal Justification</th>
              <th>GDPR</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(m => (
              <tr key={m.refId}>
                <td><code style={{ fontSize: 10, color: 'var(--accent-400)' }}>{m.refId}</code></td>
                <td><span className={`badge ${MODULE_COLORS[m.module] || 'badge-gray'}`}>{m.module}</span></td>
                <td><code style={{ fontSize: 11 }}>{m.action}</code></td>
                <td style={{ fontWeight: 600, color: 'var(--primary-400)' }}>{m.section}</td>
                <td style={{ fontSize: 12 }}>{m.clause}</td>
                <td style={{ fontSize: 12, maxWidth: 280 }}>{m.justification}</td>
                <td><span className="tag">{m.gdpr}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
