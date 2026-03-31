import React from 'react'
import { Check, Hash } from 'lucide-react'

// ================================================================
// DPDP ACT KNOWLEDGE ENGINE — Native AI (no external API)
// ================================================================
const DPDP_KNOWLEDGE = {
  // Core sections
  consent: {
    keywords: ['consent', 'permission', 'agree', 'accept', 'opt-in', 'opt-out', 'सहमति', 'अनुमति'],
    title: 'Consent Management under DPDP Act',
    sections: ['Section 6', 'Section 7'],
    content: `## Consent Requirements under DPDP Act 2023

### Key Principles (Section 6)

**Free, Specific, Informed, and Unambiguous** consent must be obtained before processing personal data.

#### Requirements:
1. **Clear Purpose Specification** — The Data Fiduciary must clearly state the purpose of data collection
2. **Itemized Consent** — Separate consent for each distinct purpose
3. **Withdrawal Right** — Data Principals can withdraw consent at any time
4. **Language Accessibility** — Consent notice must be in English or any of the 22 scheduled languages

#### Consent Manager (Section 7):
- Must be registered with the Data Protection Board
- Acts as a single point for managing consent
- Maintains auditable consent records
- Enables easy withdrawal of consent

#### Best Practices:
| Practice | Description |
|----------|-------------|
| Granular Consent | Separate opt-in for each processing purpose |
| Plain Language | Avoid legal jargon in consent notices |
| Audit Trail | Maintain timestamped consent records |
| Easy Withdrawal | One-click consent revocation |

> **Penalty:** Up to ₹250 Crore for processing without valid consent.`,
  },
  breach: {
    keywords: ['breach', 'leak', 'hack', 'incident', 'notification', 'report', 'compromised', 'उल्लंघन'],
    title: 'Data Breach Notification',
    sections: ['Section 8(6)'],
    content: `## Data Breach Notification Obligations

### Mandatory Reporting (Section 8(6))

Every Data Fiduciary must notify the **Data Protection Board of India** and affected **Data Principals** in the event of a personal data breach.

#### Timeline:
\`\`\`
Breach Detection → 72 Hours → Board Notification
                 → "Without delay" → Data Principal Notification
\`\`\`

#### Notification Must Include:
1. **Nature of the breach** — What data was compromised
2. **Approximate number** of Data Principals affected
3. **Possible consequences** of the breach
4. **Measures taken** to address the breach
5. **Contact details** of the Data Protection Officer

#### Breach Response Checklist:
- [ ] Contain the breach immediately
- [ ] Assess the scope and impact
- [ ] Notify DPB within 72 hours
- [ ] Inform affected individuals
- [ ] Document the incident thoroughly
- [ ] Implement corrective measures
- [ ] Review and update security protocols

> **Penalty:** Up to ₹200 Crore for failure to notify a breach.`,
  },
  penalty: {
    keywords: ['penalty', 'fine', 'punishment', 'violation', 'crore', 'amount', 'दंड', 'जुर्माना'],
    title: 'Penalties under DPDP Act',
    sections: ['Section 33', 'Schedule'],
    content: `## Penalty Framework under DPDP Act 2023

### Penalty Schedule (Section 33)

| Violation | Maximum Penalty |
|-----------|----------------|
| Processing without consent | **₹250 Crore** |
| Failure to notify breach | **₹200 Crore** |
| Non-compliance with children's data rules | **₹200 Crore** |
| Failure to appoint DPO (SDF) | **₹150 Crore** |
| Non-compliance with Board orders | **₹150 Crore** |
| Data Principal duty violations | **₹10,000** |

### Key Points:
- Penalties are **per instance**, not cumulative
- The Data Protection Board determines the amount based on:
  - Nature, gravity, and duration of breach
  - Type and nature of personal data affected
  - Repetitive nature of the default
  - Whether the entity is a Significant Data Fiduciary
- **No criminal liability** — only civil penalties
- Appeals can be made to the **Telecom Disputes Settlement and Appellate Tribunal (TDSAT)**

> **Note:** These are maximum penalties. The Board has discretion to impose lesser amounts based on circumstances.`,
  },
  children: {
    keywords: ['child', 'children', 'minor', 'underage', 'parent', 'guardian', 'बच्चे', 'नाबालिग'],
    title: 'Children\'s Data Protection',
    sections: ['Section 9'],
    content: `## Children's Data Protection (Section 9)

### Enhanced Protections for Minors

The DPDP Act provides **elevated protections** for children (persons under 18 years) and persons with disabilities.

#### Key Requirements:
1. **Verifiable Parental Consent** — Processing requires consent from parent/guardian
2. **No Behavioral Tracking** — Prohibited from tracking, behavioral monitoring, or targeted advertising directed at children
3. **No Detrimental Processing** — Cannot process data in a way that causes harm to the child
4. **Age Verification** — Mandatory age-gating mechanisms

#### Exemptions:
The Central Government may exempt certain classes of Data Fiduciaries from:
- Obtaining parental consent
- Age verification requirements

*This typically applies to educational institutions and healthcare providers operating in the child's best interest.*

#### Implementation Checklist:
- [ ] Implement robust age verification
- [ ] Build parental consent workflows
- [ ] Disable behavioral tracking for minors
- [ ] Review advertising targeting parameters
- [ ] Conduct child-specific DPIA

> **Penalty:** Up to ₹200 Crore for violations related to children's data.`,
  },
  rights: {
    keywords: ['rights', 'principal', 'access', 'erasure', 'delete', 'correction', 'grievance', 'अधिकार'],
    title: 'Data Principal Rights',
    sections: ['Section 11', 'Section 12', 'Section 13', 'Section 14'],
    content: `## Data Principal Rights under DPDP Act

### Fundamental Rights Guaranteed

| Right | Section | Description |
|-------|---------|-------------|
| **Right to Information** | §11 | Know what data is being processed and why |
| **Right to Correction & Erasure** | §12 | Request correction of inaccurate data or deletion |
| **Right of Grievance Redressal** | §13 | File complaints with the Data Fiduciary |
| **Right to Nominate** | §14 | Nominate a person to exercise rights after death/incapacity |

#### Right to Information (Section 11):
- Summary of personal data being processed
- Processing activities being carried out
- Categories of data shared with third parties
- Identity of all Data Processors involved

#### Right to Correction & Erasure (Section 12):
- Correct inaccurate or misleading data
- Complete incomplete data
- Erase data no longer needed for the purpose
- **Response time:** Must act "without undue delay"

#### Data Principal Duties (Section 15):
- Must not register false or frivolous complaints
- Must not furnish false information
- Must not impersonate another person
- **Penalty for violation:** Up to ₹10,000`,
  },
  dpo: {
    keywords: ['dpo', 'officer', 'appointment', 'significant', 'fiduciary', 'SDF', 'अधिकारी'],
    title: 'Data Protection Officer (DPO)',
    sections: ['Section 8(3)', 'Section 10'],
    content: `## Data Protection Officer Requirements

### Significant Data Fiduciary (SDF) Obligations

Under **Section 10**, entities classified as Significant Data Fiduciaries must:

1. **Appoint a DPO** — Based in India, representing the entity to the Board
2. **Appoint an Independent Data Auditor** — To evaluate compliance
3. **Conduct DPIA** — Data Protection Impact Assessment periodically
4. **Periodic Audits** — Regular compliance audits

#### DPO Responsibilities:
- Serving as the point of contact for the Data Protection Board
- Monitoring compliance with DPDP Act provisions
- Advising the organization on data protection obligations
- Cooperating with the Board during investigations
- Maintaining records of processing activities

#### SDF Classification Criteria:
The Central Government may classify entities as SDF based on:
- Volume and sensitivity of personal data processed
- Risk to the rights of Data Principals
- Potential impact on India's sovereignty and security
- Revenue and scale of operations

> **Penalty:** Up to ₹150 Crore for non-compliance with SDF obligations.`,
  },
  transfer: {
    keywords: ['transfer', 'cross-border', 'international', 'foreign', 'country', 'overseas', 'स्थानांतरण'],
    title: 'Cross-Border Data Transfer',
    sections: ['Section 16'],
    content: `## Cross-Border Data Transfer Rules

### Government-Controlled Transfer Framework (Section 16)

#### Default Position:
- Personal data **may be transferred** to any country or territory **unless** the Central Government restricts it via notification

#### The Government May Restrict Transfers To:
- Countries deemed to have inadequate data protection
- Specific territories or organizations
- Certain categories of personal data

#### Key Considerations:
1. **Adequacy Assessment** — Based on the recipient country's data protection framework
2. **Contractual Safeguards** — Standard Contractual Clauses (SCCs)
3. **Sector-Specific Rules** — RBI, SEBI, and other regulators may impose additional requirements
4. **Localization Requirements** — Certain data (e.g., financial data under RBI norms) must remain in India

#### Compliance Steps:
\`\`\`
1. Map all cross-border data flows
2. Identify restricted territories
3. Implement appropriate safeguards
4. Maintain transfer records
5. Review when restrictions change
\`\`\`

> **Note:** The list of restricted countries has not been finalized as of the current implementation phase.`,
  },
  implementation: {
    keywords: ['implement', 'comply', 'compliance', 'roadmap', 'steps', 'how to', 'कार्यान्वयन'],
    title: 'DPDP Implementation Roadmap',
    sections: ['All Sections'],
    content: `## DPDP Act Implementation Roadmap

### Phase-wise Compliance Strategy

#### Phase 1: Assessment (Weeks 1-4)
- [ ] Conduct data inventory and mapping
- [ ] Identify all personal data processing activities
- [ ] Classify as Data Fiduciary or Processor
- [ ] Assess if SDF classification applies
- [ ] Gap analysis against DPDP requirements

#### Phase 2: Design (Weeks 5-8)
- [ ] Design consent management framework
- [ ] Build privacy notice templates (22 languages)
- [ ] Design breach notification workflows
- [ ] Plan DPO appointment (if SDF)
- [ ] Draft data processing agreements

#### Phase 3: Implementation (Weeks 9-16)
- [ ] Deploy consent management platform
- [ ] Implement data subject request workflows
- [ ] Set up breach detection and notification system
- [ ] Configure audit logging and trail
- [ ] Implement data retention policies

#### Phase 4: Operationalize (Ongoing)
- [ ] Staff training and awareness programs
- [ ] Regular DPIA reviews
- [ ] Periodic compliance audits
- [ ] Update processes for regulatory changes
- [ ] Maintain Board registration (Consent Managers)

#### Technology Stack Recommendations:
| Component | Solution |
|-----------|----------|
| Consent Management | UCCMP Platform |
| Breach Detection | SIEM + AI Monitoring |
| Audit Trail | Immutable Logging |
| Data Mapping | Automated Discovery |
| Encryption | Post-Quantum Encryption |`,
  },
  general: {
    keywords: ['what is', 'tell me', 'explain', 'dpdp', 'overview', 'about', 'introduction', 'act'],
    title: 'DPDP Act 2023 Overview',
    sections: ['Overview'],
    content: `## Digital Personal Data Protection Act, 2023 — Overview

### India's Comprehensive Data Privacy Framework

The **DPDP Act, 2023** was passed by the Indian Parliament on **August 11, 2023**, and received Presidential assent on **August 12, 2023**.

#### Key Statistics:
| Aspect | Detail |
|--------|--------|
| Total Sections | 44 |
| Schedule Items | 1 (Penalties) |
| Languages Supported | 22 (Eighth Schedule) |
| Maximum Penalty | ₹250 Crore |
| Data Protection Board | New regulatory body |

#### Core Principles:
1. **Lawfulness** — Data must be processed for a lawful purpose
2. **Purpose Limitation** — Only for the stated purpose
3. **Data Minimization** — Collect only what's necessary
4. **Accuracy** — Keep data accurate and up-to-date
5. **Storage Limitation** — Don't retain beyond the purpose
6. **Security** — Implement reasonable security safeguards

#### Applicability:
- Digital personal data processed **within India**
- Digital personal data processed **outside India** if related to offering goods/services in India
- **Exemptions:** Personal/domestic use, publicly available data, legal proceedings

#### Key Entities:
- **Data Principal** — The individual whose data is processed
- **Data Fiduciary** — The entity determining purpose and means of processing
- **Data Processor** — Entity processing data on behalf of the Fiduciary
- **Consent Manager** — Registered entity managing consent on behalf of Data Principals`,
  },
}

