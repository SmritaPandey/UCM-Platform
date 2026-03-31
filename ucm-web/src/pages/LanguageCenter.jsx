import React, { useState } from 'react'
import { Globe, CheckCircle2, Type, Mic } from 'lucide-react'

const ALL_LANGUAGES = [
  { code: 'en', name: 'English', native: 'English', script: 'Latin', rtl: false, stt: true, nmt: true },
  { code: 'hi', name: 'Hindi', native: 'हिन्दी', script: 'Devanagari', rtl: false, stt: true, nmt: true },
  { code: 'bn', name: 'Bengali', native: 'বাংলা', script: 'Bengali', rtl: false, stt: true, nmt: true },
  { code: 'te', name: 'Telugu', native: 'తెలుగు', script: 'Telugu', rtl: false, stt: true, nmt: true },
  { code: 'mr', name: 'Marathi', native: 'मराठी', script: 'Devanagari', rtl: false, stt: true, nmt: true },
  { code: 'ta', name: 'Tamil', native: 'தமிழ்', script: 'Tamil', rtl: false, stt: true, nmt: true },
  { code: 'gu', name: 'Gujarati', native: 'ગુજરાતી', script: 'Gujarati', rtl: false, stt: true, nmt: true },
  { code: 'ur', name: 'Urdu', native: 'اردو', script: 'Nastaliq', rtl: true, stt: true, nmt: true },
  { code: 'kn', name: 'Kannada', native: 'ಕನ್ನಡ', script: 'Kannada', rtl: false, stt: true, nmt: true },
  { code: 'ml', name: 'Malayalam', native: 'മലയാളം', script: 'Malayalam', rtl: false, stt: true, nmt: true },
  { code: 'or', name: 'Odia', native: 'ଓଡ଼ିଆ', script: 'Odia', rtl: false, stt: true, nmt: true },
  { code: 'pa', name: 'Punjabi', native: 'ਪੰਜਾਬੀ', script: 'Gurmukhi', rtl: false, stt: true, nmt: true },
  { code: 'as', name: 'Assamese', native: 'অসমীয়া', script: 'Bengali', rtl: false, stt: false, nmt: true },
  { code: 'mai', name: 'Maithili', native: 'मैथिली', script: 'Devanagari', rtl: false, stt: false, nmt: true },
  { code: 'sat', name: 'Santali', native: 'ᱥᱟᱱᱛᱟᱲᱤ', script: 'Ol Chiki', rtl: false, stt: false, nmt: false },
  { code: 'ks', name: 'Kashmiri', native: 'कॉशुर', script: 'Nastaliq', rtl: true, stt: false, nmt: false },
  { code: 'ne', name: 'Nepali', native: 'नेपाली', script: 'Devanagari', rtl: false, stt: false, nmt: true },
  { code: 'sd', name: 'Sindhi', native: 'سنڌي', script: 'Arabic', rtl: true, stt: false, nmt: false },
  { code: 'kok', name: 'Konkani', native: 'कोंकणी', script: 'Devanagari', rtl: false, stt: false, nmt: false },
  { code: 'doi', name: 'Dogri', native: 'डोगरी', script: 'Devanagari', rtl: false, stt: false, nmt: false },
  { code: 'mni', name: 'Manipuri', native: 'মৈতৈলোন্', script: 'Meetei Mayek', rtl: false, stt: false, nmt: false },
  { code: 'bo', name: 'Bodo', native: 'बड़ो', script: 'Devanagari', rtl: false, stt: false, nmt: false },
  { code: 'sa', name: 'Sanskrit', native: 'संस्कृतम्', script: 'Devanagari', rtl: false, stt: false, nmt: false },
]

