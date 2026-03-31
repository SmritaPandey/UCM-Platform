import React, { useState, useEffect } from 'react'
import { AlertTriangle, Shield, Bell, Clock, CheckCircle2, Eye, Edit, Trash2, Plus, Send, FileText, Download, X, AlertCircle, BarChart3, Users, Building2, Save } from 'lucide-react'

const SEVERITY_COLORS = { CRITICAL:'badge-red', HIGH:'badge-red', MEDIUM:'badge-yellow', LOW:'badge-green' }
const STATUS_COLORS = { DETECTED:'badge-red', ASSESSED:'badge-yellow', REPORTED_TO_DPB:'badge-blue', PRINCIPALS_NOTIFIED:'badge-blue', RESOLVED:'badge-green', CLOSED:'badge-green' }
const LIFECYCLE = ['DETECTED','ASSESSED','REPORTED_TO_DPB','PRINCIPALS_NOTIFIED','RESOLVED']
const DATA_CATEGORIES = ['Personal Identifiers','Financial Data','Health Records','Biometric Data','Children\'s Data','Location Data','Communication Records','Behavioral Data','Employment Data','Authentication Credentials']
const SECTORS = ['BFSI','Healthcare','Telecom','Insurance','E-Commerce','Government','Education','Employment','Fintech','Digital Lending']

// DPDP Section 8 compliance timelines
const DPDP_TIMELINES = {
  REPORT_DPB_HOURS: 72,
  NOTIFY_PRINCIPALS_HOURS: 168,
  REMEDIATION_DAYS: 30
}