// Smart response generator
function generateResponse(query) {
  const q = query.toLowerCase()
  let bestMatch = null
  let bestScore = 0

  for (const [key, topic] of Object.entries(DPDP_KNOWLEDGE)) {
    let score = 0
    for (const kw of topic.keywords) {
      if (q.includes(kw.toLowerCase())) score += 3
    }
    // Partial word matching
    const words = q.split(/\s+/)
    for (const w of words) {
      for (const kw of topic.keywords) {
        if (kw.toLowerCase().includes(w) && w.length > 3) score += 1
      }
    }
    if (score > bestScore) { bestScore = score; bestMatch = topic }
  }

  // Fallback to general if no strong match
  if (!bestMatch || bestScore < 2) bestMatch = DPDP_KNOWLEDGE.general

  return {
    answer: bestMatch.content,
    sections: bestMatch.sections,
    title: bestMatch.title,
    source: 'DPDP Act 2023 — UCCMP Internal Knowledge Base',
    confidence: Math.min(98, 70 + bestScore * 4),
  }
}

// ================================================================
// MARKDOWN RENDERER (lightweight, no dependencies)
// ================================================================
function renderMarkdown(text) {
  if (!text) return null
  const lines = text.split('\n')
  const elements = []
  let inTable = false, tableRows = [], inCode = false, codeLines = [], codeLang = ''
  let inChecklist = false, checkItems = []
  let inBlockquote = false, bqLines = []

  const flushTable = () => {
    if (tableRows.length < 2) return
    const headers = tableRows[0].split('|').filter(c => c.trim())
    const rows = tableRows.slice(2).map(r => r.split('|').filter(c => c.trim()))
    elements.push(
      <div key={`t${elements.length}`} style={{ overflowX: 'auto', margin: '12px 0' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 12 }}>
          <thead>
            <tr>{headers.map((h, i) => (
              <th key={i} style={{ padding: '8px 12px', borderBottom: '2px solid rgba(59,130,246,0.3)', textAlign: 'left', color: '#3b82f6', fontWeight: 700, fontSize: 11 }}>{h.trim()}</th>
            ))}</tr>
          </thead>
          <tbody>{rows.map((row, ri) => (
            <tr key={ri} style={{ background: ri % 2 ? 'rgba(255,255,255,0.02)' : 'transparent' }}>
              {row.map((cell, ci) => (
                <td key={ci} style={{ padding: '6px 12px', borderBottom: '1px solid rgba(255,255,255,0.05)', fontSize: 12 }}>
                  {renderInline(cell.trim())}
                </td>
              ))}
            </tr>
          ))}</tbody>
        </table>
      </div>
    )
    tableRows = []
    inTable = false
  }

  const flushCode = () => {
    elements.push(
      <div key={`c${elements.length}`} style={{ margin: '12px 0', borderRadius: 8, overflow: 'hidden', border: '1px solid rgba(255,255,255,0.08)' }}>
        <div style={{ background: 'rgba(0,0,0,0.3)', padding: '6px 12px', fontSize: 10, color: '#8b9cc5', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span>{codeLang || 'code'}</span>
        </div>
        <pre style={{ margin: 0, padding: '12px 16px', background: 'rgba(0,0,0,0.2)', fontSize: 12, lineHeight: 1.6, overflowX: 'auto', color: '#e2e8f0' }}>
          {codeLines.join('\n')}
        </pre>
      </div>
    )
    codeLines = []
    codeLang = ''
    inCode = false
  }

  const flushBlockquote = () => {
    elements.push(
      <div key={`bq${elements.length}`} style={{
        margin: '12px 0', padding: '12px 16px', borderLeft: '3px solid #f59e0b',
        background: 'rgba(245,158,11,0.08)', borderRadius: '0 8px 8px 0', fontSize: 12, lineHeight: 1.6
      }}>
        {bqLines.map((l, i) => <div key={i}>{renderInline(l)}</div>)}
      </div>
    )
    bqLines = []
    inBlockquote = false
  }

  const flushChecklist = () => {
    elements.push(
      <div key={`cl${elements.length}`} style={{ margin: '8px 0' }}>
        {checkItems.map((item, i) => (
          <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 8, padding: '3px 0', fontSize: 12 }}>
            <div style={{
              width: 16, height: 16, borderRadius: 4, flexShrink: 0,
              border: `1.5px solid ${item.checked ? '#22c55e' : 'rgba(255,255,255,0.2)'}`,
              background: item.checked ? 'rgba(34,197,94,0.15)' : 'transparent',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
            }}>
              {item.checked && <Check size={10} color="#22c55e" />}
            </div>
            <span style={{ color: item.checked ? '#22c55e' : 'inherit' }}>{renderInline(item.text)}</span>
          </div>
        ))}
      </div>
    )
    checkItems = []
    inChecklist = false
  }

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i]

    // Code blocks
    if (line.trim().startsWith('```')) {
      if (inCode) { flushCode() }
      else { inCode = true; codeLang = line.trim().slice(3) }
      continue
    }
    if (inCode) { codeLines.push(line); continue }

    // Table
    if (line.includes('|') && line.trim().startsWith('|')) {
      if (!inTable) { if (inBlockquote) flushBlockquote(); if (inChecklist) flushChecklist(); inTable = true }
      if (!/^[\s|:-]+$/.test(line)) tableRows.push(line)
      else tableRows.push(line) // separator row
      continue
    } else if (inTable) { flushTable() }

    // Blockquote
    if (line.trim().startsWith('>')) {
      if (!inBlockquote) { if (inChecklist) flushChecklist(); inBlockquote = true }
      bqLines.push(line.trim().slice(1).trim())
      continue
    } else if (inBlockquote) { flushBlockquote() }

    // Checklist
    if (/^- \[(x| )\] /.test(line.trim())) {
      if (!inChecklist) inChecklist = true
      const checked = line.includes('[x]')
      checkItems.push({ checked, text: line.replace(/^- \[.?\] /, '').trim() })
      continue
    } else if (inChecklist) { flushChecklist() }

    // Headers
    if (line.startsWith('### ')) {
      elements.push(<h4 key={`h${i}`} style={{ fontSize: 14, fontWeight: 700, color: '#a78bfa', margin: '16px 0 6px', display: 'flex', alignItems: 'center', gap: 6 }}><Hash size={12} />{line.slice(4)}</h4>)
      continue
    }
    if (line.startsWith('## ')) {
      elements.push(<h3 key={`h${i}`} style={{ fontSize: 16, fontWeight: 800, color: '#f0f4ff', margin: '20px 0 8px', borderBottom: '1px solid rgba(255,255,255,0.06)', paddingBottom: 8 }}>{line.slice(3)}</h3>)
      continue
    }

    // List items
    if (/^\d+\. /.test(line.trim())) {
      const num = line.trim().match(/^(\d+)\./)[1]
      const text = line.trim().replace(/^\d+\. /, '')
      elements.push(
        <div key={`li${i}`} style={{ display: 'flex', gap: 8, padding: '3px 0', fontSize: 12.5, lineHeight: 1.6 }}>
          <span style={{ color: '#3b82f6', fontWeight: 700, minWidth: 18, flexShrink: 0 }}>{num}.</span>
          <span>{renderInline(text)}</span>
        </div>
      )
      continue
    }
    if (line.trim().startsWith('- ') || line.trim().startsWith('• ')) {
      elements.push(
        <div key={`ul${i}`} style={{ display: 'flex', gap: 8, padding: '2px 0 2px 4px', fontSize: 12.5, lineHeight: 1.6 }}>
          <span style={{ color: '#22c55e', flexShrink: 0 }}>●</span>
          <span>{renderInline(line.trim().slice(2))}</span>
        </div>
      )
      continue
    }

    // Empty line
    if (!line.trim()) {
      elements.push(<div key={`sp${i}`} style={{ height: 6 }} />)
      continue
    }

    // Normal paragraph
    elements.push(<p key={`p${i}`} style={{ fontSize: 13, lineHeight: 1.7, margin: '4px 0' }}>{renderInline(line)}</p>)
  }

  // Flush remaining
  if (inTable) flushTable()
  if (inCode) flushCode()
  if (inBlockquote) flushBlockquote()
  if (inChecklist) flushChecklist()

  return elements
}

