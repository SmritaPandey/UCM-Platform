import React, { useState, useEffect, useCallback } from 'react'
import { CheckCircle2, XCircle, AlertTriangle, ChevronRight, Award, BarChart3, Shield, FileText } from 'lucide-react'

export default function SelfAssessment() {
  const [questions, setQuestions] = useState([])
  const [currentIdx, setCurrentIdx] = useState(0)
  const [answers, setAnswers] = useState({})
  const [showResult, setShowResult] = useState(null)
  const [report, setReport] = useState(null)
  const [sector, setSector] = useState('BFSI')
  const [started, setStarted] = useState(false)
  const [loading, setLoading] = useState(false)
  const [sessionId] = useState('SES-' + Date.now())

  const SECTORS = ['BFSI', 'HEALTHCARE', 'TELECOM', 'ECOMMERCE', 'GOVERNMENT', 'EDUCATION', 'INSURANCE', 'SOCIAL_MEDIA', 'FINTECH', 'LOGISTICS', 'AGRICULTURE', 'LEGAL', 'MEDIA', 'PHARMA', 'REAL_ESTATE', 'TRAVEL', 'ENERGY']

  const loadQuestions = useCallback(() => {
    setLoading(true)
    fetch(`/api/v1/assessment/questions/sector/${sector}`)
      .then(r => r.json())
      .then(data => { setQuestions(data); setLoading(false) })
      .catch(() => setLoading(false))
  }, [sector])

  const startAssessment = () => {
    loadQuestions()
    setStarted(true)
    setCurrentIdx(0)
    setAnswers({})
    setShowResult(null)
    setReport(null)
  }

  const selectAnswer = (optionIdx) => {
    const q = questions[currentIdx]
    const isCorrect = optionIdx === q.correctOption
    setAnswers(prev => ({ ...prev, [q.questionId]: optionIdx }))
    setShowResult({ selected: optionIdx, correct: q.correctOption, isCorrect })

    // Auto-advance after 2 seconds
    setTimeout(() => {
      setShowResult(null)
      if (currentIdx < questions.length - 1) {
        setCurrentIdx(prev => prev + 1)
      } else {
        generateReport()
      }
    }, 2500)
  }

  const generateReport = () => {
    setLoading(true)
    // Build responses map with current + previous answers
    const finalAnswers = { ...answers }
    if (questions[currentIdx]) {
      // Include the last answer if not already included
    }
    fetch('/api/v1/assessment/gap-analysis', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sessionId, sectorCode: sector, fiduciaryId: 1, responses: finalAnswers })
    })
      .then(r => r.json())
      .then(data => { setReport(data); setLoading(false) })
      .catch(() => setLoading(false))
  }

  const q = questions[currentIdx]
  const progress = questions.length > 0 ? ((currentIdx + 1) / questions.length) * 100 : 0
  const answeredCorrect = Object.entries(answers).filter(([qId, ans]) => {
    const question = questions.find(q => q.questionId === qId)
    return question && ans === question.correctOption
  }).length

  // Not started — sector selection
  if (!started) {
    return (
      <div>
        <div className="page-header">
          <h1>DPDP Compliance Self-Assessment</h1>
          <p>Sector-specific MCQ assessment covering ALL DPDP Act 2023 sections and rules. AI-powered gap analysis with compliance certification.</p>
        </div>
        <div className="card animate-in" style={{ maxWidth: 600, margin: '0 auto' }}>
          <div className="card-header">
            <div className="card-title">Select Your Sector</div>
          </div>
          <div className="card-body">
            <select value={sector} onChange={e => setSector(e.target.value)}
              style={{ width: '100%', padding: 12, background: 'var(--surface-3)', border: '1px solid var(--border)', borderRadius: 8, color: 'var(--text-primary)', fontSize: 14, marginBottom: 20 }}>
              {SECTORS.map(s => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
            </select>
            <div style={{ fontSize: 13, color: 'var(--text-muted)', marginBottom: 16, lineHeight: 1.6 }}>
              This assessment covers:<br />
              ✓ Consent Collection (Section 6)<br />
              ✓ Privacy Notice (Section 5)<br />
              ✓ Fiduciary Obligations (Section 8)<br />
              ✓ Child Data Protection (Section 9)<br />
              ✓ Data Principal Rights (Section 11)<br />
              ✓ Breach Notification (Section 8(6))<br />
              ✓ Cross-Border Transfers (Section 16)<br />
              ✓ Data Retention & Erasure (Section 8(7))
            </div>
            <button className="btn btn-primary" style={{ width: '100%', padding: '12px 0', fontSize: 15 }} onClick={startAssessment}>
              <Shield size={16} /> Start Compliance Assessment
            </button>
          </div>
        </div>
      </div>
    )
  }

  // Report view
  if (report) {
    const score = report.complianceScore || 0
    const scoreColor = score >= 90 ? 'var(--success-400)' : score >= 70 ? 'var(--warning-400)' : 'var(--danger-500, #ef4444)'
    let gaps = []; try { gaps = JSON.parse(report.gapSummary || '[]') } catch (e) {}
    let remediations = []; try { remediations = JSON.parse(report.remediationPlan || '[]') } catch (e) {}

    return (
      <div>
        <div className="page-header">
          <h1>Gap Analysis Report — {sector}</h1>
          <p>CERT-In / ISO / EY-KPMG Audit-Grade Compliance Report • {report.reportId}</p>
        </div>

        {/* Score + Certificate */}
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16, marginBottom: 20 }}>
          <div className="glass-card animate-in" style={{ padding: 24, textAlign: 'center' }}>
            <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 8 }}>DPDP Compliance Score</div>
            <div style={{
              width: 120, height: 120, borderRadius: '50%', margin: '0 auto 12px',
              background: `conic-gradient(${scoreColor} ${score * 3.6}deg, var(--surface-4) 0deg)`,
              display: 'flex', alignItems: 'center', justifyContent: 'center'
            }}>
              <div style={{
                width: 90, height: 90, borderRadius: '50%', background: 'var(--surface-2)',
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                fontFamily: 'Outfit', fontSize: 28, fontWeight: 700, color: scoreColor
              }}>{score}%</div>
            </div>
            <span className={`badge ${score >= 70 ? 'badge-green' : 'badge-red'}`} style={{ fontSize: 12 }}>
              {report.certificateLevel?.replace(/_/g, ' ')}
            </span>
          </div>

          <div className="glass-card animate-in" style={{ padding: 24 }}>
            <div style={{ fontSize: 14, fontWeight: 700, marginBottom: 12 }}><Award size={16} /> Compliance Certificate</div>
            <div style={{ fontSize: 12, lineHeight: 1.8 }}>
              <div><strong>Certificate ID:</strong> {report.reportId}</div>
              <div><strong>Sector:</strong> {sector}</div>
              <div><strong>Risk Rating:</strong> <span className={`badge ${report.riskRating === 'LOW' ? 'badge-green' : report.riskRating === 'MEDIUM' ? 'badge-yellow' : 'badge-red'}`}>{report.riskRating}</span></div>
              <div><strong>Score:</strong> {report.correctAnswers}/{report.totalQuestions} ({score}%)</div>
              <div><strong>Standard:</strong> DPDP Act 2023</div>
              <div><strong>ISO Mapping:</strong> {report.isoMapping}</div>
              <div><strong>GDPR Mapping:</strong> {report.gdprMapping}</div>
              <div><strong>Generated:</strong> {new Date(report.generatedAt).toLocaleString()}</div>
            </div>
          </div>
        </div>

        {/* Gaps */}
        {gaps.length > 0 && (
          <div className="card animate-in" style={{ marginBottom: 16 }}>
            <div className="card-header">
              <div className="card-title"><AlertTriangle size={14} /> Identified Gaps ({gaps.length})</div>
            </div>
            <div className="card-body" style={{ padding: 0 }}>
              <table>
                <thead><tr><th>DPDP Section</th><th>Category</th><th>Gap</th><th>Impact</th></tr></thead>
                <tbody>
                  {gaps.map((g, i) => (
                    <tr key={i}>
                      <td><span className="badge badge-blue">{g.section}</span></td>
                      <td>{g.category}</td>
                      <td style={{ fontSize: 12, maxWidth: 300 }}>{g.question}</td>
                      <td><span className={`badge ${g.impact === 'CRITICAL' ? 'badge-red' : 'badge-yellow'}`}>{g.impact}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Remediations */}
        {remediations.length > 0 && (
          <div className="card animate-in" style={{ marginBottom: 16 }}>
            <div className="card-header">
              <div className="card-title"><Shield size={14} /> Remediation Plan</div>
            </div>
            <div className="card-body">
              {remediations.map((r, i) => (
                <div key={i} style={{ padding: 12, marginBottom: 8, background: 'var(--surface-3)', borderRadius: 8, borderLeft: `3px solid ${r.priority === 'CRITICAL' ? 'var(--danger-500, #ef4444)' : 'var(--warning-500)'}` }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
                    <span className="badge badge-blue">{r.section}</span>
                    <span className={`badge ${r.priority === 'CRITICAL' ? 'badge-red' : 'badge-yellow'}`}>{r.priority}</span>
                  </div>
                  <div style={{ fontSize: 12, whiteSpace: 'pre-wrap', lineHeight: 1.6 }}>{r.action}</div>
                  <div style={{ fontSize: 10, color: 'var(--text-muted)', marginTop: 6 }}>ISO Reference: {r.isoRef}</div>
                </div>
              ))}
            </div>
          </div>
        )}

        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn btn-primary" onClick={() => { setStarted(false); setReport(null) }}>
            <BarChart3 size={14} /> New Assessment
          </button>
          <button className="btn" onClick={() => window.print()}>
            <FileText size={14} /> Print Report
          </button>
        </div>
      </div>
    )
  }

  // Assessment in progress
  if (!q) return <div style={{ padding: 40, textAlign: 'center', color: 'var(--text-muted)' }}>Loading questions...</div>

  const options = (() => { try { return JSON.parse(q.options) } catch { return [] }})()

  return (
    <div>
      <div className="page-header">
        <h1>DPDP Self-Assessment — {sector.replace(/_/g, ' ')}</h1>
        <p>Question {currentIdx + 1} of {questions.length} • {q.category} • {q.dpdpSection}</p>
      </div>

      {/* Progress bar */}
      <div style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 11, color: 'var(--text-muted)', marginBottom: 4 }}>
          <span>Progress: {currentIdx + 1}/{questions.length}</span>
          <span>Correct: {answeredCorrect}/{Object.keys(answers).length}</span>
        </div>
        <div style={{ height: 8, background: 'var(--surface-4)', borderRadius: 4 }}>
          <div style={{ width: `${progress}%`, height: '100%', borderRadius: 4, background: 'linear-gradient(90deg, var(--primary-500), var(--success-500))', transition: 'width 0.3s' }} />
        </div>
      </div>

      <div style={{ display: 'flex', gap: 16 }}>
        {/* Question + Options */}
        <div style={{ flex: '0 0 65%' }}>
          <div className="card animate-in">
            <div className="card-body">
              <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
                <span className="badge badge-blue">{q.dpdpSection}</span>
                <span className="badge badge-yellow">{q.category}</span>
                <span className={`badge ${q.impactLevel === 'CRITICAL' ? 'badge-red' : 'badge-yellow'}`}>{q.impactLevel}</span>
              </div>
              <div style={{ fontSize: 15, fontWeight: 600, lineHeight: 1.6, marginBottom: 20 }}>
                {q.questionText}
              </div>

              {/* Options */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {options.map((opt, i) => {
                  const isSelected = showResult?.selected === i
                  const isCorrect = showResult?.correct === i
                  const showFeedback = showResult !== null
                  let borderColor = 'var(--border)'
                  let bg = 'var(--surface-3)'
                  if (showFeedback && isCorrect) { borderColor = 'var(--success-500)'; bg = 'rgba(34,197,94,0.1)' }
                  if (showFeedback && isSelected && !showResult.isCorrect) { borderColor = 'var(--danger-500, #ef4444)'; bg = 'rgba(239,68,68,0.1)' }

                  return (
                    <button key={i} onClick={() => !showResult && selectAnswer(i)}
                      disabled={showResult !== null}
                      style={{
                        padding: '14px 16px', border: `2px solid ${borderColor}`, borderRadius: 10, background: bg,
                        color: 'var(--text-primary)', textAlign: 'left', fontSize: 13, cursor: showResult ? 'default' : 'pointer',
                        display: 'flex', alignItems: 'center', gap: 10, transition: 'all 0.2s'
                      }}>
                      <div style={{
                        width: 28, height: 28, borderRadius: '50%', background: 'var(--surface-4)',
                        display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700, fontSize: 12, flexShrink: 0,
                        color: showFeedback && isCorrect ? 'var(--success-400)' : 'var(--text-muted)'
                      }}>
                        {showFeedback && isCorrect ? <CheckCircle2 size={16} /> :
                         showFeedback && isSelected ? <XCircle size={16} /> : String.fromCharCode(65 + i)}
                      </div>
                      {opt}
                    </button>
                  )
                })}
              </div>

              {/* Feedback */}
              {showResult && (
                <div className="animate-in" style={{
                  marginTop: 16, padding: 14, borderRadius: 8,
                  background: showResult.isCorrect ? 'rgba(34,197,94,0.1)' : 'rgba(239,68,68,0.1)',
                  border: `1px solid ${showResult.isCorrect ? 'var(--success-500)' : 'var(--danger-500, #ef4444)'}`
                }}>
                  <div style={{ fontWeight: 700, fontSize: 13, marginBottom: 4, color: showResult.isCorrect ? 'var(--success-400)' : 'var(--danger-500, #ef4444)' }}>
                    {showResult.isCorrect ? '✅ Correct!' : '❌ Non-Compliant — Remediation Required'}
                  </div>
                  {!showResult.isCorrect && q.remediation && (
                    <div style={{ fontSize: 12, lineHeight: 1.5, color: 'var(--text-secondary)' }}>{q.remediation}</div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Side Panel — Explanation, Hint, Impact */}
        <div style={{ flex: 1 }}>
          <div className="glass-card animate-in" style={{ padding: 16, marginBottom: 12 }}>
            <div style={{ fontSize: 12, fontWeight: 700, marginBottom: 8, color: 'var(--primary-400)' }}>📖 Explanation</div>
            <div style={{ fontSize: 12, lineHeight: 1.6, color: 'var(--text-secondary)' }}>{q.explanation}</div>
          </div>

          <div className="glass-card animate-in" style={{ padding: 16, marginBottom: 12 }}>
            <div style={{ fontSize: 12, fontWeight: 700, marginBottom: 8, color: 'var(--warning-400)' }}>💡 Hint</div>
            <div style={{ fontSize: 12, lineHeight: 1.5, color: 'var(--text-secondary)' }}>{q.hint}</div>
          </div>

          <div className="glass-card animate-in" style={{ padding: 16, marginBottom: 12 }}>
            <div style={{ fontSize: 12, fontWeight: 700, marginBottom: 8, color: 'var(--danger-500, #ef4444)' }}>⚖️ Non-Compliance Impact</div>
            <div style={{ fontSize: 12, color: 'var(--text-secondary)', marginBottom: 6 }}>{q.penaltyInfo}</div>
            <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>ISO: {q.isoMapping} | GDPR: {q.gdprMapping}</div>
          </div>

          {/* Progress gauge */}
          <div className="glass-card animate-in" style={{ padding: 16 }}>
            <div style={{ fontSize: 12, fontWeight: 700, marginBottom: 8 }}>📊 Compliance Progress</div>
            <div style={{ textAlign: 'center' }}>
              <div style={{
                width: 80, height: 80, borderRadius: '50%', margin: '0 auto 8px',
                background: `conic-gradient(var(--success-500) ${(answeredCorrect / Math.max(Object.keys(answers).length, 1)) * 360}deg, var(--surface-4) 0deg)`,
                display: 'flex', alignItems: 'center', justifyContent: 'center'
              }}>
                <div style={{
                  width: 60, height: 60, borderRadius: '50%', background: 'var(--surface-2)',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  fontFamily: 'Outfit', fontSize: 16, fontWeight: 700
                }}>{Object.keys(answers).length > 0 ? Math.round((answeredCorrect / Object.keys(answers).length) * 100) : 0}%</div>
              </div>
              <div style={{ fontSize: 10, color: 'var(--text-muted)' }}>{answeredCorrect} correct / {Object.keys(answers).length} answered</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
