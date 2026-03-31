import React, { useState, useEffect } from 'react'
import { X, BookOpen, Info, Zap, Shield, CheckCircle2 } from 'lucide-react'

/**
 * FEATURE GUIDE DATA — descriptions for every module
 * Each key maps to a sidebar route path
 */
export const FEATURE_GUIDES = {
  '/': {
    title: 'Consent Dashboard',
    icon: '📊',
    category: 'Overview',
    summary: 'Central command center providing real-time visibility into your entire consent ecosystem.',
    howItWorks: [
      'Aggregates consent data from all 19 DPDP-regulated sectors in real-time',
      'Displays animated pie charts for consent lifecycle distribution (Granted, Partial, Denied, Revoked, Expired, Voice)',
      'Bar charts show sector-wise consent volumes color-coded by risk level',
      'Area charts track monthly consent volume trends for growth analysis',
      'SparkLines in stat cards provide instant historical trend visibility',
      'Progress rings show DPDP Act 2023 compliance status for each module',
    ],
    keyFeatures: ['Real-time analytics', 'Multi-sector aggregation', 'Animated SVG charts', 'Compliance status rings'],
    compliance: 'DPDP Act 2023 Section 4 — Notice & Transparency',
  },
  '/consent': {
    title: 'Consent Form Builder',
    icon: '📝',
    category: 'Consent Management',
    summary: 'Create, customize, and deploy consent forms compliant with DPDP Act 2023 across all 19 sectors.',
    howItWorks: [
      'Select a sector (BFSI, Healthcare, Telecom, etc.) — templates auto-populate with sector-specific purposes',
      'Choose from 23 Indian languages — form renders in the selected language instantly',
      'Configure data processing purposes with legal basis and retention periods',
      'Set consent type: Explicit, Implicit, Voice, or Composite',
      'Preview the form as the Data Principal will see it — no dark patterns allowed',
      'Submit generates a tamper-proof audit entry with SHA-256 hash chain',
    ],
    keyFeatures: ['19 sector templates', '23 languages', 'Dark pattern free', 'Hash-chained audit'],
    compliance: 'DPDP Act 2023 Section 6 — Consent Requirements',
  },
  '/voice': {
    title: 'Voice Consent Engine',
    icon: '🎤',
    category: 'Consent Management',
    summary: 'Capture consent through voice in any of 23 Indian languages with AI-powered intent detection.',
    howItWorks: [
      'Data Principal taps the microphone button and speaks their consent decision',
      'Speech-to-text converts audio in real-time (supports 23 Indian languages)',
      'AI intent engine classifies the speech as GRANT, REVOKE, or QUERY with confidence score',
      'System displays transcript for the Data Principal to verify before finalizing',
      'Voice artifact (audio hash) is stored in the tamper-proof audit chain',
      'Accessibility-first: designed for low-literacy populations per DPDP Act mandate',
    ],
    keyFeatures: ['23-language STT', 'AI intent detection', 'Audio hash verification', 'Low-literacy accessible'],
    compliance: 'DPDP Act 2023 Section 6(3) — Accessible Consent',
  },
  '/manage': {
    title: 'Consent Manager',
    icon: '📋',
    category: 'Consent Management',
    summary: 'View, search, and manage all consent records across the platform with full lifecycle tracking.',
    howItWorks: [
      'Search consents by Data Principal, organization, sector, or consent ID',
      'Filter by status: Granted, Revoked, Expired, Denied, Partial, Voice',
      'View full consent details including purpose, legal basis, and data categories',
      'Process revocation requests from Data Principals in real-time',
      'Track consent lifecycle: creation → grant → update → revoke → expire',
      'Export consent records for audit or regulatory reporting',
    ],
    keyFeatures: ['Full-text search', 'Lifecycle tracking', 'Bulk operations', 'Export capability'],
    compliance: 'DPDP Act 2023 Section 6 & 7 — Consent Lifecycle',
  },
  '/sectors': {
    title: 'Sector Explorer',
    icon: '🏢',
    category: 'Consent Management',
    summary: 'Explore all 19 DPDP-regulated industry sectors with risk classifications and consent templates.',
    howItWorks: [
      'Browse all 19 sectors: BFSI, Healthcare, Telecom, Insurance, E-Commerce, Government, etc.',
      'Each sector displays risk level (HIGH/MEDIUM/LOW), consent count, and compliance score',
      'Drill into a sector to see its specific data processing purposes and legal bases',
      'View sector-specific consent templates and recommended configurations',
      'Risk classification follows MEITY guidelines for sensitive data sectors',
    ],
    keyFeatures: ['19 regulated sectors', 'Risk classification', 'Sector templates', 'MEITY-aligned'],
    compliance: 'DPDP Act 2023 Schedule I — Significant Data Fiduciaries',
  },
  '/policies': {
    title: 'Policy Engine',
    icon: '📖',
    category: 'Governance & GRC',
    summary: 'Enterprise policy lifecycle management with procedures, controls, and Big 4-style document generation.',
    howItWorks: [
      'Create policies with full lifecycle: Draft → Review → Approved → Published → Archived',
      'Attach procedures, controls, and metrics to each policy',
      'Auto-generate professional PDF/Word documents in Big 4 consulting format',
      'Track policy versions with full change history and approval workflows',
      'Map policies to compliance frameworks (DPDP, ISO 27001, ISO 31000, GDPR)',
      'MCQ-based compliance assessments with graphical report cards',
    ],
    keyFeatures: ['Policy lifecycle', 'Document generation', 'Framework mapping', 'Compliance assessments'],
    compliance: 'ISO 27001 Annex A — Information Security Policies',
  },
  '/risks': {
    title: 'Risk & GRC Dashboard',
    icon: '🔥',
    category: 'Governance & GRC',
    summary: 'Enterprise risk register with DPIA assessments, risk matrices, and mitigation tracking.',
    howItWorks: [
      'Maintain a centralized risk register linked to data processing activities',
      'Conduct Data Protection Impact Assessments (DPIA) per DPDP Act requirements',
      'Visualize risk matrices (Likelihood × Impact) with color-coded heat maps',
      'Assign mitigation actions with owners, deadlines, and progress tracking',
      'Auto-calculate residual risk scores after control implementation',
      'Generate executive risk reports for Board and DPO review',
    ],
    keyFeatures: ['Risk register', 'DPIA assessments', 'Heat map visualization', 'Mitigation tracking'],
    compliance: 'DPDP Act 2023 Section 8 — Data Protection Impact Assessment',
  },
  '/compliance': {
    title: 'Compliance Mapping',
    icon: '⚖️',
    category: 'Governance & GRC',
    summary: 'Map your controls to DPDP Act, ISO 27001, ISO 31000, and GDPR frameworks simultaneously.',
    howItWorks: [
      'Select one or more compliance frameworks to map against',
      'System presents all framework requirements with implementation status',
      'Map existing controls to framework requirements (many-to-many)',
      'Track compliance percentage per framework with progress indicators',
      'Identify gaps where requirements lack corresponding controls',
      'Generate compliance gap analysis reports for regulator submission',
    ],
    keyFeatures: ['Multi-framework mapping', 'Gap analysis', 'Progress tracking', 'Regulator reporting'],
    compliance: 'DPDP Act 2023 — Full Compliance Framework',
  },
  '/assessment': {
    title: 'Self-Assessment',
    icon: '🏆',
    category: 'Governance & GRC',
    summary: 'DPDP Act compliance self-assessment with MCQ quizzes, scoring, and graphical report cards.',
    howItWorks: [
      'Choose assessment type: Quick Scan, Full Audit, or Sector-Specific',
      'Answer compliance questions across 8 domains (Consent, Rights, Security, etc.)',
      'System calculates section-wise and overall compliance scores',
      'Generate visual report cards with radar charts and progress indicators',
      'Identify weak areas with specific remediation recommendations',
      'Track assessment history to measure compliance improvement over time',
    ],
    keyFeatures: ['MCQ assessments', 'Radar chart reports', 'Remediation guidance', 'Historical tracking'],
    compliance: 'DPDP Act 2023 Section 8(8) — Periodic Review',
  },
  '/audit': {
    title: 'Audit Trail',
    icon: '🔍',
    category: 'Governance & GRC',
    summary: 'Tamper-proof, hash-chained audit log recording every consent action across the platform.',
    howItWorks: [
      'Every consent action generates an immutable audit entry with SHA-256 hash',
      'Entries are hash-chained — each entry references the previous entry\'s hash',
      'Full audit trail shows: Who, What, When, Where, Why for every action',
      'Search and filter audit entries by date, action type, user, or entity',
      'Verify chain integrity with one-click cryptographic validation',
      'Export audit logs for external auditor review or regulatory inspection',
    ],
    keyFeatures: ['SHA-256 hash chain', 'Immutable entries', 'One-click verification', 'Export for auditors'],
    compliance: 'DPDP Act 2023 Section 8(4) — Record Keeping',
  },
  '/breach': {
    title: 'Breach Notification',
    icon: '🚨',
    category: 'Governance & GRC',
    summary: 'Manage data breach incidents with DPDP-compliant 72-hour notification to the Data Protection Board.',
    howItWorks: [
      'Report a breach incident with severity, affected records, and breach vector',
      'System auto-classifies breach severity (Critical, High, Medium, Low)',
      'Creates notification timeline: Detection → Assessment → Containment → Notification',
      'Auto-generates DPDP Board notification form within 72-hour mandatory window',
      'Tracks notification to affected Data Principals with delivery confirmation',
      'Maintains full breach register with lessons learned and remediation actions',
    ],
    keyFeatures: ['72-hour notification', 'Severity classification', 'Board reporting', 'Breach register'],
    compliance: 'DPDP Act 2023 Section 8(6) — Breach Notification',
  },
  '/ai-chat': {
    title: 'AI Assistant',
    icon: '🤖',
    category: 'AI & Intelligence',
    summary: 'MS Word-style AI assistant that answers compliance questions using your platform data.',
    howItWorks: [
      'Ask natural language questions about DPDP Act compliance, consent status, or policies',
      'AI analyzes your platform data to provide context-aware answers',
      'Supports document generation: draft policies, consent notices, and reports',
      'Multi-language support — ask questions in any of 23 Indian languages',
      'References specific DPDP Act sections in its responses',
      'Can generate summaries of consent activity, risk scores, and compliance gaps',
    ],
    keyFeatures: ['Natural language Q&A', 'Document generation', 'Multi-language', 'DPDP context-aware'],
    compliance: 'AI-powered compliance advisory',
  },
  '/lineage': {
    title: 'Data Lineage',
    icon: '🔗',
    category: 'AI & Intelligence',
    summary: 'Visualize the flow of personal data through your organization from collection to deletion.',
    howItWorks: [
      'Displays data flow diagrams showing how personal data moves through systems',
      'Track data from collection point → storage → processing → sharing → deletion',
      'Map data flows to consent purposes — ensure processing matches consent scope',
      'Identify cross-border data transfers requiring additional safeguards',
      'Detect unauthorized data flows or purpose creep automatically',
      'Interactive graph visualization with drill-down into each processing activity',
    ],
    keyFeatures: ['Flow visualization', 'Purpose matching', 'Cross-border tracking', 'Anomaly detection'],
    compliance: 'DPDP Act 2023 Section 17 — Cross-Border Data Transfer',
  },
  '/grievances': {
    title: 'Grievance Center',
    icon: '💬',
    category: 'AI & Intelligence',
    summary: 'Process Data Principal grievances and rights requests within DPDP Act timelines.',
    howItWorks: [
      'Data Principals submit grievances against Data Fiduciaries through this portal',
      'System assigns tickets with SLA tracking (max 30 days per DPDP Act)',
      'Track grievance lifecycle: Submitted → Acknowledged → Investigating → Resolved',
      'Handle rights requests: Access, Correction, Erasure, Portability',
      'Auto-escalation if SLA breach is imminent (alerts at 7d, 14d, 21d)',
      'Generate resolution reports for the Data Principal and DPO',
    ],
    keyFeatures: ['SLA tracking', 'Auto-escalation', 'Rights fulfillment', 'Resolution reports'],
    compliance: 'DPDP Act 2023 Section 13 — Right to Grievance Redressal',
  },
  '/languages': {
    title: 'Language Center',
    icon: '🌐',
    category: 'AI & Intelligence',
    summary: 'Configure and manage 23 Indian language translations for consent forms and UI.',
    howItWorks: [
      'View all 23 supported Indian languages with their scripts',
      'Configure which languages are active for consent form generation',
      'Preview consent notices in any language to verify translation accuracy',
      'Manage translation keys for UI strings across the platform',
      'Enable Speech-to-Text (STT) for specific languages (12 currently supported)',
      'Constitutional mandate: DPDP Act requires consent in language understood by Data Principal',
    ],
    keyFeatures: ['23 languages', '12 with STT', 'Live preview', 'Constitutional compliance'],
    compliance: 'DPDP Act 2023 Section 6(1)(a) — Language of Notice',
  },
  '/dpo': {
    title: 'DPO Dashboard',
    icon: '🛡️',
    category: 'Stakeholder Views',
    summary: 'Data Protection Officer command center with compliance gauge, risk indicators, and audit readiness.',
    howItWorks: [
      'Shows overall DPDP compliance score as an animated gauge chart',
      'Tracks monthly issues trend with area chart for proactive management',
      'Pie chart categorizes open issues by type (Expiry, Breach, Config, Access)',
      'Bar chart compares sector compliance scores side-by-side',
      'Progress rings show audit readiness across 6 dimensions',
      'Real-time AI alerts for compliance anomalies and approaching deadlines',
    ],
    keyFeatures: ['Compliance gauge', 'Issue trend tracking', 'Sector comparison', 'Audit readiness'],
    compliance: 'DPDP Act 2023 Section 8(7) — DPO Appointment',
  },
  '/regulator': {
    title: 'DPDP Board — Regulator Dashboard',
    icon: '👁️',
    category: 'Stakeholder Views',
    summary: 'National-level compliance monitoring for the Data Protection Board of India.',
    howItWorks: [
      'National compliance gauge shows weighted average across all sectors',
      'Quarterly trend area chart tracks compliance improvement nationally',
      'Donut chart shows consent distribution by sector',
      'Horizontal bar chart ranks sectors by grievance volume',
      'Progress rings in sector table provide at-a-glance compliance status',
      'Export capability for Board meeting presentations and enforcement reports',
    ],
    keyFeatures: ['National-level view', 'Sector benchmarking', 'Enforcement tools', 'Board reporting'],
    compliance: 'DPDP Act 2023 Section 18 — Data Protection Board Powers',
  },
  '/ledger': {
    title: 'Consent Ledger Network',
    icon: '⛓️',
    category: 'Trust Infrastructure',
    summary: 'Tamper-proof hash-chained consent ledger with Merkle tree validation and block explorer.',
    howItWorks: [
      'Every consent operation creates a ledger entry with cryptographic hash',
      'Entries are grouped into blocks — each block references the previous block\'s hash',
      'Merkle tree roots provide efficient proof of inclusion for any consent record',
      'Area chart visualizes block growth over time',
      'Pie chart shows distribution of entry types (Grant, Revoke, Update, Verify)',
      'One-click chain verification validates the entire ledger integrity',
    ],
    keyFeatures: ['Hash-chained blocks', 'Merkle tree proofs', 'Block explorer', 'Chain verification'],
    compliance: 'DPDP Act 2023 Section 8(4) — Tamper-Proof Record Keeping',
  },
  '/credit-score': {
    title: 'Consent Credit Score',
    icon: '⭐',
    category: 'Trust Infrastructure',
    summary: 'Organization compliance trust index (0–100) measuring consent handling quality and DPDP alignment.',
    howItWorks: [
      'Scores organizations from 0–100 based on consent handling practices',
      'Gauge chart shows national average score with animated indicator',
      'Donut chart breaks down organizations by risk level (Low, Medium, High)',
      'Bar chart compares scores across organizations side-by-side',
      'Trust tiers: PLATINUM (90+), GOLD (70+), STANDARD (50+), AT_RISK (<50)',
      'SparkLine trends in the score table show 6-month score progression',
    ],
    keyFeatures: ['Trust scoring (0-100)', '4 trust tiers', 'Organization comparison', 'Trend sparklines'],
    compliance: 'DPDP Act 2023 — Trust Infrastructure',
  },
  '/ndce': {
    title: 'NDCE Exchange',
    icon: '🔄',
    category: 'Trust Infrastructure',
    summary: 'National DPDP Compliance Exchange for cross-organization consent verification and data sharing.',
    howItWorks: [
      'Organizations register as participants in the national exchange',
      'Verify consent validity across organizational boundaries in real-time',
      'Transfer consent artifacts between participating organizations securely',
      'Track cross-border data transfer requests and approvals',
      'View exchange transaction history with full audit trail',
      'API-driven integration for machine-to-machine consent verification',
    ],
    keyFeatures: ['Cross-org verification', 'Consent transfer', 'Cross-border tracking', 'API integration'],
    compliance: 'DPDP Act 2023 Section 17 — Cross-Border Transfer',
  },
  '/pet': {
    title: 'Privacy Enhancing Technology',
    icon: '🔐',
    category: 'Trust Infrastructure',
    summary: 'Quantum-safe cryptographic operations: differential privacy, ZKP, homomorphic encryption, PQC.',
    howItWorks: [
      'Differential Privacy: Add calibrated noise to query results to protect individual data',
      'Zero-Knowledge Proofs: Verify consent validity without revealing consent content',
      'Homomorphic Encryption: Process encrypted data without decrypting it',
      'Post-Quantum Cryptography: Dilithium signatures and Kyber key exchange',
      'Hybrid Crypto: Combine classical and quantum-safe algorithms for transition period',
      'All operations logged with epsilon values and cryptographic parameters',
    ],
    keyFeatures: ['Differential privacy', 'Zero-knowledge proofs', 'Homomorphic encryption', 'Quantum-safe (PQC)'],
    compliance: 'NIST PQC Standards — FIPS 204/203',
  },
  '/ai-governance': {
    title: 'AI Governance',
    icon: '🧠',
    category: 'Trust Infrastructure',
    summary: 'Responsible AI framework with model registry, bias detection, and explainability tools.',
    howItWorks: [
      'Register AI/ML models that process personal data with purpose and scope',
      'Track model performance metrics, bias indicators, and fairness scores',
      'Generate model impact assessments for regulatory review',
      'Monitor decision distribution for potential discrimination or bias',
      'Provide explanations for individual AI decisions (right to explanation)',
      'Audit trail for all AI model changes, retraining, and deployment events',
    ],
    keyFeatures: ['Model registry', 'Bias detection', 'Explainability', 'Impact assessments'],
    compliance: 'EU AI Act + DPDP Act — Responsible AI',
  },
  '/wallet': {
    title: 'Consent Wallet',
    icon: '💼',
    category: 'Trust Infrastructure',
    summary: 'Digital consent wallet for Data Principals to store, manage, and share consent tokens.',
    howItWorks: [
      'Each Data Principal gets a digital wallet containing their consent tokens',
      'Wallet displays all active, revoked, and expired consents in one view',
      'Donut chart shows consent distribution by sector',
      'Data Principals can revoke consents directly from the wallet',
      'Push notifications for consent expiry, data access events, and policy changes',
      'Portable across organizations — consent tokens follow the Data Principal',
    ],
    keyFeatures: ['Digital wallet', 'Consent tokens', 'Push notifications', 'Cross-org portability'],
    compliance: 'DPDP Act 2023 Section 11 — Data Principal Rights',
  },
  '/settings': {
    title: 'System Settings',
    icon: '⚙️',
    category: 'System',
    summary: 'Configure platform settings: theme, notifications, API keys, and system preferences.',
    howItWorks: [
      'Configure display theme: Dark (default), Light, or System auto-detect',
      'Set notification preferences for email, push, and in-app alerts',
      'Manage API keys for external system integrations',
      'Configure default language and locale settings',
      'Set data retention periods per sector and purpose',
      'View system health, version information, and license status',
    ],
    keyFeatures: ['Theme selection', 'Notification config', 'API management', 'Retention policies'],
    compliance: 'Platform Configuration',
  },
}

