import React, { useState, useEffect } from 'react'
import {
  Settings as SettingsIcon, Save, Globe, Clock, Shield, Database, Eye, Sun, Moon,
  CheckCircle2, AlertTriangle, RefreshCw, Building2, Calendar, Lock, Palette
} from 'lucide-react'

const CATEGORIES = [
  { key: 'GENERAL', label: 'General', icon: <Building2 size={16} />, color: '#3b82f6' },
  { key: 'DISPLAY', label: 'Display', icon: <Palette size={16} />, color: '#8b5cf6' },
  { key: 'DATABASE', label: 'Database', icon: <Database size={16} />, color: '#10b981' },
  { key: 'COMPLIANCE', label: 'Compliance', icon: <Shield size={16} />, color: '#f59e0b' },
  { key: 'SECURITY', label: 'Security', icon: <Lock size={16} />, color: '#ef4444' },
]

const TIMEZONES = [
  'Asia/Kolkata', 'UTC', 'America/New_York', 'America/Chicago', 'America/Los_Angeles',
  'Europe/London', 'Europe/Berlin', 'Asia/Tokyo', 'Asia/Singapore', 'Australia/Sydney',
]

const DATE_FORMATS = ['yyyy-MM-dd', 'dd/MM/yyyy', 'MM/dd/yyyy', 'dd-MMM-yyyy']
const TIME_FORMATS = ['HH:mm:ss', 'hh:mm:ss a', 'HH:mm']

