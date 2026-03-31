import React, { useState, useEffect, useRef, useCallback } from 'react'
import { FileText, Shield, Search, Eye, Edit, Printer, Download, CheckCircle2, Clock, AlertTriangle, Archive, Plus, Trash2, ChevronRight, Award, BarChart3, X, Save, Send, Play, BookOpen, ListChecks, Gauge, RefreshCw } from 'lucide-react'

const STATUS_COLORS = { DRAFT:'badge-yellow', REVIEW:'badge-blue', APPROVED:'badge-green', PUBLISHED:'badge-green', RETIRED:'badge-red', ARCHIVED:'badge-red' }
const STATUS_ICONS = { DRAFT:<Edit size={10}/>, REVIEW:<Clock size={10}/>, APPROVED:<CheckCircle2 size={10}/>, PUBLISHED:<CheckCircle2 size={10}/>, RETIRED:<Archive size={10}/>, ARCHIVED:<Archive size={10}/> }
const LIFECYCLE = ['DRAFT','REVIEW','APPROVED','PUBLISHED','RETIRED']
const TABS = [{id:'policy',label:'Policy',icon:<FileText size={13}/>},{id:'procedures',label:'Procedures',icon:<ListChecks size={13}/>},{id:'controls',label:'Controls',icon:<Shield size={13}/>},{id:'metrics',label:'Metrics',icon:<Gauge size={13}/>},{id:'assessment',label:'Assessment',icon:<Award size={13}/>},{id:'lifecycle',label:'Lifecycle',icon:<RefreshCw size={13}/>}]

// Generate 5 MCQ questions per policy from its content
function generateQuestions(p) {
  const qs = [
    { q:`What is the primary regulatory reference for "${p.title}"?`, opts:[p.dpdpSection,`Section ${Math.floor(Math.random()*15)+1}`,`Section ${Math.floor(Math.random()*15)+1}`,`Section ${Math.floor(Math.random()*15)+1}`], correct:0 },
    { q:`Which ISO standard maps to this policy?`, opts:[p.isoReference,'ISO 9001:2015','ISO 14001:2015','ISO 45001:2018'], correct:0 },
    { q:`What is the risk level assigned to "${p.title}"?`, opts:[p.riskLevel,'LOW','NEGLIGIBLE','UNDEFINED'], correct:0 },
    { q:`Who is the designated owner of this policy?`, opts:[p.owner||'DPDP Compliance Team','IT Department','Legal Team','External Auditor'], correct:0 },
    { q:`What is the current lifecycle status of this policy?`, opts:[p.status,'ARCHIVED','SUPERSEDED','WITHDRAWN'], correct:0 },
  ]
  // Shuffle options (except keeping track of correct answer)
  return qs.map(q => {
    const correctAns = q.opts[q.correct]
    const shuffled = [...q.opts].sort(() => Math.random() - 0.5)
    return { ...q, opts: shuffled, correct: shuffled.indexOf(correctAns) }
  })
}