export default function BreachNotification() {
  const [breaches, setBreaches] = useState([])
  const [selected, setSelected] = useState(null)
  const [showCreate, setShowCreate] = useState(false)
  const [filter, setFilter] = useState({ severity:'', status:'' })
  const [loading, setLoading] = useState(true)

  const fetchBreaches = () => {
    setLoading(true)
    fetch('/api/v1/breaches').then(r=>r.json()).then(d=>{setBreaches(d);setLoading(false)}).catch(()=>setLoading(false))
  }
  useEffect(fetchBreaches, [])

  const filtered = breaches.filter(b => {
    if (filter.severity && b.severity !== filter.severity) return false
    if (filter.status && b.status !== filter.status) return false
    return true
  })

  const stats = {
    total: breaches.length,
    critical: breaches.filter(b=>b.severity==='CRITICAL').length,
    open: breaches.filter(b=>!['RESOLVED','CLOSED'].includes(b.status)).length,
    resolved: breaches.filter(b=>b.status==='RESOLVED').length,
  }

  const getTimeRemaining = (b) => {
    if (!b.detectedAt || b.status === 'RESOLVED') return null
    const detected = new Date(b.detectedAt)
    const deadline = new Date(detected.getTime() + DPDP_TIMELINES.REPORT_DPB_HOURS * 3600000)
    const now = new Date()
    const hours = Math.round((deadline - now) / 3600000)
    return hours
  }

  // CRUD
  const createBreach = (form) => {
    fetch('/api/v1/breaches',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(form)})
      .then(r=>r.json()).then(()=>{fetchBreaches();setShowCreate(false)})
  }
  const transitionBreach = (incidentId, action) => {
    fetch(`/api/v1/breaches/${incidentId}/${action}`,{method:'POST'})
      .then(r=>r.json()).then(b=>{fetchBreaches();setSelected(b)})
  }
  const deleteBreach = (incidentId) => {
    if (!confirm('Delete this breach record?')) return
    fetch(`/api/v1/breaches/${incidentId}`,{method:'DELETE'}).then(()=>{fetchBreaches();setSelected(null)})
  }

  // Export breach report
  const exportReport = (b) => {
    const now = new Date().toLocaleDateString('en-IN',{day:'2-digit',month:'long',year:'numeric'})
    const html = `<!DOCTYPE html><html><head><title>Breach Incident Report - ${b.incidentId}</title>
<style>@page{size:A4;margin:25mm 20mm}body{font-family:Arial,sans-serif;font-size:12pt;color:#1a1a1a;max-width:210mm;margin:0 auto;padding:20mm}
h1{font-size:18pt;color:#dc2626;border-bottom:3px solid #dc2626;padding-bottom:8px}
h2{font-size:14pt;color:#dc2626;border-left:4px solid #dc2626;padding-left:10px;margin-top:20px}
table{width:100%;border-collapse:collapse;margin:12px 0}th{background:#dc2626;color:#fff;padding:8px 12px;text-align:left}
td{padding:8px 12px;border:1px solid #ddd}tr:nth-child(even){background:#fef2f2}
.header{background:linear-gradient(135deg,#7f1d1d,#dc2626);color:#fff;padding:20px;text-align:center;margin:-20mm -20mm 20px}
.header h1{color:#fff;border:none;font-size:20pt;margin:0}
.urgent{background:#fef2f2;border:2px solid #dc2626;border-radius:6px;padding:12px;margin:12px 0;font-weight:600}
.footer{margin-top:30px;border-top:2px solid #dc2626;padding-top:12px;font-size:9pt;color:#666;text-align:center}</style></head><body>
<div class="header"><p>CONFIDENTIAL — DATA BREACH NOTIFICATION</p><h1>BREACH INCIDENT REPORT</h1><p>${b.incidentId} | ${b.severity} SEVERITY</p></div>
<div class="urgent">⚠️ DPDP Act 2023, Section 8: Data Breach must be reported to the Data Protection Board within 72 hours of detection.</div>
<table>
<tr><th colspan="4" style="text-align:center;font-size:13pt">INCIDENT OVERVIEW</th></tr>
<tr><td><strong>Incident ID</strong></td><td>${b.incidentId}</td><td><strong>Severity</strong></td><td>${b.severity}</td></tr>
<tr><td><strong>Status</strong></td><td>${b.status}</td><td><strong>Affected Count</strong></td><td>${b.affectedCount||'—'}</td></tr>
<tr><td><strong>Detected At</strong></td><td>${b.detectedAt||'—'}</td><td><strong>Reported At</strong></td><td>${b.reportedAt||'—'}</td></tr>
<tr><td><strong>Resolved At</strong></td><td>${b.resolvedAt||'—'}</td><td><strong>Notification Sent</strong></td><td>${b.notificationSent?'Yes':'No'}</td></tr>
</table>
<h2>1. INCIDENT DESCRIPTION</h2><p>${b.description||'—'}</p>
<h2>2. DATA CATEGORIES AFFECTED</h2><p>${b.dataCategories||'—'}</p>
<h2>3. NOTIFICATION TO DATA PROTECTION BOARD</h2>
<p>As per DPDP Act 2023, Section 8, the Data Fiduciary is required to notify the Data Protection Board of India within 72 hours of becoming aware of a personal data breach.</p>
<p><strong>DPB Notification Status:</strong> ${b.status === 'REPORTED_TO_DPB' || b.status === 'PRINCIPALS_NOTIFIED' || b.status === 'RESOLVED' ? '✅ Reported' : '❌ Pending'}</p>
<h2>4. NOTIFICATION TO DATA PRINCIPALS</h2>
<p>The Data Fiduciary must also notify each affected Data Principal about the breach, including the nature of the breach, potential consequences, and mitigation measures taken.</p>
<p><strong>Principal Notification:</strong> ${b.notificationSent ? '✅ Sent' : '❌ Pending'}</p>
<h2>5. REMEDIATION MEASURES</h2>
<p>The organization has ${b.status==='RESOLVED'?'taken':'committed to taking'} the following measures:</p>
<ul><li>Investigation and root cause analysis</li><li>Containment and eradication of breach source</li><li>System patches and security hardening</li><li>Affected parties notification via ${b.notificationMode||'Multi-channel'}</li><li>Post-incident review and policy updates</li></ul>
<div class="footer"><p>Generated by UCCMP Breach Management System — ${now}<br>DPDP Act 2023 • Section 8 Compliant • ISO 27001 / 27701</p></div>
</body></html>`
    const w = window.open('','_blank'); w.document.write(html); w.document.close()
    setTimeout(()=>w.print(),500)
  }

  const inputStyle = {width:'100%',padding:'10px 14px',background:'var(--surface-1)',border:'1px solid var(--border)',borderRadius:8,color:'var(--text-primary)',fontSize:13,fontFamily:'Inter,sans-serif'}
  const labelStyle = {fontSize:12,fontWeight:600,color:'var(--text-secondary)',marginBottom:4,display:'block'}

  // Create Modal
  const CreateModal = () => {
    const [form, setForm] = useState({severity:'HIGH',description:'',dataCategories:'',affectedCount:0,fiduciaryId:1,sectorId:1,notificationMode:'EMAIL',notificationLang:'en'})
    const [selCats, setSelCats] = useState([])
    return (
      <div style={{position:'fixed',inset:0,background:'rgba(0,0,0,0.6)',zIndex:200,display:'flex',alignItems:'center',justifyContent:'center'}} onClick={()=>setShowCreate(false)}>
        <div className="card" style={{width:650,maxHeight:'85vh',overflow:'auto'}} onClick={e=>e.stopPropagation()}>
          <div className="card-header" style={{borderBottom:'2px solid var(--danger-500)'}}>
            <div className="card-title" style={{color:'var(--danger-500)'}}><AlertTriangle size={14}/> Report New Data Breach</div>
            <button className="btn btn-sm" onClick={()=>setShowCreate(false)}>✕</button>
          </div>
          <div className="card-body" style={{display:'grid',gap:14}}>
            <div style={{padding:12,background:'rgba(239,68,68,0.1)',borderRadius:8,border:'1px solid var(--danger-500)',fontSize:12}}>
              <AlertTriangle size={12} style={{verticalAlign:'middle',marginRight:4}}/> <strong>DPDP Section 8:</strong> You must report this breach to the Data Protection Board within 72 hours.
            </div>
            <div><label style={labelStyle}>Incident Description *</label><textarea style={{...inputStyle,minHeight:80}} value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Describe the nature of the data breach..."/></div>
            <div style={{display:'grid',gridTemplateColumns:'1fr 1fr 1fr',gap:10}}>
              <div><label style={labelStyle}>Severity *</label><select style={inputStyle} value={form.severity} onChange={e=>setForm({...form,severity:e.target.value})}><option>CRITICAL</option><option>HIGH</option><option>MEDIUM</option><option>LOW</option></select></div>
              <div><label style={labelStyle}>Affected Count</label><input type="number" style={inputStyle} value={form.affectedCount} onChange={e=>setForm({...form,affectedCount:parseInt(e.target.value)||0})}/></div>
              <div><label style={labelStyle}>Sector</label><select style={inputStyle} value={form.sectorId} onChange={e=>setForm({...form,sectorId:parseInt(e.target.value)})}>{SECTORS.map((s,i)=><option key={s} value={i+1}>{s}</option>)}</select></div>
            </div>
            <div>
              <label style={labelStyle}>Data Categories Affected</label>
              <div style={{display:'flex',gap:6,flexWrap:'wrap'}}>
                {DATA_CATEGORIES.map(cat => (
                  <button key={cat} className={`btn btn-sm ${selCats.includes(cat)?'btn-primary':'btn-secondary'}`}
                    onClick={()=>setSelCats(prev=>prev.includes(cat)?prev.filter(c=>c!==cat):[...prev,cat])}>{cat}</button>
                ))}
              </div>
            </div>
            <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
              <div><label style={labelStyle}>Notification Mode</label><select style={inputStyle} value={form.notificationMode} onChange={e=>setForm({...form,notificationMode:e.target.value})}><option>EMAIL</option><option>SMS</option><option>PORTAL</option><option>MULTI_CHANNEL</option></select></div>
              <div><label style={labelStyle}>Language</label><select style={inputStyle} value={form.notificationLang} onChange={e=>setForm({...form,notificationLang:e.target.value})}><option value="en">English</option><option value="hi">Hindi</option><option value="bn">Bengali</option><option value="te">Telugu</option></select></div>
            </div>
            <button className="btn" style={{width:'100%',background:'var(--danger-500)',color:'#fff'}} onClick={()=>createBreach({...form,dataCategories:selCats.join(', ')})} disabled={!form.description}>
              <AlertTriangle size={14}/> Report Breach Incident
            </button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1>Breach Notification Management — DPDP Section 8</h1>
        <p>Data breach detection, assessment, DPB reporting, principal notification, and remediation tracking</p>
      </div>

      {/* Compliance Alert Banner */}
      <div className="glass-card" style={{marginBottom:20,borderColor:'rgba(239,68,68,0.3)',padding:14,display:'flex',alignItems:'center',gap:12}}>
        <AlertTriangle size={20} style={{color:'var(--danger-500)',flexShrink:0}}/>
        <div style={{fontSize:12}}>
          <strong style={{color:'var(--danger-500)'}}>DPDP Act 2023, Section 8 — Mandatory Compliance:</strong>{' '}
          Every Data Fiduciary must notify the Data Protection Board within <strong>72 hours</strong> of becoming aware of a personal data breach.
          Affected Data Principals must also be notified with breach details, consequences, and mitigation measures.
        </div>
      </div>

      {/* Stats */}
      <div style={{display:'grid',gridTemplateColumns:'repeat(4,1fr)',gap:12,marginBottom:20}}>
        {[
          {label:'Total Incidents',value:stats.total,icon:'🚨',color:'var(--danger-500)'},
          {label:'Critical',value:stats.critical,icon:'⚠️',color:'#ef4444'},
          {label:'Open Cases',value:stats.open,icon:'🔓',color:'var(--warning-400)'},
          {label:'Resolved',value:stats.resolved,icon:'✅',color:'var(--success-400)'},
        ].map((s,i)=>(
          <div key={i} className="glass-card" style={{padding:16,textAlign:'center'}}>
            <div style={{fontSize:22}}>{s.icon}</div>
            <div style={{fontFamily:'Outfit',fontSize:24,fontWeight:700,color:s.color}}>{s.value}</div>
            <div style={{fontSize:11,color:'var(--text-muted)'}}>{s.label}</div>
          </div>
        ))}
      </div>

      {/* Filters + Create */}
      <div className="card" style={{marginBottom:16}}>
        <div style={{padding:12,display:'flex',gap:10,alignItems:'center'}}>
          <select value={filter.severity} onChange={e=>setFilter({...filter,severity:e.target.value})} style={{padding:'8px 12px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}>
            <option value="">All Severities</option><option>CRITICAL</option><option>HIGH</option><option>MEDIUM</option><option>LOW</option>
          </select>
          <select value={filter.status} onChange={e=>setFilter({...filter,status:e.target.value})} style={{padding:'8px 12px',background:'var(--surface-3)',border:'1px solid var(--border)',borderRadius:6,color:'var(--text-primary)',fontSize:13}}>
            <option value="">All Status</option>{LIFECYCLE.map(s=><option key={s} value={s}>{s}</option>)}
          </select>
          <div style={{flex:1}}/>
          <button className="btn" style={{background:'var(--danger-500)',color:'#fff'}} onClick={()=>setShowCreate(true)}>
            <AlertTriangle size={13}/> Report Breach
          </button>
        </div>
      </div>

      <div style={{display:'flex',gap:16}}>
        {/* Breach List */}
        <div style={{flex:selected?'0 0 45%':1,transition:'all 0.3s'}}>
          <div className="card">
            <div className="card-header"><div className="card-title">{filtered.length} Breach Incidents</div></div>
            <div className="card-body" style={{padding:0}}>
              {loading ? <div style={{padding:20,textAlign:'center',color:'var(--text-muted)'}}>Loading...</div> :
              filtered.length === 0 ? (
                <div style={{textAlign:'center',padding:40,color:'var(--text-muted)'}}>
                  <Shield size={40} style={{opacity:0.3,marginBottom:10}}/>
                  <div style={{fontSize:14}}>No breach incidents recorded</div>
                  <div style={{fontSize:12,marginTop:4}}>System is operating within compliance parameters</div>
                </div>
              ) :
              <table><thead><tr><th>Incident</th><th>Severity</th><th>Status</th><th>Detected</th><th>Actions</th></tr></thead>
              <tbody>{filtered.map(b => {
                const hrs = getTimeRemaining(b)
                return (
                  <tr key={b.incidentId} style={{cursor:'pointer',background:selected?.incidentId===b.incidentId?'var(--surface-3)':''}} onClick={()=>setSelected(b)}>
                    <td>
                      <div style={{fontWeight:600,fontSize:13}}>{b.incidentId}</div>
                      <div style={{fontSize:10,color:'var(--text-muted)',maxWidth:200,overflow:'hidden',textOverflow:'ellipsis',whiteSpace:'nowrap'}}>{b.description}</div>
                    </td>
                    <td><span className={`badge ${SEVERITY_COLORS[b.severity]}`}>{b.severity}</span></td>
                    <td><span className={`badge ${STATUS_COLORS[b.status]}`}>{b.status?.replace(/_/g,' ')}</span></td>
                    <td style={{fontSize:12}}>{b.detectedAt ? new Date(b.detectedAt).toLocaleDateString() : '—'}</td>
                    <td>
                      <div style={{display:'flex',gap:4}}>
                        <button className="btn btn-sm" onClick={e=>{e.stopPropagation();setSelected(b)}}><Eye size={12}/></button>
                        <button className="btn btn-sm" style={{color:'var(--danger-500)'}} onClick={e=>{e.stopPropagation();deleteBreach(b.incidentId)}}><Trash2 size={12}/></button>
                      </div>
                    </td>
                  </tr>
                )
              })}</tbody></table>}
            </div>
          </div>
        </div>

        {/* Detail Panel */}
        {selected && (
          <div style={{flex:'0 0 53%'}}>
            <div className="card">
              <div className="card-header" style={{borderBottom:'2px solid var(--danger-500)'}}>
                <div>
                  <div className="card-title" style={{color:'var(--danger-500)'}}>{selected.incidentId}</div>
                  <div style={{fontSize:11,color:'var(--text-muted)'}}>Detected: {selected.detectedAt || '—'}</div>
                </div>
                <div style={{display:'flex',gap:6}}>
                  {selected.status==='DETECTED' && <button className="btn btn-sm" style={{background:'var(--danger-500)',color:'#fff'}} onClick={()=>transitionBreach(selected.incidentId,'notify-dpb')}><Send size={12}/> Notify DPB</button>}
                  {(selected.status==='DETECTED'||selected.status==='REPORTED_TO_DPB') && <button className="btn btn-sm btn-primary" onClick={()=>transitionBreach(selected.incidentId,'notify-principals')}><Bell size={12}/> Notify Principals</button>}
                  {selected.status!=='RESOLVED' && <button className="btn btn-sm btn-success" onClick={()=>transitionBreach(selected.incidentId,'resolve')}><CheckCircle2 size={12}/> Resolve</button>}
                  <button className="btn btn-sm" onClick={()=>exportReport(selected)}><Download size={12}/> Report</button>
                  <button className="btn btn-sm" onClick={()=>setSelected(null)}>✕</button>
                </div>
              </div>
              <div className="card-body" style={{maxHeight:550,overflowY:'auto'}}>
                {/* Badges */}
                <div style={{display:'flex',gap:8,flexWrap:'wrap',marginBottom:16}}>
                  <span className={`badge ${SEVERITY_COLORS[selected.severity]}`}>{selected.severity}</span>
                  <span className={`badge ${STATUS_COLORS[selected.status]}`}>{selected.status?.replace(/_/g,' ')}</span>
                  {selected.notificationSent ? <span className="badge badge-green">✅ Notified</span> : <span className="badge badge-red">⏳ Pending Notification</span>}
                  {selected.affectedCount > 0 && <span className="badge badge-yellow">{selected.affectedCount} Affected</span>}
                </div>

                {/* Timeline Warning */}
                {(() => {
                  const hrs = getTimeRemaining(selected)
                  if (hrs === null) return null
                  return (
                    <div style={{padding:12,marginBottom:16,borderRadius:8,background:hrs>24?'rgba(34,197,94,0.1)':hrs>0?'rgba(245,158,11,0.1)':'rgba(239,68,68,0.1)',border:`1px solid ${hrs>24?'var(--success-500)':hrs>0?'var(--warning-400)':'var(--danger-500)'}`,fontSize:12}}>
                      <Clock size={12} style={{verticalAlign:'middle',marginRight:4}}/>
                      <strong>DPB Reporting Deadline:</strong> {hrs > 0 ? `${hrs} hours remaining` : `OVERDUE by ${Math.abs(hrs)} hours`}
                      <div style={{height:6,background:'var(--surface-4)',borderRadius:3,marginTop:8}}>
                        <div style={{width:`${Math.max(0,Math.min(100,(hrs/72)*100))}%`,height:'100%',borderRadius:3,background:hrs>24?'var(--success-500)':hrs>0?'var(--warning-400)':'var(--danger-500)',transition:'width 0.3s'}}/>
                      </div>
                    </div>
                  )
                })()}

                {/* Lifecycle Track */}
                <div style={{marginBottom:20}}>
                  <div style={{fontSize:12,fontWeight:700,marginBottom:8}}>Breach Response Lifecycle</div>
                  <div style={{display:'flex',gap:4}}>
                    {LIFECYCLE.map((s,i)=>(
                      <div key={s} style={{flex:1,padding:'8px 0',textAlign:'center',borderRadius:6,fontSize:10,fontWeight:700,background:selected.status===s?'var(--danger-500)':LIFECYCLE.indexOf(selected.status)>i?'var(--success-500)':'var(--surface-4)',color:selected.status===s||LIFECYCLE.indexOf(selected.status)>i?'#fff':'var(--text-muted)',transition:'all 0.3s'}}>
                        {s.replace(/_/g,' ')}
                      </div>
                    ))}
                  </div>
                </div>

                {/* Description */}
                <div style={{marginBottom:16}}>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:8,color:'var(--danger-500)'}}>🔍 Incident Description</div>
                  <div style={{padding:14,background:'var(--surface-3)',borderRadius:8,fontSize:13,lineHeight:1.7,borderLeft:'3px solid var(--danger-500)'}}>{selected.description || '—'}</div>
                </div>

                {/* Data Categories */}
                <div style={{marginBottom:16}}>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:8}}>📁 Data Categories Affected</div>
                  <div style={{display:'flex',gap:6,flexWrap:'wrap'}}>
                    {(selected.dataCategories||'').split(',').filter(Boolean).map((c,i)=>(
                      <span key={i} className="badge badge-red" style={{fontSize:11}}>{c.trim()}</span>
                    ))}
                  </div>
                </div>

                {/* Details Grid */}
                <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10,fontSize:12}}>
                  {[
                    {l:'Detected At',v:selected.detectedAt?new Date(selected.detectedAt).toLocaleString():'—'},
                    {l:'Reported to DPB',v:selected.reportedAt?new Date(selected.reportedAt).toLocaleString():'Pending'},
                    {l:'Resolved At',v:selected.resolvedAt?new Date(selected.resolvedAt).toLocaleString():'Pending'},
                    {l:'Notification Mode',v:selected.notificationMode||'—'},
                    {l:'Notification Language',v:selected.notificationLang||'—'},
                    {l:'Affected Individuals',v:selected.affectedCount||'—'},
                  ].map((m,i)=>(
                    <div key={i} style={{padding:10,background:'var(--surface-3)',borderRadius:6}}>
                      <div style={{color:'var(--text-muted)',marginBottom:4}}>{m.l}</div>
                      <div style={{fontWeight:600}}>{m.v}</div>
                    </div>
                  ))}
                </div>

                {/* DPDP Compliance Checklist */}
                <div style={{marginTop:16}}>
                  <div style={{fontSize:13,fontWeight:700,marginBottom:8}}>✅ DPDP Section 8 Compliance Checklist</div>
                  <div style={{display:'grid',gap:6}}>
                    {[
                      {label:'Breach detected and documented',done:true},
                      {label:'Root cause analysis initiated',done:selected.status!=='DETECTED'},
                      {label:'DPB notified within 72 hours',done:['REPORTED_TO_DPB','PRINCIPALS_NOTIFIED','RESOLVED'].includes(selected.status)},
                      {label:'Affected Data Principals notified',done:['PRINCIPALS_NOTIFIED','RESOLVED'].includes(selected.status)},
                      {label:'Mitigation measures implemented',done:selected.status==='RESOLVED'},
                      {label:'Incident closed and post-mortem completed',done:selected.status==='RESOLVED'},
                    ].map((item,i)=>(
                      <div key={i} style={{padding:8,background:item.done?'rgba(34,197,94,0.08)':'var(--surface-3)',borderRadius:6,display:'flex',alignItems:'center',gap:8,fontSize:12}}>
                        {item.done ? <CheckCircle2 size={14} style={{color:'var(--success-400)'}}/> : <div style={{width:14,height:14,borderRadius:'50%',border:'2px solid var(--border)'}}/>}
                        <span style={{color:item.done?'var(--text-primary)':'var(--text-muted)'}}>{item.label}</span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {showCreate && <CreateModal />}
    </div>
  )
}