/**
 * Feature Guide Modal — shows when user clicks a menu item
 */
export default function FeatureGuide({ route, onClose }) {
  const guide = FEATURE_GUIDES[route]
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    setTimeout(() => setVisible(true), 10)
  }, [])

  const handleClose = () => {
    setVisible(false)
    setTimeout(onClose, 200)
  }

  if (!guide) return null

  return (
    <div style={{
      position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, zIndex: 10000,
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      background: 'rgba(0,0,0,0.6)', backdropFilter: 'blur(8px)',
      opacity: visible ? 1 : 0, transition: 'opacity 0.2s ease',
    }} onClick={handleClose}>
      <div style={{
        background: 'var(--bg-secondary, #151d35)', border: '1px solid var(--border, rgba(255,255,255,0.1))',
        borderRadius: 16, width: '90%', maxWidth: 580, maxHeight: '85vh', overflow: 'auto',
        boxShadow: '0 24px 64px rgba(0,0,0,0.5)', transform: visible ? 'scale(1) translateY(0)' : 'scale(0.95) translateY(20px)',
        transition: 'transform 0.2s ease',
      }} onClick={e => e.stopPropagation()}>
        {/* Header */}
        <div style={{
          padding: '20px 24px', borderBottom: '1px solid var(--border, rgba(255,255,255,0.08))',
          display: 'flex', alignItems: 'center', justifyContent: 'space-between',
          background: 'linear-gradient(135deg, rgba(59,130,246,0.08), rgba(139,92,246,0.08))',
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <span style={{ fontSize: 28 }}>{guide.icon}</span>
            <div>
              <h2 style={{ margin: 0, fontSize: 18, fontWeight: 700, color: 'var(--text-primary, #f0f4ff)' }}>{guide.title}</h2>
              <span style={{
                fontSize: 10, fontWeight: 600, padding: '2px 8px', borderRadius: 4,
                background: 'rgba(59,130,246,0.15)', color: '#60a5fa',
              }}>{guide.category}</span>
            </div>
          </div>
          <button onClick={handleClose} style={{
            background: 'rgba(255,255,255,0.05)', border: '1px solid var(--border)',
            borderRadius: 8, padding: 6, cursor: 'pointer', color: 'var(--text-muted, #5b6a8a)',
          }}><X size={16} /></button>
        </div>

        {/* Body */}
        <div style={{ padding: '20px 24px' }}>
          {/* Summary */}
          <div style={{
            background: 'rgba(59,130,246,0.06)', border: '1px solid rgba(59,130,246,0.12)',
            borderRadius: 10, padding: 14, marginBottom: 20,
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 6 }}>
              <Info size={14} style={{ color: '#60a5fa' }} />
              <span style={{ fontSize: 11, fontWeight: 700, color: '#60a5fa', textTransform: 'uppercase', letterSpacing: 0.5 }}>About this Module</span>
            </div>
            <p style={{ margin: 0, fontSize: 13, color: 'var(--text-secondary, #c3cde0)', lineHeight: 1.6 }}>{guide.summary}</p>
          </div>

          {/* How It Works */}
          <div style={{ marginBottom: 20 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 12 }}>
              <Zap size={14} style={{ color: '#f59e0b' }} />
              <span style={{ fontSize: 12, fontWeight: 700, color: 'var(--text-primary, #f0f4ff)' }}>How It Works</span>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {guide.howItWorks.map((step, i) => (
                <div key={i} style={{ display: 'flex', gap: 10, alignItems: 'flex-start' }}>
                  <div style={{
                    width: 22, height: 22, borderRadius: 6, flexShrink: 0,
                    background: 'linear-gradient(135deg, #3b82f6, #8b5cf6)',
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    fontSize: 10, fontWeight: 700, color: '#fff',
                  }}>{i + 1}</div>
                  <p style={{ margin: 0, fontSize: 12, color: 'var(--text-muted, #8a96b8)', lineHeight: 1.5 }}>{step}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Key Features */}
          <div style={{ marginBottom: 20 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 10 }}>
              <CheckCircle2 size={14} style={{ color: '#10b981' }} />
              <span style={{ fontSize: 12, fontWeight: 700, color: 'var(--text-primary, #f0f4ff)' }}>Key Features</span>
            </div>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {guide.keyFeatures.map((f, i) => (
                <span key={i} style={{
                  fontSize: 11, fontWeight: 600, padding: '4px 10px', borderRadius: 6,
                  background: 'rgba(16,185,129,0.1)', color: '#34d399',
                  border: '1px solid rgba(16,185,129,0.15)',
                }}>{f}</span>
              ))}
            </div>
          </div>

          {/* Compliance */}
          <div style={{
            background: 'rgba(139,92,246,0.06)', border: '1px solid rgba(139,92,246,0.12)',
            borderRadius: 8, padding: 10, display: 'flex', alignItems: 'center', gap: 8,
          }}>
            <Shield size={14} style={{ color: '#a78bfa', flexShrink: 0 }} />
            <span style={{ fontSize: 11, color: '#a78bfa', fontWeight: 600 }}>{guide.compliance}</span>
          </div>
        </div>

        {/* Footer */}
        <div style={{
          padding: '12px 24px', borderTop: '1px solid var(--border)',
          display: 'flex', justifyContent: 'space-between', alignItems: 'center',
        }}>
          <span style={{ fontSize: 10, color: 'var(--text-muted, #5b6a8a)' }}>
            💡 Click any menu item to see its guide
          </span>
          <button onClick={handleClose} style={{
            background: 'var(--primary-500, #3b82f6)', color: '#fff', border: 'none',
            borderRadius: 8, padding: '6px 16px', fontSize: 12, fontWeight: 600,
            cursor: 'pointer',
          }}>Got it</button>
        </div>
      </div>
    </div>
  )
}