// Big 4 / CERT-IN style HTML export
function generateExportHTML(p, format) {
  const now = new Date().toLocaleDateString('en-IN', { day:'2-digit', month:'long', year:'numeric' })
  const lines = (text) => (text||'').split('\n').map(l => `<p style="margin:2px 0;font-size:12pt;font-family:Arial,sans-serif;line-height:1.8">${l}</p>`).join('')
  const html = `<!DOCTYPE html><html><head><title>${p.title}</title>
<style>
@page{size:A4;margin:25mm 20mm}
body{font-family:Arial,sans-serif;font-size:12pt;color:#1a1a1a;line-height:1.6;max-width:210mm;margin:0 auto;padding:20mm}
h1{font-size:18pt;color:#1e3a5f;border-bottom:3px solid #1e3a5f;padding-bottom:8px;margin-bottom:16px}
h2{font-size:14pt;color:#1e3a5f;margin-top:20px;border-left:4px solid #1e3a5f;padding-left:10px}
h3{font-size:12pt;color:#2c5282;margin-top:14px}
table{width:100%;border-collapse:collapse;margin:12px 0;font-size:11pt}
th{background:#1e3a5f;color:#fff;padding:8px 12px;text-align:left;font-weight:600}
td{padding:8px 12px;border:1px solid #ddd}
tr:nth-child(even){background:#f7fafc}
.header-strip{background:linear-gradient(135deg,#1e3a5f,#2c5282);color:#fff;padding:20px 24px;margin:-20mm -20mm 20px;text-align:center}
.header-strip h1{color:#fff;border:none;font-size:22pt;margin:0}
.header-strip p{margin:4px 0;font-size:10pt;opacity:0.9}
.stamp{display:inline-block;border:2px solid #c53030;color:#c53030;padding:4px 16px;font-weight:700;font-size:10pt;transform:rotate(-5deg);margin:8px}
.footer{margin-top:30px;border-top:2px solid #1e3a5f;padding-top:12px;font-size:9pt;color:#666;text-align:center}
.sig-block{display:flex;justify-content:space-between;margin-top:40px;padding-top:20px;border-top:1px solid #ddd}
.sig-box{text-align:center;width:30%}
.sig-line{border-top:1px solid #333;margin-top:40px;padding-top:4px;font-size:10pt}
</style></head><body>
<div class="header-strip">
<p>CONFIDENTIAL — FOR AUTHORIZED PERSONNEL ONLY</p>
<h1>${p.title}</h1>
<p>Document Reference: ${p.policyId} | Version: ${p.version} | Classification: ${p.riskLevel} RISK</p>
</div>
<table>
<tr><th colspan="4" style="text-align:center;font-size:13pt">DOCUMENT CONTROL</th></tr>
<tr><td><strong>Document ID</strong></td><td>${p.policyId}</td><td><strong>Version</strong></td><td>${p.version}.0</td></tr>
<tr><td><strong>Category</strong></td><td>${p.category}</td><td><strong>Sector</strong></td><td>${p.sectorCode}</td></tr>
<tr><td><strong>DPDP Section</strong></td><td>${p.dpdpSection}</td><td><strong>ISO Reference</strong></td><td>${p.isoReference}</td></tr>
<tr><td><strong>Owner</strong></td><td>${p.owner||'—'}</td><td><strong>Reviewer</strong></td><td>${p.reviewer||'—'}</td></tr>
<tr><td><strong>Approved By</strong></td><td>${p.approvedBy||'—'}</td><td><strong>Status</strong></td><td>${p.status}</td></tr>
<tr><td><strong>Effective Date</strong></td><td>${p.effectiveDate?new Date(p.effectiveDate).toLocaleDateString():'—'}</td><td><strong>Review Date</strong></td><td>${p.reviewDate?new Date(p.reviewDate).toLocaleDateString():'—'}</td></tr>
</table>
<h2>1. EXECUTIVE SUMMARY</h2>
${lines(p.contentParameterized)}
<h2>2. POLICY STATEMENT</h2>
${lines(p.contentFormatted)}
<h2>3. IMPLEMENTATION PROCEDURES</h2>
${lines(p.procedures)}
<h2>4. CONTROL FRAMEWORK</h2>
${lines(p.controls)}
<h2>5. COMPLIANCE METRICS & KPIs</h2>
${lines(p.metrics)}
<h2>6. REVISION HISTORY</h2>
<table><tr><th>Version</th><th>Date</th><th>Author</th><th>Description</th></tr>
<tr><td>1.0</td><td>${p.effectiveDate?new Date(p.effectiveDate).toLocaleDateString():'—'}</td><td>${p.owner||'—'}</td><td>Initial release</td></tr></table>
<div class="sig-block">
<div class="sig-box"><div class="sig-line">Prepared By: ${p.owner||'—'}</div></div>
<div class="sig-box"><div class="sig-line">Reviewed By: ${p.reviewer||'—'}</div></div>
<div class="sig-box"><div class="sig-line">Approved By: ${p.approvedBy||'—'}</div></div>
</div>
<div class="footer">
<p>This document is the property of the Organization. Unauthorized reproduction or distribution is prohibited.</p>
<p>Generated by UCCMP Policy Engine — ${now} | DPDP Act 2023 Compliant | ${p.isoReference}</p>
</div>
</body></html>`
  if (format === 'csv') {
    const rows = [['Field','Value'],['Policy ID',p.policyId],['Title',p.title],['Sector',p.sectorCode],['Category',p.category],['DPDP Section',p.dpdpSection],['ISO Reference',p.isoReference],['Status',p.status],['Risk Level',p.riskLevel],['Owner',p.owner||''],['Reviewer',p.reviewer||''],['Approved By',p.approvedBy||'']]
    const csv = rows.map(r => r.map(c => `"${c}"`).join(',')).join('\n')
    const blob = new Blob([csv], {type:'text/csv'})
    const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = `${p.policyId}_export.csv`; a.click()
    return
  }
  const w = window.open('','_blank')
  w.document.write(html)
  w.document.close()
  if (format === 'pdf') setTimeout(() => w.print(), 500)
}

// Draw pie chart on canvas
function drawPieChart(canvas, data) {
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const w = canvas.width, h = canvas.height, cx = w/2, cy = h/2, r = Math.min(w,h)/2 - 20
  ctx.clearRect(0,0,w,h)
  const total = data.reduce((s,d) => s+d.value, 0)
  if (total === 0) return
  let startAngle = -Math.PI/2
  const colors = ['#22c55e','#f59e0b','#ef4444','#3b82f6','#8b5cf6']
  data.forEach((d,i) => {
    const slice = (d.value/total) * Math.PI * 2
    ctx.beginPath(); ctx.moveTo(cx,cy); ctx.arc(cx,cy,r,startAngle,startAngle+slice); ctx.closePath()
    ctx.fillStyle = colors[i%colors.length]; ctx.fill()
    // Label
    const mid = startAngle + slice/2
    const lx = cx + (r*0.65)*Math.cos(mid), ly = cy + (r*0.65)*Math.sin(mid)
    if (d.value > 0) { ctx.fillStyle='#fff'; ctx.font='bold 11px Arial'; ctx.textAlign='center'; ctx.fillText(`${Math.round(d.value/total*100)}%`,lx,ly) }
    startAngle += slice
  })
}

// Draw bar chart on canvas
function drawBarChart(canvas, data) {
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const w = canvas.width, h = canvas.height
  ctx.clearRect(0,0,w,h)
  const max = Math.max(...data.map(d=>d.value),100)
  const barW = Math.min(40, (w-40)/data.length - 8)
  const colors = ['#3b82f6','#22c55e','#f59e0b','#8b5cf6','#ef4444','#06b6d4','#ec4899']
  data.forEach((d,i) => {
    const x = 30 + i*(barW+8)
    const barH = (d.value/max)*(h-50)
    ctx.fillStyle = colors[i%colors.length]
    ctx.fillRect(x, h-30-barH, barW, barH)
    ctx.fillStyle = 'var(--text-muted)'; ctx.font = '9px Arial'; ctx.textAlign = 'center'
    ctx.fillText(d.value+'%', x+barW/2, h-30-barH-6)
    // Truncated label
    const label = d.label.length > 8 ? d.label.substring(0,7)+'..' : d.label
    ctx.fillText(label, x+barW/2, h-14)
  })
}