export default function LanguageCenter() {
  const [detectionInput, setDetectionInput] = useState('')
  const [detectedLang, setDetectedLang] = useState(null)

  const detectLanguage = () => {
    if (!detectionInput.trim()) return
    // Simple client-side detection demo
    const devanagari = /[\u0900-\u097F]/
    const bengali = /[\u0980-\u09FF]/
    const tamil = /[\u0B80-\u0BFF]/
    const telugu = /[\u0C00-\u0C7F]/

    let lang = 'en'
    if (devanagari.test(detectionInput)) lang = 'hi'
    else if (bengali.test(detectionInput)) lang = 'bn'
    else if (tamil.test(detectionInput)) lang = 'ta'
    else if (telugu.test(detectionInput)) lang = 'te'

    setDetectedLang(ALL_LANGUAGES.find(l => l.code === lang))
  }

  return (
    <div>
      <div className="page-header">
        <h1>Language Center</h1>
        <p>23 supported languages — STT, translation, and language detection for universal accessibility</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card blue animate-in">
          <div className="stat-label">Total Languages</div>
          <div className="stat-value">23</div>
          <div className="stat-change">22 Indian + English</div>
        </div>
        <div className="stat-card green animate-in">
          <div className="stat-label">STT Supported</div>
          <div className="stat-value">{ALL_LANGUAGES.filter(l => l.stt).length}</div>
          <div className="stat-change">Vosk offline models</div>
        </div>
        <div className="stat-card purple animate-in">
          <div className="stat-label">Translation Supported</div>
          <div className="stat-value">{ALL_LANGUAGES.filter(l => l.nmt).length}</div>
          <div className="stat-change">Offline NMT models</div>
        </div>
        <div className="stat-card orange animate-in">
          <div className="stat-label">RTL Languages</div>
          <div className="stat-value">{ALL_LANGUAGES.filter(l => l.rtl).length}</div>
          <div className="stat-change">Urdu, Kashmiri, Sindhi</div>
        </div>
      </div>

      {/* Language Detection */}
      <div className="card animate-in" style={{ marginBottom: 24 }}>
        <div className="card-header">
          <div className="card-title">AI Language Detection</div>
          <span className="badge badge-blue">Offline Engine</span>
        </div>
        <div className="card-body">
          <div className="form-group">
            <label className="form-label">Enter text in any supported language:</label>
            <textarea className="form-input" value={detectionInput} onChange={e => setDetectionInput(e.target.value)} rows={3}
              placeholder="Type or paste text in Hindi, Bengali, Tamil, Telugu, or English..." style={{ resize: 'vertical' }} />
          </div>
          <button className="btn btn-primary" onClick={detectLanguage}>
            <Globe size={16} /> Detect Language
          </button>
          {detectedLang && (
            <div className="glass-card" style={{ marginTop: 16, display: 'flex', alignItems: 'center', gap: 12 }}>
              <CheckCircle2 size={20} style={{ color: 'var(--success-400)' }} />
              <div>
                <div style={{ fontWeight: 600 }}>Detected: {detectedLang.name} ({detectedLang.native})</div>
                <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Script: {detectedLang.script} | RTL: {detectedLang.rtl ? 'Yes' : 'No'}</div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Language Grid */}
      <div className="card animate-in">
        <div className="card-header">
          <div className="card-title">All Supported Languages</div>
        </div>
        <div className="card-body" style={{ padding: 0 }}>
          <div className="table-wrapper" style={{ border: 'none' }}>
            <table>
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Language</th>
                  <th>Native</th>
                  <th>Script</th>
                  <th>RTL</th>
                  <th>Voice (STT)</th>
                  <th>Translation</th>
                </tr>
              </thead>
              <tbody>
                {ALL_LANGUAGES.map(lang => (
                  <tr key={lang.code}>
                    <td><code style={{ fontSize: 11, color: 'var(--primary-400)' }}>{lang.code}</code></td>
                    <td style={{ fontWeight: 500 }}>{lang.name}</td>
                    <td style={{ fontSize: 15 }}>{lang.native}</td>
                    <td><span className="tag">{lang.script}</span></td>
                    <td>{lang.rtl ? <span className="badge badge-yellow">RTL</span> : '—'}</td>
                    <td>
                      {lang.stt
                        ? <span className="badge badge-green"><Mic size={10} /> Active</span>
                        : <span className="badge badge-gray">Pending</span>}
                    </td>
                    <td>
                      {lang.nmt
                        ? <span className="badge badge-green"><Type size={10} /> Active</span>
                        : <span className="badge badge-gray">Pending</span>}
                    </td>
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