function renderInline(text) {
  // Bold, italic, code, strikethrough
  const parts = []
  let remaining = text
  let key = 0
  const regex = /(\*\*(.+?)\*\*)|(`(.+?)`)|(\*(.+?)\*)|(\[(.+?)\])/g
  let lastIndex = 0
  let match

  while ((match = regex.exec(text)) !== null) {
    if (match.index > lastIndex) {
      parts.push(<span key={key++}>{text.slice(lastIndex, match.index)}</span>)
    }
    if (match[1]) { // bold
      parts.push(<strong key={key++} style={{ fontWeight: 700, color: '#f0f4ff' }}>{match[2]}</strong>)
    } else if (match[3]) { // code
      parts.push(<code key={key++} style={{ background: 'rgba(139,92,246,0.15)', color: '#a78bfa', padding: '1px 6px', borderRadius: 4, fontSize: '0.9em', fontFamily: 'monospace' }}>{match[4]}</code>)
    } else if (match[5]) { // italic
      parts.push(<em key={key++} style={{ fontStyle: 'italic', color: '#8b9cc5' }}>{match[6]}</em>)
    }
    lastIndex = match.index + match[0].length
  }
  if (lastIndex < text.length) {
    parts.push(<span key={key++}>{text.slice(lastIndex)}</span>)
  }
  return parts.length > 0 ? parts : text
}

export { generateResponse, renderMarkdown, renderInline }