export default function Settings({ onSettingsSaved }) {
  const [settings, setSettings] = useState({})
  const [original, setOriginal] = useState({})
  const [activeTab, setActiveTab] = useState('GENERAL')
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetch('/api/v1/settings')
      .then(r => r.json())
      .then(data => {
        setSettings(data)
        setOriginal(data)
        setLoading(false)
      })
      .catch(() => {
        // Fallback defaults
        const defaults = {
          'org.name': 'UCCMP', 'org.sector': 'ALL',
          'org.description': 'Universal Consent & Compliance Management Platform',
          'display.language': 'en', 'display.dateFormat': 'yyyy-MM-dd',
          'display.timeFormat': 'HH:mm:ss', 'display.timezone': 'Asia/Kolkata',
          'display.theme': 'dark', 'display.pageSize': '25',
          'db.type': 'SQLite', 'db.path': './ucm-data/ucm.db',
          'compliance.framework': 'DPDP_2023', 'compliance.isoStandard': 'ISO_27001',
          'consent.defaultExpiryDays': '365', 'consent.autoAudit': 'true',
          'security.mfaEnabled': 'false', 'security.sessionTimeoutSecs': '3600',
          'security.passwordPolicy': 'STRONG',
        }
        setSettings(defaults)
        setOriginal(defaults)
        setLoading(false)
      })
  }, [])

  const hasChanges = JSON.stringify(settings) !== JSON.stringify(original)

  const handleSave = async () => {
    setSaving(true)
    try {
      const res = await fetch('/api/v1/settings', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...settings, _updatedBy: 'admin' }),
      })
      if (res.ok) {
        const updated = await res.json()
        setSettings(updated)
        setOriginal(updated)
        setSaved(true)
        setTimeout(() => setSaved(false), 3000)
        if (onSettingsSaved) onSettingsSaved(updated)
      }
    } catch (e) {
      console.error('Failed to save settings:', e)
    }
    setSaving(false)
  }

  const update = (key, value) => setSettings(prev => ({ ...prev, [key]: value }))

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', padding: 60 }}>
        <RefreshCw size={24} className="spin" style={{ color: 'var(--primary-400)' }} />
      </div>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1>Settings & Configuration</h1>
        <p>Centralized platform configuration — changes apply globally across all modules</p>
      </div>

      {/* Save Bar */}
      <div className="card" style={{ marginBottom: 16 }}>
        <div style={{ padding: '10px 16px', display: 'flex', alignItems: 'center', gap: 12 }}>
          <SettingsIcon size={18} style={{ color: 'var(--primary-400)' }} />
          <span style={{ flex: 1, fontSize: 13, color: 'var(--text-secondary)' }}>
            {hasChanges ? '⚠ You have unsaved changes' : '✓ All settings are up to date'}
          </span>
          {saved && (
            <span className="badge badge-green" style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
              <CheckCircle2 size={12} /> Saved Successfully
            </span>
          )}
          <button
            className={`btn ${hasChanges ? 'btn-primary' : 'btn-secondary'}`}
            onClick={handleSave}
            disabled={!hasChanges || saving}
          >
            <Save size={14} /> {saving ? 'Saving...' : 'Save All Settings'}
          </button>
        </div>
      </div>

      {/* Tab Navigation */}
      <div style={{ display: 'flex', gap: 6, marginBottom: 20, flexWrap: 'wrap' }}>
        {CATEGORIES.map(cat => (
          <button
            key={cat.key}
            className={`btn btn-sm ${activeTab === cat.key ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setActiveTab(cat.key)}
            style={{
              display: 'flex', alignItems: 'center', gap: 6,
              borderColor: activeTab === cat.key ? cat.color : undefined,
            }}
          >
            {cat.icon} {cat.label}
          </button>
        ))}
      </div>

      {/* GENERAL */}
      {activeTab === 'GENERAL' && (
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Building2 size={14} /> General Settings</div>
          </div>
          <div className="card-body" style={{ display: 'grid', gap: 16 }}>
            <div className="form-group">
              <label className="form-label">Organization Name</label>
              <input className="form-input" value={settings['org.name'] || ''} onChange={e => update('org.name', e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">Platform Description</label>
              <input className="form-input" value={settings['org.description'] || ''} onChange={e => update('org.description', e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">Default Sector</label>
              <select className="form-input form-select" value={settings['org.sector'] || 'ALL'} onChange={e => update('org.sector', e.target.value)}>
                <option value="ALL">All Sectors</option>
                <option value="BFSI">Banking & Finance</option>
                <option value="HEALTHCARE">Healthcare</option>
                <option value="TELECOM">Telecommunications</option>
                <option value="ECOMMERCE">E-Commerce</option>
                <option value="GOVERNMENT">Government</option>
                <option value="EDUCATION">Education</option>
                <option value="INSURANCE">Insurance</option>
                <option value="FINTECH">Fintech</option>
              </select>
            </div>
          </div>
        </div>
      )}

      {/* DISPLAY */}
      {activeTab === 'DISPLAY' && (
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Palette size={14} /> Display Settings</div>
          </div>
          <div className="card-body" style={{ display: 'grid', gap: 20 }}>
            {/* Theme Toggle */}
            <div className="form-group">
              <label className="form-label" style={{ marginBottom: 10 }}>Theme</label>
              <div style={{ display: 'flex', gap: 12 }}>
                {[
                  { value: 'dark', label: 'Dark', icon: <Moon size={18} />, desc: 'Dark background, light text' },
                  { value: 'light', label: 'Light', icon: <Sun size={18} />, desc: 'Light background, dark text' },
                ].map(opt => (
                  <div
                    key={opt.value}
                    onClick={() => update('display.theme', opt.value)}
                    style={{
                      flex: 1, cursor: 'pointer', borderRadius: 'var(--radius-lg)',
                      border: `2px solid ${settings['display.theme'] === opt.value ? 'var(--primary-500)' : 'var(--border-color)'}`,
                      background: settings['display.theme'] === opt.value ? 'rgba(59,130,246,0.08)' : 'var(--surface-2)',
                      padding: 20, textAlign: 'center', transition: 'all 0.2s',
                    }}
                  >
                    <div style={{
                      width: 48, height: 48, borderRadius: '50%', margin: '0 auto 10px',
                      display: 'flex', alignItems: 'center', justifyContent: 'center',
                      background: opt.value === 'dark' ? '#1a1a2e' : '#f8fafc',
                      border: `2px solid ${opt.value === 'dark' ? '#334155' : '#e2e8f0'}`,
                      color: opt.value === 'dark' ? '#e2e8f0' : '#1e293b',
                    }}>
                      {opt.icon}
                    </div>
                    <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 4, color: 'var(--text-primary)' }}>{opt.label}</div>
                    <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>{opt.desc}</div>
                    {settings['display.theme'] === opt.value && (
                      <div style={{ marginTop: 8 }}>
                        <span className="badge badge-blue">Active</span>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label"><Globe size={12} /> Default Language</label>
                <select className="form-input form-select" value={settings['display.language'] || 'en'}
                  onChange={e => update('display.language', e.target.value)}>
                  <option value="en">English</option>
                  <option value="hi">हिन्दी (Hindi)</option>
                  <option value="bn">বাংলা (Bengali)</option>
                  <option value="te">తెలుగు (Telugu)</option>
                  <option value="ta">தமிழ் (Tamil)</option>
                  <option value="mr">मराठी (Marathi)</option>
                  <option value="gu">ગુજરાતી (Gujarati)</option>
                  <option value="kn">ಕನ್ನಡ (Kannada)</option>
                  <option value="ml">മലയാളം (Malayalam)</option>
                  <option value="pa">ਪੰਜਾਬੀ (Punjabi)</option>
                  <option value="ur">اردو (Urdu)</option>
                  <option value="or">ଓଡ଼ିଆ (Odia)</option>
                  <option value="as">অসমীয়া (Assamese)</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label"><Clock size={12} /> Timezone</label>
                <select className="form-input form-select" value={settings['display.timezone'] || 'Asia/Kolkata'}
                  onChange={e => update('display.timezone', e.target.value)}>
                  {TIMEZONES.map(tz => <option key={tz} value={tz}>{tz}</option>)}
                </select>
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label"><Calendar size={12} /> Date Format</label>
                <select className="form-input form-select" value={settings['display.dateFormat'] || 'yyyy-MM-dd'}
                  onChange={e => update('display.dateFormat', e.target.value)}>
                  {DATE_FORMATS.map(f => <option key={f} value={f}>{f}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label"><Clock size={12} /> Time Format</label>
                <select className="form-input form-select" value={settings['display.timeFormat'] || 'HH:mm:ss'}
                  onChange={e => update('display.timeFormat', e.target.value)}>
                  {TIME_FORMATS.map(f => <option key={f} value={f}>{f}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Page Size</label>
                <select className="form-input form-select" value={settings['display.pageSize'] || '25'}
                  onChange={e => update('display.pageSize', e.target.value)}>
                  {['10', '25', '50', '100'].map(n => <option key={n} value={n}>{n} rows</option>)}
                </select>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* DATABASE */}
      {activeTab === 'DATABASE' && (
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Database size={14} /> Database Settings</div>
            <span className="badge badge-green">Connected</span>
          </div>
          <div className="card-body" style={{ display: 'grid', gap: 16 }}>
            <div className="glass-card" style={{ padding: 14, display: 'flex', alignItems: 'center', gap: 12 }}>
              <AlertTriangle size={16} style={{ color: 'var(--warning-400)', flexShrink: 0 }} />
              <span style={{ fontSize: 12, color: 'var(--text-secondary)' }}>
                Database settings are read-only in the UI. Modify <code>application.yml</code> to change database configuration.
              </span>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label">Database Type</label>
                <input className="form-input" value={settings['db.type'] || 'SQLite'} disabled
                  style={{ opacity: 0.6 }} />
              </div>
              <div className="form-group">
                <label className="form-label">Database Path</label>
                <input className="form-input" value={settings['db.path'] || './ucm-data/ucm.db'} disabled
                  style={{ opacity: 0.6 }} />
              </div>
            </div>
          </div>
        </div>
      )}

      {/* COMPLIANCE */}
      {activeTab === 'COMPLIANCE' && (
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Shield size={14} /> Compliance Settings</div>
          </div>
          <div className="card-body" style={{ display: 'grid', gap: 16 }}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label">Compliance Framework</label>
                <select className="form-input form-select" value={settings['compliance.framework'] || 'DPDP_2023'}
                  onChange={e => update('compliance.framework', e.target.value)}>
                  <option value="DPDP_2023">DPDP Act 2023</option>
                  <option value="GDPR">GDPR</option>
                  <option value="CCPA">CCPA</option>
                  <option value="DPDP_GDPR">DPDP + GDPR Combined</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">ISO Standard</label>
                <select className="form-input form-select" value={settings['compliance.isoStandard'] || 'ISO_27001'}
                  onChange={e => update('compliance.isoStandard', e.target.value)}>
                  <option value="ISO_27001">ISO 27001</option>
                  <option value="ISO_27701">ISO 27701</option>
                  <option value="ISO_31000">ISO 31000</option>
                  <option value="ISO_27001_27701">ISO 27001 + 27701</option>
                </select>
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label">Default Consent Expiry (Days)</label>
                <input className="form-input" type="number" value={settings['consent.defaultExpiryDays'] || '365'}
                  onChange={e => update('consent.defaultExpiryDays', e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Auto Audit Trail</label>
                <select className="form-input form-select" value={settings['consent.autoAudit'] || 'true'}
                  onChange={e => update('consent.autoAudit', e.target.value)}>
                  <option value="true">Enabled — Log every consent change</option>
                  <option value="false">Disabled</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* SECURITY */}
      {activeTab === 'SECURITY' && (
        <div className="card animate-in">
          <div className="card-header">
            <div className="card-title"><Lock size={14} /> Security Settings</div>
          </div>
          <div className="card-body" style={{ display: 'grid', gap: 16 }}>
            <div className="form-group">
              <label className="form-label">Multi-Factor Authentication</label>
              <div style={{ display: 'flex', gap: 12 }}>
                {['true', 'false'].map(val => (
                  <div key={val} onClick={() => update('security.mfaEnabled', val)}
                    style={{
                      flex: 1, cursor: 'pointer', borderRadius: 'var(--radius-lg)',
                      border: `2px solid ${settings['security.mfaEnabled'] === val ? (val === 'true' ? '#22c55e' : '#ef4444') : 'var(--border-color)'}`,
                      background: settings['security.mfaEnabled'] === val ? (val === 'true' ? 'rgba(34,197,94,0.08)' : 'rgba(239,68,68,0.08)') : 'var(--surface-2)',
                      padding: 16, textAlign: 'center', transition: 'all 0.2s',
                    }}>
                    <div style={{ fontWeight: 600, fontSize: 14, color: 'var(--text-primary)' }}>
                      {val === 'true' ? '🔐 Enabled' : '🔓 Disabled'}
                    </div>
                    <div style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 4 }}>
                      {val === 'true' ? 'Require 2FA for all users' : 'Single-factor authentication'}
                    </div>
                  </div>
                ))}
              </div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 }}>
              <div className="form-group">
                <label className="form-label">Session Timeout (seconds)</label>
                <input className="form-input" type="number" value={settings['security.sessionTimeoutSecs'] || '3600'}
                  onChange={e => update('security.sessionTimeoutSecs', e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Password Policy</label>
                <select className="form-input form-select" value={settings['security.passwordPolicy'] || 'STRONG'}
                  onChange={e => update('security.passwordPolicy', e.target.value)}>
                  <option value="BASIC">Basic — 6+ characters</option>
                  <option value="MODERATE">Moderate — 8+ with numbers</option>
                  <option value="STRONG">Strong — 12+ with symbols, numbers, mixed case</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