export default function PolicyDashboard() {
  const [policies, setPolicies] = useState([])
  const [selected, setSelected] = useState(null)
  const [filter, setFilter] = useState({ sector:'', category:'', status:'', search:'' })
  const [loading, setLoading] = useState(true)
  const [tab, setTab] = useState('policy')
  const [showCreate, setShowCreate] = useState(false)
  const [editForm, setEditForm] = useState(null)
  // Assessment state
  const [assessState, setAssessState] = useState(null) // {questions, current, answers, done, score}
  // Sector report card
  const [reportCard, setReportCard] = useState(null) // {sector, policies, scores}
  const [assessResults, setAssessResults] = useState({}) // policyId -> {score, total, answers}
  const pieRef = useRef(null)
  const barRef = useRef(null)

  const fetchPolicies = () => {
    setLoading(true)
    fetch('/api/v1/policies').then(r=>r.json()).then(d=>{setPolicies(d);setLoading(false)}).catch(()=>setLoading(false))
  }
  useEffect(fetchPolicies, [])

  const filtered = policies.filter(p => {
    if (filter.sector && p.sectorCode !== filter.sector && p.sectorCode !== 'ALL') return false
    if (filter.category && p.category !== filter.category) return false
    if (filter.status && p.status !== filter.status) return false
    if (filter.search && !p.title.toLowerCase().includes(filter.search.toLowerCase())) return false
    return true
  })

  const stats = {
    total: policies.length,
    published: policies.filter(p=>p.status==='PUBLISHED').length,
    draft: policies.filter(p=>p.status==='DRAFT').length,
    sectors: [...new Set(policies.map(p=>p.sectorCode))].length,
  }
  const categories = [...new Set(policies.map(p=>p.category))]
  const sectors = [...new Set(policies.map(p=>p.sectorCode))]

  // CRUD handlers
  const createPolicy = (form) => {
    fetch('/api/v1/policies',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(form)})
      .then(r=>r.json()).then(()=>{fetchPolicies();setShowCreate(false)})
  }
  const updatePolicy = (policyId, form) => {
    fetch(`/api/v1/policies/${policyId}`,{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(form)})
      .then(r=>r.json()).then(p=>{fetchPolicies();setSelected(p);setEditForm(null)})
  }
  const deletePolicy = (policyId) => {
    if (!confirm('Archive this policy?')) return
    fetch(`/api/v1/policies/${policyId}`,{method:'DELETE'}).then(()=>{fetchPolicies();setSelected(null)})
  }
  const transitionPolicy = (policyId, action) => {
    fetch(`/api/v1/policies/${policyId}/${action}`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({approver:'DPO'})})
      .then(r=>r.json()).then(p=>{fetchPolicies();setSelected(p)})
  }

  // Assessment
  const startAssessment = (p) => {
    const questions = generateQuestions(p)
    setAssessState({ policyId:p.policyId, questions, current:0, answers:{}, done:false, score:0, showResult:null })
    setTab('assessment')
  }
  const answerQuestion = (optIdx) => {
    if (!assessState || assessState.showResult !== null) return
    const q = assessState.questions[assessState.current]
    const isCorrect = optIdx === q.correct
    const newAnswers = {...assessState.answers, [assessState.current]: optIdx}
    const newScore = assessState.score + (isCorrect ? 1 : 0)
    setAssessState({...assessState, answers:newAnswers, score:newScore, showResult:{selected:optIdx, correct:q.correct, isCorrect}})
    setTimeout(() => {
      if (assessState.current < assessState.questions.length - 1) {
        setAssessState(prev => ({...prev, current:prev.current+1, showResult:null}))
      } else {
        const finalScore = Math.round((newScore/assessState.questions.length)*100)
        setAssessState(prev => ({...prev, done:true, showResult:null}))
        setAssessResults(prev => ({...prev, [assessState.policyId]: {score:finalScore, total:assessState.questions.length, correct:newScore}}))
      }
    }, 1500)
  }

  // Sector Report Card
  const showSectorReport = (sectorCode) => {
    const sectorPolicies = policies.filter(p => p.sectorCode === sectorCode || p.sectorCode === 'ALL')
    const scores = sectorPolicies.map(p => ({
      policyId: p.policyId, title: p.title,
      score: assessResults[p.policyId]?.score ?? null,
      assessed: !!assessResults[p.policyId]
    }))
    setReportCard({ sector: sectorCode, policies: sectorPolicies, scores })
    setTimeout(() => {
      const assessed = scores.filter(s => s.assessed)
      if (assessed.length > 0) {
        const buckets = [{label:'≥90%',value:assessed.filter(s=>s.score>=90).length},{label:'70-89%',value:assessed.filter(s=>s.score>=70&&s.score<90).length},{label:'50-69%',value:assessed.filter(s=>s.score>=50&&s.score<70).length},{label:'<50%',value:assessed.filter(s=>s.score<50).length}]
        drawPieChart(pieRef.current, buckets)
        drawBarChart(barRef.current, assessed.map(s=>({label:s.policyId.replace('POL-','P'),value:s.score})))
      }
    }, 200)
  }

  const inputStyle = {width:'100%',padding:'10px 14px',background:'var(--surface-1)',border:'1px solid var(--border)',borderRadius:8,color:'var(--text-primary)',fontSize:13,fontFamily:'Inter,sans-serif'}
  const labelStyle = {fontSize:12,fontWeight:600,color:'var(--text-secondary)',marginBottom:4,display:'block'}

  // ===== SECTOR REPORT CARD MODAL =====
  if (reportCard) {
    const assessed = reportCard.scores.filter(s=>s.assessed)
    const avgScore = assessed.length > 0 ? Math.round(assessed.reduce((s,a)=>s+a.score,0)/assessed.length) : 0
    const level = avgScore >= 90 ? 'PLATINUM' : avgScore >= 75 ? 'GOLD' : avgScore >= 60 ? 'SILVER' : 'NEEDS IMPROVEMENT'
    const levelColor = avgScore >= 90 ? 'var(--success-400)' : avgScore >= 75 ? '#fbbf24' : avgScore >= 60 ? '#94a3b8' : 'var(--danger-500)'
    return (
      <div>
        <div className="page-header">
          <h1>Sector Compliance Report Card — {reportCard.sector}</h1>
          <p>Aggregate policy compliance assessment for all applicable policies</p>
        </div>
        <div style={{display:'flex',gap:8,marginBottom:16}}>
          <button className="btn btn-secondary" onClick={()=>setReportCard(null)}>← Back to Policies</button>
          <button className="btn" onClick={()=>{const w=window.open('','_blank');w.document.write(`<html><head><title>Report Card - ${reportCard.sector}</title><style>body{font-family:Arial,sans-serif;font-size:12pt;padding:20mm}h1{color:#1e3a5f}table{width:100%;border-collapse:collapse;margin:12px 0}th{background:#1e3a5f;color:#fff;padding:8px 12px;text-align:left}td{padding:8px 12px;border:1px solid #ddd}tr:nth-child(even){background:#f7fafc}.score{font-weight:700;font-size:14pt}</style></head><body><h1>Sector Compliance Report Card: ${reportCard.sector}</h1><p>Generated: ${new Date().toLocaleDateString()}</p><p>Overall Score: <span class="score">${avgScore}%</span> — ${level}</p><table><tr><th>Policy ID</th><th>Title</th><th>Score</th><th>Status</th></tr>${reportCard.scores.map(s=>`<tr><td>${s.policyId}</td><td>${s.title}</td><td>${s.assessed?s.score+'%':'Not Assessed'}</td><td>${s.assessed?(s.score>=70?'COMPLIANT':'NON-COMPLIANT'):'PENDING'}</td></tr>`).join('')}</table></body></html>`);w.document.close();setTimeout(()=>w.print(),300)}}><Printer size={13}/> Print Report</button>
        </div>

        <div style={{display:'grid',gridTemplateColumns:'1fr 1fr 1fr',gap:16,marginBottom:20}}>
          <div className="glass-card" style={{padding:20,textAlign:'center'}}>
            <div style={{fontSize:11,color:'var(--text-muted)',marginBottom:8}}>Overall Compliance Score</div>
            <div style={{fontFamily:'Outfit',fontSize:42,fontWeight:800,color:levelColor}}>{avgScore}%</div>
            <span className={`badge ${avgScore>=70?'badge-green':'badge-red'}`} style={{fontSize:12}}>{level}</span>
          </div>
          <div className="glass-card" style={{padding:20,textAlign:'center'}}>
            <div style={{fontSize:11,color:'var(--text-muted)',marginBottom:8}}>Compliance Distribution</div>
            <canvas ref={pieRef} width={180} height={180}/>
          </div>
          <div className="glass-card" style={{padding:20,textAlign:'center'}}>
            <div style={{fontSize:11,color:'var(--text-muted)',marginBottom:8}}>Per-Policy Scores</div>
            <canvas ref={barRef} width={280} height={180}/>
          </div>
        </div>

        <div className="card">
          <div className="card-header"><div className="card-title">Policy-wise Compliance</div></div>
          <div className="card-body" style={{padding:0}}>
            <table><thead><tr><th>Policy ID</th><th>Title</th><th>Category</th><th>DPDP Section</th><th>Score</th><th>Level</th></tr></thead>
            <tbody>
              {reportCard.scores.map(s => (
                <tr key={s.policyId}>
                  <td style={{fontSize:12,fontFamily:'monospace'}}>{s.policyId}</td>
                  <td style={{fontWeight:600,fontSize:13}}>{s.title}</td>
                  <td>{reportCard.policies.find(p=>p.policyId===s.policyId)?.category}</td>
                  <td>{reportCard.policies.find(p=>p.policyId===s.policyId)?.dpdpSection}</td>
                  <td>{s.assessed ? <span style={{fontWeight:700,color:s.score>=70?'var(--success-400)':'var(--danger-500)'}}>{s.score}%</span> : <span style={{color:'var(--text-muted)'}}>—</span>}</td>
                  <td>{s.assessed ? <span className={`badge ${s.score>=90?'badge-green':s.score>=70?'badge-yellow':'badge-red'}`}>{s.score>=90?'EXCELLENT':s.score>=70?'COMPLIANT':'NON-COMPLIANT'}</span> : <span className="badge badge-gray">PENDING</span>}</td>
                </tr>
              ))}
            </tbody></table>
          </div>
        </div>
      </div>
    )
  }

  // ===== CREATE MODAL =====
  const CreateModal = () => {
    const [form, setForm] = useState({title:'',sectorCode:'ALL',category:'CONSENT',dpdpSection:'',isoReference:'',contentParameterized:'',contentFormatted:'',procedures:'',controls:'',metrics:'',riskLevel:'MEDIUM'})
    return (
      <div style={{position:'fixed',inset:0,background:'rgba(0,0,0,0.6)',zIndex:200,display:'flex',alignItems:'center',justifyContent:'center'}} onClick={()=>setShowCreate(false)}>
        <div className="card" style={{width:700,maxHeight:'85vh',overflow:'auto'}} onClick={e=>e.stopPropagation()}>
          <div className="card-header"><div className="card-title"><Plus size={14}/> Create New Policy</div><button className="btn btn-sm" onClick={()=>setShowCreate(false)}>✕</button></div>
          <div className="card-body" style={{display:'grid',gap:12}}>
            <div><label style={labelStyle}>Title *</label><input style={inputStyle} value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></div>
            <div style={{display:'grid',gridTemplateColumns:'1fr 1fr 1fr',gap:10}}>
              <div><label style={labelStyle}>Sector</label><select style={inputStyle} value={form.sectorCode} onChange={e=>setForm({...form,sectorCode:e.target.value})}><option value="ALL">ALL</option>{sectors.map(s=><option key={s} value={s}>{s}</option>)}</select></div>
              <div><label style={labelStyle}>Category</label><input style={inputStyle} value={form.category} onChange={e=>setForm({...form,category:e.target.value})}/></div>
              <div><label style={labelStyle}>Risk Level</label><select style={inputStyle} value={form.riskLevel} onChange={e=>setForm({...form,riskLevel:e.target.value})}><option>HIGH</option><option>MEDIUM</option><option>LOW</option></select></div>
            </div>
            <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
              <div><label style={labelStyle}>DPDP Section</label><input style={inputStyle} value={form.dpdpSection} onChange={e=>setForm({...form,dpdpSection:e.target.value})}/></div>
              <div><label style={labelStyle}>ISO Reference</label><input style={inputStyle} value={form.isoReference} onChange={e=>setForm({...form,isoReference:e.target.value})}/></div>
            </div>
            <div><label style={labelStyle}>Policy Statement</label><textarea style={{...inputStyle,minHeight:80}} value={form.contentParameterized} onChange={e=>setForm({...form,contentParameterized:e.target.value})}/></div>
            <div><label style={labelStyle}>Formatted Content</label><textarea style={{...inputStyle,minHeight:80}} value={form.contentFormatted} onChange={e=>setForm({...form,contentFormatted:e.target.value})}/></div>
            <div><label style={labelStyle}>Procedures</label><textarea style={{...inputStyle,minHeight:60}} value={form.procedures} onChange={e=>setForm({...form,procedures:e.target.value})}/></div>
            <div><label style={labelStyle}>Controls</label><textarea style={{...inputStyle,minHeight:60}} value={form.controls} onChange={e=>setForm({...form,controls:e.target.value})}/></div>
            <div><label style={labelStyle}>Metrics</label><textarea style={{...inputStyle,minHeight:60}} value={form.metrics} onChange={e=>setForm({...form,metrics:e.target.value})}/></div>
            <button className="btn btn-primary" style={{width:'100%'}} onClick={()=>createPolicy(form)} disabled={!form.title}><Save size={14}/> Create Policy</button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1>Policy Engine — ISO Lifecycle Management</h1>
        <p>Enterprise-grade policy framework with procedures, controls, metrics, CERT-IN/Big 4 exports, and compliance assessment</p>
      </div>

      {/* Stats */}
      <div style={{display:'grid',gridTemplateColumns:'repeat(4, 1fr)',gap:12,marginBottom:20}}>
        {[{label:'Total Policies',value:stats.total,icon:'📋',color:'var(--primary-400)'},{label:'Published',value:stats.published,icon:'✅',color:'var(--success-400)'},{label:'Draft',value:stats.draft,icon:'📝',color:'var(--warning-400)'},{label:'Sectors',value:stats.sectors,icon:'🏢',color:'var(--info-400, #38bdf8)'}].map((s,i) => (
          <div key={i} className="glass-card" style={{padding:16,textAlign:'center',cursor:'pointer'}} onClick={()=>s.label==='Sectors'&&sectors.length>0&&showSectorReport(sectors[0])}>
            <div style={{fontSize:22}}>{s.icon}</div>
            <div style={{fontFamily:'Outfit',fontSize:24,fontWeight:700,color:s.color}}>{s.value}</div>
            <div style={{fontSize:11,color:'var(--text-muted)'}}>{s.label}</div>
          </div>
        ))}
      </div>

      {/* Sector Report Card Buttons */}
      <div className="card" style={{marginBottom:16}}>
        <div style={{padding:12}}>
          <div style={{fontSize:12,fontWeight:700,marginBottom:8,color:'var(--primary-400)'}}><BarChart3 size={13}/> Sector Report Cards — Click to view aggregate compliance</div>
          <div style={{display:'flex',gap:6,flexWrap:'wrap'}}>
            {sectors.filter(s=>s!=='ALL').map(s => (
              <button key={s} className="btn btn-sm btn-secondary" onClick={()=>showSectorReport(s)}>{s}</button>
            ))}
          </div>
        </div>
      </div>

      {/* Filters + Create */}
      <div className="card" style={{marginBottom:16}}>
        <div style={{padding:12,display:'flex',gap:10,alignItems:'center',flexWrap:'wrap'}}>
          <div style={{position:'relative',flex:1,minWidth:200}}>
            <Search size={14} style={{position:'absolute',left:10,top:10,color:'var(--text-muted)'}}/>
            <input type="text" placeholder="Search policies..." value={filter.search} onChange={e=>setFilter({...filter,search:e.target.value})} style={{width:'100%',padding:'8px 8px 8px 32px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}/>
          </div>
          <select value={filter.sector} onChange={e=>setFilter({...filter,sector:e.target.value})} style={{padding:'8px 12px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}><option value="">All Sectors</option>{sectors.map(s=><option key={s} value={s}>{s}</option>)}</select>
          <select value={filter.category} onChange={e=>setFilter({...filter,category:e.target.value})} style={{padding:'8px 12px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}><option value="">All Categories</option>{categories.map(c=><option key={c} value={c}>{c}</option>)}</select>
          <select value={filter.status} onChange={e=>setFilter({...filter,status:e.target.value})} style={{padding:'8px 12px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}><option value="">All Status</option>{LIFECYCLE.map(s=><option key={s} value={s}>{s}</option>)}</select>
          <button className="btn btn-primary btn-sm" onClick={()=>setShowCreate(true)}><Plus size={13}/> New Policy</button>
        </div>
      </div>

      <div style={{display:'flex',gap:16}}>
        {/* Policy List */}
        <div style={{flex:selected?'0 0 42%':1,transition:'all 0.3s'}}>
          <div className="card">
            <div className="card-header"><div className="card-title">{filtered.length} Policies</div></div>
            <div className="card-body" style={{padding:0}}>
              {loading ? <div style={{padding:20,textAlign:'center',color:'var(--text-muted)'}}>Loading...</div> :
              <table><thead><tr><th>Policy</th><th>Sector</th><th>DPDP</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>{filtered.map(p => (
                <tr key={p.policyId} style={{cursor:'pointer',background:selected?.policyId===p.policyId?'var(--surface-3)':''}} onClick={()=>{setSelected(p);setTab('policy');setAssessState(null)}}>
                  <td style={{fontWeight:600,maxWidth:220}}><div style={{fontSize:13}}>{p.title}</div><div style={{fontSize:10,color:'var(--text-muted)'}}>{p.policyId} • v{p.version}</div></td>
                  <td><span className="badge badge-blue">{p.sectorCode}</span></td>
                  <td style={{fontSize:12}}>{p.dpdpSection}</td>
                  <td><span className={`badge ${STATUS_COLORS[p.status]}`}>{STATUS_ICONS[p.status]} {p.status}</span></td>
                  <td>
                    <div style={{display:'flex',gap:4}}>
                      <button className="btn btn-sm" onClick={e=>{e.stopPropagation();setSelected(p);setTab('policy')}} title="View"><Eye size={12}/></button>
                      <button className="btn btn-sm" onClick={e=>{e.stopPropagation();startAssessment(p)}} title="Assess"><Award size={12}/></button>
                    </div>
                  </td>
                </tr>
              ))}</tbody></table>}
            </div>
          </div>
        </div>

        {/* Detail Panel */}
        {selected && (
          <div style={{flex:'0 0 56%'}}>
            <div className="card">
              {/* Header with actions */}
              <div className="card-header" style={{position:'sticky',top:0,zIndex:5,background:'var(--surface-2)'}}>
                <div>
                  <div className="card-title">{selected.title}</div>
                  <div style={{fontSize:11,color:'var(--text-muted)'}}>{selected.policyId} • {selected.dpdpSection} • {selected.isoReference}</div>
                </div>
                <div style={{display:'flex',gap:6}}>
                  {selected.status==='DRAFT' && <button className="btn btn-sm btn-primary" onClick={()=>transitionPolicy(selected.policyId,'submit-review')}><Send size={12}/> Submit</button>}
                  {selected.status==='REVIEW' && <button className="btn btn-sm btn-success" onClick={()=>transitionPolicy(selected.policyId,'approve')}><CheckCircle2 size={12}/> Approve</button>}
                  {selected.status==='APPROVED' && <button className="btn btn-sm btn-primary" onClick={()=>transitionPolicy(selected.policyId,'publish')}><Play size={12}/> Publish</button>}
                  {selected.status==='PUBLISHED' && <button className="btn btn-sm" style={{background:'var(--danger-500)',color:'#fff'}} onClick={()=>transitionPolicy(selected.policyId,'retire')}><Archive size={12}/> Retire</button>}
                  <button className="btn btn-sm" onClick={()=>generateExportHTML(selected,'pdf')} title="Export PDF"><Download size={13}/> PDF</button>
                  <button className="btn btn-sm" onClick={()=>generateExportHTML(selected,'word')} title="Export Word"><FileText size={13}/> Word</button>
                  <button className="btn btn-sm" onClick={()=>generateExportHTML(selected,'csv')} title="Export CSV">CSV</button>
                  <button className="btn btn-sm" onClick={()=>startAssessment(selected)} title="Assess"><Award size={13}/></button>
                  <button className="btn btn-sm" style={{color:'var(--danger-500)'}} onClick={()=>deletePolicy(selected.policyId)}><Trash2 size={13}/></button>
                  <button className="btn btn-sm" onClick={()=>setSelected(null)}>✕</button>
                </div>
              </div>

              {/* Tabs */}
              <div style={{display:'flex',borderBottom:'1px solid var(--border)',padding:'0 16px'}}>
                {TABS.map(t => (
                  <button key={t.id} onClick={()=>{setTab(t.id);if(t.id==='assessment'&&!assessState)startAssessment(selected)}} style={{display:'flex',alignItems:'center',gap:6,padding:'10px 14px',fontSize:12,fontWeight:tab===t.id?700:500,color:tab===t.id?'var(--primary-400)':'var(--text-muted)',background:'transparent',border:'none',borderBottom:tab===t.id?'2px solid var(--primary-500)':'2px solid transparent',cursor:'pointer',transition:'all 0.2s'}}>{t.icon} {t.label}</button>
                ))}
              </div>

              <div className="card-body" style={{maxHeight:550,overflowY:'auto'}}>
                {/* Badges */}
                <div style={{display:'flex',gap:8,flexWrap:'wrap',marginBottom:16}}>
                  <span className={`badge ${STATUS_COLORS[selected.status]}`}>{selected.status}</span>
                  <span className="badge badge-blue">{selected.sectorCode}</span>
                  <span className="badge badge-yellow">{selected.category}</span>
                  <span className="badge">{selected.riskLevel} Risk</span>
                  {assessResults[selected.policyId] && <span className={`badge ${assessResults[selected.policyId].score>=70?'badge-green':'badge-red'}`}>Assessed: {assessResults[selected.policyId].score}%</span>}
                </div>

                {/* TAB: POLICY */}
                {tab === 'policy' && <>
                  <div style={{marginBottom:20}}>
                    <div style={{fontSize:13,fontWeight:700,marginBottom:8,color:'var(--primary-400)'}}>📐 Parameterized Policy Statement</div>
                    <div style={{padding:14,background:'var(--surface-3)',borderRadius:8,fontSize:13,lineHeight:1.7,borderLeft:'3px solid var(--primary-500)'}}>{selected.contentParameterized}</div>
                  </div>
                  <div>
                    <div style={{fontSize:13,fontWeight:700,marginBottom:8,color:'var(--success-400)'}}>📄 Formatted Policy Document</div>
                    <div style={{padding:16,background:'var(--surface-1)',borderRadius:8,fontSize:12,lineHeight:1.8,whiteSpace:'pre-wrap',border:'1px solid var(--border)'}}>{selected.contentFormatted}</div>
                  </div>
                  <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10,fontSize:12,marginTop:16}}>
                    {[{l:'Owner',v:selected.owner},{l:'Reviewer',v:selected.reviewer},{l:'Approved By',v:selected.approvedBy},{l:'Effective Date',v:selected.effectiveDate?new Date(selected.effectiveDate).toLocaleDateString():'—'}].map((m,i)=>(<div key={i} style={{padding:10,background:'var(--surface-3)',borderRadius:6}}><div style={{color:'var(--text-muted)',marginBottom:4}}>{m.l}</div><div style={{fontWeight:600}}>{m.v||'—'}</div></div>))}
                  </div>
                </>}

                {/* TAB: PROCEDURES */}
                {tab === 'procedures' && <div>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:12,color:'var(--primary-400)'}}>📋 Implementation Procedures</div>
                  {(selected.procedures||'No procedures defined.').split('\n').map((line,i) => (
                    <div key={i} style={{padding:10,marginBottom:6,background:line.startsWith('PROC-')?'var(--surface-3)':'transparent',borderRadius:6,fontSize:13,lineHeight:1.6,borderLeft:line.startsWith('PROC-')?'3px solid var(--primary-500)':'none'}}>
                      {line.startsWith('PROC-') ? <><span style={{fontWeight:700,color:'var(--primary-400)'}}>{line.split(':')[0]}:</span>{line.split(':').slice(1).join(':')}</> : line}
                    </div>
                  ))}
                </div>}

                {/* TAB: CONTROLS */}
                {tab === 'controls' && <div>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:12,color:'var(--success-400)'}}>🛡️ Control Framework</div>
                  {(selected.controls||'No controls defined.').split('\n').map((line,i) => (
                    <div key={i} style={{padding:10,marginBottom:6,background:line.startsWith('CTRL-')?'var(--surface-3)':'transparent',borderRadius:6,fontSize:13,lineHeight:1.6,borderLeft:line.startsWith('CTRL-')?'3px solid var(--success-500)':'none'}}>
                      {line.startsWith('CTRL-') ? <><span style={{fontWeight:700,color:'var(--success-400)'}}>{line.split(':')[0]}:</span>{line.split(':').slice(1).join(':')}</> : line}
                    </div>
                  ))}
                </div>}

                {/* TAB: METRICS */}
                {tab === 'metrics' && <div>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:12,color:'var(--warning-400)'}}>📊 Compliance Metrics & KPIs</div>
                  {(selected.metrics||'No metrics defined.').split('\n').map((line,i) => (
                    <div key={i} style={{padding:10,marginBottom:6,background:line.startsWith('MET-')?'var(--surface-3)':'transparent',borderRadius:6,fontSize:13,lineHeight:1.6,borderLeft:line.startsWith('MET-')?'3px solid var(--warning-500)':'none'}}>
                      {line.startsWith('MET-') ? <><span style={{fontWeight:700,color:'var(--warning-400)'}}>{line.split(':')[0]}:</span>{line.split(':').slice(1).join(':')}</> : line}
                    </div>
                  ))}
                </div>}

                {/* TAB: ASSESSMENT */}
                {tab === 'assessment' && assessState && !assessState.done && <>
                  {(() => { const q = assessState.questions[assessState.current]; return (
                    <div>
                      <div style={{display:'flex',justifyContent:'space-between',fontSize:11,color:'var(--text-muted)',marginBottom:8}}>
                        <span>Question {assessState.current+1} of {assessState.questions.length}</span>
                        <span>Score: {assessState.score}/{Object.keys(assessState.answers).length}</span>
                      </div>
                      <div style={{height:6,background:'var(--surface-4)',borderRadius:3,marginBottom:16}}>
                        <div style={{width:`${((assessState.current+1)/assessState.questions.length)*100}%`,height:'100%',borderRadius:3,background:'linear-gradient(90deg,var(--primary-500),var(--success-500))',transition:'width 0.3s'}}/>
                      </div>
                      <div style={{fontSize:15,fontWeight:600,lineHeight:1.6,marginBottom:20}}>{q.q}</div>
                      <div style={{display:'flex',flexDirection:'column',gap:10}}>
                        {q.opts.map((opt,i) => {
                          const sr = assessState.showResult
                          const isSelected = sr?.selected === i, isCorrect = sr?.correct === i
                          let bg = 'var(--surface-3)', bc = 'var(--border)'
                          if (sr && isCorrect) { bc='var(--success-500)'; bg='rgba(34,197,94,0.1)' }
                          if (sr && isSelected && !sr.isCorrect) { bc='var(--danger-500)'; bg='rgba(239,68,68,0.1)' }
                          return <button key={i} onClick={()=>answerQuestion(i)} disabled={sr!==null} style={{padding:'12px 16px',border:`2px solid ${bc}`,borderRadius:10,background:bg,color:'var(--text-primary)',textAlign:'left',fontSize:13,cursor:sr?'default':'pointer',display:'flex',alignItems:'center',gap:10}}>{String.fromCharCode(65+i)}. {opt}</button>
                        })}
                      </div>
                    </div>
                  )})()}
                </>}

                {/* ASSESSMENT DONE — Certificate */}
                {tab === 'assessment' && assessState?.done && (() => {
                  const score = Math.round((assessState.score/assessState.questions.length)*100)
                  const level = score>=90?'PLATINUM':score>=70?'GOLD':score>=50?'SILVER':'NEEDS IMPROVEMENT'
                  const color = score>=90?'var(--success-400)':score>=70?'#fbbf24':score>=50?'#94a3b8':'var(--danger-500)'
                  return (
                    <div style={{textAlign:'center'}}>
                      <div style={{fontSize:14,fontWeight:700,marginBottom:16}}>Policy Compliance Certificate</div>
                      <div style={{width:120,height:120,borderRadius:'50%',margin:'0 auto 16px',background:`conic-gradient(${color} ${score*3.6}deg, var(--surface-4) 0deg)`,display:'flex',alignItems:'center',justifyContent:'center'}}>
                        <div style={{width:90,height:90,borderRadius:'50%',background:'var(--surface-2)',display:'flex',alignItems:'center',justifyContent:'center',fontFamily:'Outfit',fontSize:28,fontWeight:700,color}}>{score}%</div>
                      </div>
                      <div className={`badge ${score>=70?'badge-green':'badge-red'}`} style={{fontSize:13,marginBottom:16}}>{level}</div>
                      <div style={{fontSize:12,color:'var(--text-secondary)',marginBottom:8}}>Policy: {selected.title}</div>
                      <div style={{fontSize:12,color:'var(--text-secondary)',marginBottom:16}}>Score: {assessState.score}/{assessState.questions.length} correct</div>
                      <div style={{display:'flex',gap:10,justifyContent:'center'}}>
                        <button className="btn btn-primary btn-sm" onClick={()=>startAssessment(selected)}><RefreshCw size={12}/> Retake</button>
                        <button className="btn btn-sm" onClick={()=>{const w=window.open('','_blank');w.document.write(`<html><head><title>Compliance Certificate</title><style>body{font-family:Arial,sans-serif;font-size:12pt;text-align:center;padding:40mm 20mm}h1{color:#1e3a5f;font-size:22pt}h2{color:#2c5282;margin:20px 0}.score{font-size:48pt;font-weight:700;color:${score>=70?'#16a34a':'#dc2626'}}.cert-border{border:3px double #1e3a5f;padding:30px;margin:20px}</style></head><body><div class="cert-border"><h1>POLICY COMPLIANCE CERTIFICATE</h1><h2>${selected.title}</h2><p>Document Reference: ${selected.policyId}</p><div class="score">${score}%</div><p>Compliance Level: <strong>${level}</strong></p><p>DPDP Section: ${selected.dpdpSection} | ISO: ${selected.isoReference}</p><p>Assessment Date: ${new Date().toLocaleDateString('en-IN',{day:'2-digit',month:'long',year:'numeric'})}</p><p style="margin-top:40px;border-top:1px solid #333;padding-top:10px;font-size:10pt">Generated by UCCMP Policy Engine</p></div></body></html>`);w.document.close();setTimeout(()=>w.print(),300)}}><Printer size={12}/> Print Certificate</button>
                      </div>
                    </div>
                  )
                })()}

                {/* TAB: LIFECYCLE */}
                {tab === 'lifecycle' && <div>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:16}}>ISO Policy Lifecycle</div>
                  <div style={{display:'flex',gap:4,marginBottom:20}}>
                    {LIFECYCLE.map((s,i) => (
                      <div key={s} style={{flex:1,padding:'10px 0',textAlign:'center',borderRadius:6,fontSize:11,fontWeight:700,background:selected.status===s?'var(--primary-500)':'var(--surface-4)',color:selected.status===s?'#fff':'var(--text-muted)',opacity:LIFECYCLE.indexOf(selected.status)>=i?1:0.4,transition:'all 0.3s'}}>
                        {s}
                      </div>
                    ))}
                  </div>
                  <div style={{fontSize:12,color:'var(--text-secondary)',lineHeight:1.8}}>
                    <p><strong>Current Status:</strong> {selected.status}</p>
                    <p><strong>Version:</strong> {selected.version}</p>
                    <p><strong>Created:</strong> {selected.createdAt ? new Date(selected.createdAt).toLocaleString() : '—'}</p>
                    <p><strong>Last Updated:</strong> {selected.updatedAt ? new Date(selected.updatedAt).toLocaleString() : '—'}</p>
                    <p><strong>Effective Date:</strong> {selected.effectiveDate ? new Date(selected.effectiveDate).toLocaleDateString() : '—'}</p>
                    <p><strong>Review Date:</strong> {selected.reviewDate ? new Date(selected.reviewDate).toLocaleDateString() : '—'}</p>
                  </div>
                </div>}
              </div>
            </div>
          </div>
        )}
      </div>

      {showCreate && <CreateModal />}
    </div>
  )
}
