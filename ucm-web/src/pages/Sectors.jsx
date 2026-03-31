import React, { useState } from 'react'
import {
  Building2, Shield, Heart, Phone, ShoppingCart, Landmark,
  GraduationCap, Briefcase, Users, TrendingUp, CreditCard,
  Building, Wallet, Zap, Truck, Plane, Tv, Home, Sprout,
  ChevronRight, Search, Plus, Edit, Trash2, Save, X
} from 'lucide-react'

const INITIAL_SECTORS = [
  { id: 1, code: 'BFSI', name: 'Banking, Financial Services & Insurance', desc: 'Banks, NBFCs, insurance, capital markets', risk: 'HIGH', reg: 'RBI / IRDAI / SEBI', icon: Building2, methods: ['TEXT', 'OTP', 'DIGITAL_SIGNATURE', 'EKYC'] },
  { id: 2, code: 'HEALTHCARE', name: 'Healthcare', desc: 'Hospitals, clinics, telemedicine, pharma', risk: 'HIGH', reg: 'NMC / CDSCO', icon: Heart, methods: ['TEXT', 'VOICE', 'DIGITAL_SIGNATURE'] },
  { id: 3, code: 'TELECOM', name: 'Telecommunications', desc: 'Mobile operators, ISPs, OTT', risk: 'HIGH', reg: 'TRAI / DoT', icon: Phone, methods: ['TEXT', 'OTP', 'EKYC', 'VOICE'] },
  { id: 4, code: 'INSURANCE', name: 'Insurance', desc: 'Life, health, motor, general insurance', risk: 'HIGH', reg: 'IRDAI', icon: Shield, methods: ['TEXT', 'OTP', 'DIGITAL_SIGNATURE'] },
  { id: 5, code: 'ECOMMERCE', name: 'E-Commerce', desc: 'Online retail, marketplaces, D2C', risk: 'MEDIUM', reg: 'DPIIT / CCI', icon: ShoppingCart, methods: ['TEXT'] },
  { id: 6, code: 'GOVERNMENT', name: 'Government', desc: 'Central/state services, e-governance', risk: 'HIGH', reg: 'MeitY / DPB', icon: Landmark, methods: ['TEXT', 'VOICE', 'OTP', 'BIOMETRIC', 'EKYC'] },
  { id: 7, code: 'EDUCATION', name: 'Education', desc: 'Schools, universities, ed-tech', risk: 'MEDIUM', reg: 'UGC / AICTE', icon: GraduationCap, methods: ['TEXT', 'VOICE'] },
  { id: 8, code: 'EMPLOYMENT', name: 'Employment & HR', desc: 'Recruitment, HRMS, staffing, gig', risk: 'MEDIUM', reg: 'MoLE', icon: Briefcase, methods: ['TEXT', 'DIGITAL_SIGNATURE'] },
  { id: 9, code: 'SOCIAL_MEDIA', name: 'Social Media', desc: 'Social networks, messaging, content', risk: 'HIGH', reg: 'MeitY / DPB', icon: Users, methods: ['TEXT'] },
  { id: 10, code: 'FINTECH', name: 'Fintech', desc: 'Digital payments, neobanks, crypto', risk: 'HIGH', reg: 'RBI / SEBI', icon: TrendingUp, methods: ['TEXT', 'OTP', 'EKYC', 'DIGITAL_SIGNATURE'] },
  { id: 11, code: 'DIGITAL_LENDING', name: 'Digital Lending', desc: 'Online lending, P2P, BNPL', risk: 'HIGH', reg: 'RBI', icon: CreditCard, methods: ['TEXT', 'OTP', 'EKYC', 'DIGITAL_SIGNATURE'] },
  { id: 12, code: 'NBFC', name: 'NBFC', desc: 'Non-Banking Financial Companies', risk: 'HIGH', reg: 'RBI', icon: Building, methods: ['TEXT', 'OTP', 'EKYC', 'DIGITAL_SIGNATURE'] },
  { id: 13, code: 'PAYMENTS', name: 'Payments', desc: 'UPI, wallets, payment aggregators', risk: 'HIGH', reg: 'RBI / NPCI', icon: Wallet, methods: ['TEXT', 'OTP'] },
  { id: 14, code: 'UTILITIES', name: 'Utilities', desc: 'Electricity, water, gas, municipal', risk: 'LOW', reg: 'State Regulators', icon: Zap, methods: ['TEXT', 'VOICE'] },
  { id: 15, code: 'LOGISTICS', name: 'Logistics', desc: 'Courier, warehousing, supply chain', risk: 'LOW', reg: 'DPIIT', icon: Truck, methods: ['TEXT'] },
  { id: 16, code: 'TRAVEL', name: 'Travel & Hospitality', desc: 'Airlines, hotels, OTAs, ride-sharing', risk: 'MEDIUM', reg: 'MoCA / MoT', icon: Plane, methods: ['TEXT', 'OTP'] },
  { id: 17, code: 'MEDIA_AD', name: 'Media & Advertising', desc: 'Digital advertising, news, OTT', risk: 'MEDIUM', reg: 'MIB / ASCI', icon: Tv, methods: ['TEXT'] },
  { id: 18, code: 'REAL_ESTATE', name: 'Real Estate', desc: 'Property platforms, PropTech, RERA', risk: 'MEDIUM', reg: 'RERA', icon: Home, methods: ['TEXT', 'DIGITAL_SIGNATURE'] },
  { id: 19, code: 'AGRICULTURE', name: 'Agriculture', desc: 'AgriTech, farm data, crop insurance', risk: 'LOW', reg: 'MoAFW', icon: Sprout, methods: ['TEXT', 'VOICE'] },
]

export default function Sectors() {
  const [sectors, setSectors] = useState(INITIAL_SECTORS)
  const [search, setSearch] = useState('')
  const [filterRisk, setFilterRisk] = useState(null)
  const [selectedSector, setSelectedSector] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing] = useState(null)
  const [formData, setFormData] = useState({ code: '', name: '', desc: '', risk: 'MEDIUM', reg: '', methods: 'TEXT' })

  const filtered = sectors.filter(s => {
    const match = s.name.toLowerCase().includes(search.toLowerCase()) || s.code.toLowerCase().includes(search.toLowerCase())
    return match && (!filterRisk || s.risk === filterRisk)
  })

  const openAdd = () => {
    setEditing(null)
    setFormData({ code: '', name: '', desc: '', risk: 'MEDIUM', reg: '', methods: 'TEXT' })
    setShowForm(true)
  }

  const openEdit = (sector) => {
    setEditing(sector)
    setFormData({ code: sector.code, name: sector.name, desc: sector.desc, risk: sector.risk, reg: sector.reg, methods: sector.methods.join(', ') })
    setShowForm(true)
    setSelectedSector(null)
  }

  const handleSave = () => {
    if (!formData.code || !formData.name) return
    const methods = formData.methods.split(',').map(m => m.trim()).filter(Boolean)
    if (editing) {
      setSectors(prev => prev.map(s => s.id === editing.id ? { ...s, ...formData, methods, icon: s.icon } : s))
    } else {
      setSectors(prev => [...prev, { id: Date.now(), code: formData.code.toUpperCase(), name: formData.name, desc: formData.desc, risk: formData.risk, reg: formData.reg, methods, icon: Building2 }])
    }
    setShowForm(false)
  }

  const handleDelete = (sector) => {
    if (confirm(`Delete sector "${sector.name}"?`)) {
      setSectors(prev => prev.filter(s => s.id !== sector.id))
      setSelectedSector(null)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Sector Explorer</h1>
        <p>All {sectors.length} DPDP-regulated sectors with consent configurations — CRUD enabled</p>
      </div>

      {/* Toolbar */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 24, flexWrap: 'wrap' }}>
        <div style={{ flex: 1, minWidth: 240, position: 'relative' }}>
          <Search size={16} style={{ position: 'absolute', left: 14, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="form-input" placeholder="Search sectors..." value={search} onChange={e => setSearch(e.target.value)} style={{ paddingLeft: 38 }} />
        </div>
        <div style={{ display: 'flex', gap: 6 }}>
          {['ALL', 'HIGH', 'MEDIUM', 'LOW'].map(r => (
            <button key={r} className={`btn btn-sm ${(r === 'ALL' && !filterRisk) || filterRisk === r ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setFilterRisk(r === 'ALL' ? null : r)}>
              {r} {r !== 'ALL' && 'Risk'}
            </button>
          ))}
        </div>
        <button className="btn btn-primary btn-sm" onClick={openAdd}>
          <Plus size={14} /> Add Sector
        </button>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <div className="card animate-in" style={{ marginBottom: 20, borderColor: 'var(--primary-500)' }}>
          <div className="card-header">
            <div className="card-title">{editing ? '✏️ Edit Sector' : '➕ Add New Sector'}</div>
            <button className="btn btn-sm" onClick={() => setShowForm(false)}><X size={14} /></button>
          </div>
          <div className="card-body">
            <div style={{ display: 'grid', gridTemplateColumns: '120px 1fr 1fr 1fr', gap: 12 }}>
              <div><label className="form-label">Code</label><input className="form-input" value={formData.code} onChange={e => setFormData({ ...formData, code: e.target.value })} placeholder="PHARMA" /></div>
              <div><label className="form-label">Name</label><input className="form-input" value={formData.name} onChange={e => setFormData({ ...formData, name: e.target.value })} placeholder="Pharmaceutical" /></div>
              <div><label className="form-label">Regulator</label><input className="form-input" value={formData.reg} onChange={e => setFormData({ ...formData, reg: e.target.value })} placeholder="CDSCO" /></div>
              <div><label className="form-label">Risk</label>
                <select className="form-input form-select" value={formData.risk} onChange={e => setFormData({ ...formData, risk: e.target.value })}>
                  <option value="HIGH">HIGH</option><option value="MEDIUM">MEDIUM</option><option value="LOW">LOW</option>
                </select>
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginTop: 12 }}>
              <div><label className="form-label">Description</label><input className="form-input" value={formData.desc} onChange={e => setFormData({ ...formData, desc: e.target.value })} placeholder="Description..." /></div>
              <div><label className="form-label">Methods (comma separated)</label><input className="form-input" value={formData.methods} onChange={e => setFormData({ ...formData, methods: e.target.value })} placeholder="TEXT, OTP, VOICE" /></div>
            </div>
            <button className="btn btn-primary btn-sm" style={{ marginTop: 12 }} onClick={handleSave}>
              <Save size={13} /> {editing ? 'Update' : 'Create'} Sector
            </button>
          </div>
        </div>
      )}

      {/* Sector Grid */}
      <div className="sector-grid">
        {filtered.map((sector) => {
          const Icon = sector.icon
          return (
            <div key={sector.id} className="sector-card animate-in" onClick={() => setSelectedSector(sector)}>
              <div className="sector-card-icon"><Icon size={24} /></div>
              <h3>{sector.name}</h3>
              <p>{sector.desc}</p>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span className={`sector-risk ${sector.risk.toLowerCase()}`}>● {sector.risk} RISK</span>
                <div style={{ display: 'flex', gap: 4 }}>
                  {sector.methods.slice(0, 3).map(m => <span key={m} className="tag">{m}</span>)}
                  {sector.methods.length > 3 && <span className="tag">+{sector.methods.length - 3}</span>}
                </div>
              </div>
              <div style={{ marginTop: 10, fontSize: 11, color: 'var(--text-muted)' }}>Regulatory: {sector.reg}</div>
            </div>
          )
        })}
      </div>

      {/* Detail Modal */}
      {selectedSector && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.7)', backdropFilter: 'blur(8px)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000, padding: 20 }}
          onClick={() => setSelectedSector(null)}>
          <div className="card" style={{ maxWidth: 600, width: '100%', maxHeight: '80vh', overflow: 'auto' }} onClick={e => e.stopPropagation()}>
            <div className="card-header">
              <div>
                <div className="card-title">{selectedSector.name}</div>
                <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 4 }}>{selectedSector.code}</div>
              </div>
              <span className={`badge badge-${selectedSector.risk === 'HIGH' ? 'red' : selectedSector.risk === 'MEDIUM' ? 'yellow' : 'green'}`}>{selectedSector.risk} RISK</span>
            </div>
            <div className="card-body">
              <h4 style={{ marginBottom: 12, fontSize: 14 }}>Consent Capture Methods</h4>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 20 }}>
                {selectedSector.methods.map(m => <span key={m} className="badge badge-blue">{m}</span>)}
              </div>
              <h4 style={{ marginBottom: 12, fontSize: 14 }}>Regulatory Body</h4>
              <p style={{ fontSize: 13, color: 'var(--text-secondary)', marginBottom: 20 }}>{selectedSector.reg}</p>
              <h4 style={{ marginBottom: 12, fontSize: 14 }}>Description</h4>
              <p style={{ fontSize: 13, color: 'var(--text-secondary)', marginBottom: 20 }}>{selectedSector.desc}</p>
              <div style={{ display: 'flex', gap: 12 }}>
                <button className="btn btn-primary btn-sm" onClick={() => openEdit(selectedSector)}><Edit size={13} /> Edit</button>
                <button className="btn btn-danger btn-sm" onClick={() => handleDelete(selectedSector)}><Trash2 size={13} /> Delete</button>
                <button className="btn btn-secondary btn-sm" onClick={() => setSelectedSector(null)}>Close</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
