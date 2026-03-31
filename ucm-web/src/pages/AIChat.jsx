import React, { useState, useRef, useEffect, useCallback } from 'react'
import {
  Send, Bot, User, Mic, MicOff, Copy, Check, ThumbsUp, RefreshCw,
  Sparkles, Trash2, Globe, Search, ArrowDown, BookOpen,
  Bold, Italic, Underline, List, ListOrdered, Table, Code, Quote,
  AlignLeft, AlignCenter, AlignRight, Printer, Save, Download,
  Undo, Redo, Scissors, Clipboard, Settings, HelpCircle, Eye,
  MessageSquare, History, Star, Pin, ChevronDown, ChevronRight,
  Filter, Bookmark, MoreHorizontal, Home, Type, Palette,
  PanelLeftOpen, PanelLeftClose, FileText, Shield, AlertTriangle,
  Scale, Lock, Users, Zap, Hash, Image, Link2
} from 'lucide-react'
import { generateResponse, renderMarkdown } from './AIChatEngine'

/* ================================================================
   VOICE LANGUAGES
   ================================================================ */
const VOICE_LANGS = [
  { code: 'hi-IN', label: '\u0939\u093f\u0928\u094d\u0926\u0940', name: 'Hindi' },
  { code: 'en-IN', label: 'English', name: 'English (IN)' },
  { code: 'bn-IN', label: '\u09ac\u09be\u0982\u09b2\u09be', name: 'Bengali' },
  { code: 'te-IN', label: '\u0c24\u0c46\u0c32\u0c41\u0c17\u0c41', name: 'Telugu' },
  { code: 'ta-IN', label: '\u0ba4\u0bae\u0bbf\u0bb4\u0bcd', name: 'Tamil' },
  { code: 'mr-IN', label: '\u092e\u0930\u093e\u0920\u0940', name: 'Marathi' },
  { code: 'gu-IN', label: '\u0a97\u0ac1\u0a9c\u0ab0\u0abe\u0aa4\u0ac0', name: 'Gujarati' },
  { code: 'kn-IN', label: '\u0c95\u0ca8\u0ccd\u0ca8\u0ca1', name: 'Kannada' },
  { code: 'ml-IN', label: '\u0d2e\u0d32\u0d2f\u0d3e\u0d33\u0d02', name: 'Malayalam' },
  { code: 'pa-IN', label: '\u0a2a\u0a70\u0a1c\u0a3e\u0a2c\u0a40', name: 'Punjabi' },
  { code: 'ur-IN', label: '\u0627\u0631\u062f\u0648', name: 'Urdu' },
  { code: 'or-IN', label: '\u0b13\u0b21\u0b3c\u0b3f\u0b06', name: 'Odia' },
]

/* ================================================================
   RIBBON TABS & TOOLBAR DEFINITIONS
   ================================================================ */
const RIBBON_TABS = [
  { id: 'home', label: 'Home' },
  { id: 'insert', label: 'Insert' },
  { id: 'format', label: 'Format' },
  { id: 'view', label: 'View' },
  { id: 'help', label: 'Help' },
]

/* style helpers reused by many components */
const S = {
  tBtn: {
    display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2,
    padding: '6px 10px', borderRadius: 4, cursor: 'pointer', transition: 'all 0.15s',
    background: 'transparent', border: 'none', color: '#8b9cc5', fontSize: 9,
    minWidth: 48,
  },
  tBtnHov: { background: 'rgba(59,130,246,0.12)' },
  sep: { width: 1, background: 'rgba(255,255,255,0.06)', margin: '4px 6px', alignSelf: 'stretch' },
  grpLabel: { fontSize: 8, color: '#3a4565', textTransform: 'uppercase', letterSpacing: 0.8, textAlign: 'center', marginTop: 2 },
}

/* ================================================================
   KNOWLEDGE MODULE DATA (for sidebar)
   ================================================================ */
const MODULES = [
  { icon: Shield, name: 'Consent Mgmt', desc: 'Section 6-7', color: '#3b82f6', query: 'consent requirements under DPDP' },
  { icon: AlertTriangle, name: 'Breach Notify', desc: 'Section 8(6)', color: '#ef4444', query: 'data breach notification' },
  { icon: Scale, name: 'Penalties', desc: 'Section 33', color: '#f59e0b', query: 'penalties under DPDP Act' },
  { icon: Users, name: 'Child Data', desc: 'Section 9', color: '#22c55e', query: 'child data protections' },
  { icon: FileText, name: 'Data Rights', desc: 'Section 11-14', color: '#8b5cf6', query: 'Data Principal rights' },
  { icon: Lock, name: 'DPO / SDF', desc: 'Section 10', color: '#06b6d4', query: 'DPO appointment requirements' },
  { icon: Globe, name: 'Cross-Border', desc: 'Section 16', color: '#ec4899', query: 'Cross-border data transfer rules' },
  { icon: Zap, name: 'Roadmap', desc: 'All', color: '#14b8a6', query: 'DPDP implementation roadmap' },
]

/* ================================================================
   MAIN COMPONENT — MS WORD STYLE
   ================================================================ */
export default function AIChat() {
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [isListening, setIsListening] = useState(false)
  const [voiceLang, setVoiceLang] = useState('hi-IN')
  const [copied, setCopied] = useState(null)
  const [activeTab, setActiveTab] = useState('home')
  const [sidebarOpen, setSidebarOpen] = useState(true)
  const [sidebarTab, setSidebarTab] = useState('modules') // modules | history | bookmarks
  const [showVoicePicker, setShowVoicePicker] = useState(false)
  const [chatHistory, setChatHistory] = useState([
    { id: 1, title: 'New Conversation', date: 'Today', active: true },
  ])
  const [bookmarkedMsgs, setBookmarkedMsgs] = useState([])
  const [zoom, setZoom] = useState(100)

  const scrollRef = useRef(null)
  const inputRef = useRef(null)
  const recognitionRef = useRef(null)

  // Auto-scroll on new messages
  useEffect(() => {
    if (scrollRef.current) scrollRef.current.scrollTop = scrollRef.current.scrollHeight
  }, [messages, loading])

  /* ---- clipboard ---- */
  const copyMessage = (text, idx) => {
    navigator.clipboard.writeText(text); setCopied(idx)
    setTimeout(() => setCopied(null), 2000)
  }

  /* ---- speech recognition ---- */
  const startListening = useCallback(() => {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition
    if (!SR) { alert('Speech recognition not supported. Use Chrome / Edge.'); return }
    const r = new SR()
    r.continuous = true; r.interimResults = true; r.lang = voiceLang; r.maxAlternatives = 3
    r.onresult = (e) => {
      let f = '', im = ''
      for (let i = 0; i < e.results.length; i++) {
        if (e.results[i].isFinal) f += e.results[i][0].transcript
        else im += e.results[i][0].transcript
      }
      setInput(f + im)
    }
    r.onerror = () => setIsListening(false)
    r.onend = () => setIsListening(false)
    recognitionRef.current = r; r.start(); setIsListening(true)
  }, [voiceLang])

  const stopListening = useCallback(() => {
    if (recognitionRef.current) { recognitionRef.current.stop(); setIsListening(false) }
  }, [])

  /* ---- send message ---- */
  const sendMessage = async (text) => {
    const query = text || input.trim()
    if (!query || loading) return
    setInput(''); if (isListening) stopListening()
    setMessages(prev => [...prev, { role: 'user', content: query, timestamp: new Date() }])
    setLoading(true)
    await new Promise(r => setTimeout(r, 800 + Math.random() * 1200))
    let response
    try {
      const res = await fetch('/api/v1/grc/chatbot', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ query })
      })
      if (res.ok) {
        const data = await res.json()
        response = { answer: data.answer, sections: data.sections || [], source: data.source || 'UCCMP RAG Engine', confidence: data.confidence || 85, title: 'AI Response' }
      } else throw new Error()
    } catch { response = generateResponse(query) }
    setMessages(prev => [...prev, { role: 'assistant', content: response.answer, sections: response.sections, source: response.source, confidence: response.confidence, title: response.title, timestamp: new Date() }])
    setLoading(false)
  }

  const clearChat = () => setMessages([])
  const toggleBookmark = (idx) => {
    setBookmarkedMsgs(prev => prev.includes(idx) ? prev.filter(i => i !== idx) : [...prev, idx])
  }
  const wordCount = messages.reduce((c, m) => c + (m.content || '').split(/\s+/).length, 0)
  const formatTime = (d) => d ? new Date(d).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' }) : ''

  /* ---- toolbar actions ---- */
  const toolbarAction = (action) => {
    const templates = {
      h1: '## ', h2: '### ', h3: '#### ', bold: '**text**', italic: '*text*',
      code: '```\ncode\n```', quote: '> quote', bullets: '- item', numbering: '1. item',
      table: '| Col1 | Col2 |\n|------|------|\n| data | data |',
    }
    if (templates[action]) setInput(prev => prev + templates[action])
  }

  /* ================================================================
     RENDER
     ================================================================ */
  return (
    <div style={{ display: 'flex', flexDirection: 'column', height: 'calc(100vh - 120px)', fontFamily: "'Segoe UI','Inter',system-ui,sans-serif" }}>
      <style>{`
        .ribbon-tab { padding: 6px 16px; cursor: pointer; font-size: 11px; font-weight: 600;
          border: 1px solid transparent; border-bottom: none; border-radius: 4px 4px 0 0;
          background: transparent; color: #5b6a8a; transition: all 0.15s; position: relative; }
        .ribbon-tab:hover { color: #a78bfa; background: rgba(139,92,246,0.06); }
        .ribbon-tab.active { background: rgba(21,29,53,0.95); color: #f0f4ff;
          border-color: rgba(255,255,255,0.08); z-index: 2; }
        .t-btn { display: flex; flex-direction: column; align-items: center; gap: 2px;
          padding: 6px 10px; border-radius: 4px; cursor: pointer; transition: all 0.15s;
          background: transparent; border: none; color: #8b9cc5; font-size: 9px; min-width: 48px; }
        .t-btn:hover { background: rgba(59,130,246,0.12); color: #60a5fa; }
        .t-btn.active-tool { background: rgba(59,130,246,0.15); color: #3b82f6; }
        .sidebar-item { display: flex; align-items: center; gap: 8px; padding: 8px 12px;
          border-radius: 6px; cursor: pointer; transition: all 0.15s; border: 1px solid transparent; }
        .sidebar-item:hover { background: rgba(59,130,246,0.08); border-color: rgba(59,130,246,0.15); }
        .msg-enter { animation: msgIn 0.3s ease-out; }
        @keyframes msgIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
        @keyframes pulse3 { 0%,100% { opacity: .3; } 50% { opacity: 1; } }
        .dot-pulse { animation: pulse3 1.2s ease-in-out infinite; }
        .dot-pulse:nth-child(2) { animation-delay: .2s; }
        .dot-pulse:nth-child(3) { animation-delay: .4s; }
        .mic-glow { animation: micG 1.5s ease-in-out infinite; }
        @keyframes micG { 0%,100% { box-shadow: 0 0 0 0 rgba(239,68,68,.4); } 50% { box-shadow: 0 0 0 10px rgba(239,68,68,0); } }
        .status-section { display: flex; align-items: center; gap: 6px; padding: 0 10px;
          border-right: 1px solid rgba(255,255,255,0.06); font-size: 10px; color: #5b6a8a; }
        .status-section:last-child { border-right: none; }
      `}</style>

      {/* ============ QUICK ACCESS TOOLBAR (Title bar) ============ */}
      <div style={{
        display: 'flex', alignItems: 'center', padding: '4px 12px',
        background: 'linear-gradient(90deg, #1a1f35, #0f1629)',
        borderBottom: '1px solid rgba(255,255,255,0.04)',
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 2, marginRight: 12 }}>
          {[{ I: Save, t: 'Save' }, { I: Undo, t: 'Undo' }, { I: Redo, t: 'Redo' }, { I: Printer, t: 'Print' }].map(({ I, t }, i) => (
            <button key={i} title={t} style={{
              background: 'transparent', border: 'none', cursor: 'pointer',
              padding: 4, borderRadius: 3, color: '#5b6a8a', display: 'flex',
            }}><I size={13} /></button>
          ))}
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, flex: 1, justifyContent: 'center' }}>
          <div style={{
            width: 20, height: 20, borderRadius: 4,
            background: 'linear-gradient(135deg,#FF9933,#fff,#138808)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}><Sparkles size={11} color="#1a1a2e" /></div>
          <span style={{ fontSize: 12, fontWeight: 700, color: '#f0f4ff' }}>QShield AI Assistant</span>
          <span style={{ fontSize: 10, color: '#3a4565' }}>— DPDP Compliance Document</span>
        </div>
        <div style={{ display: 'flex', gap: 4 }}>
          <button onClick={clearChat} title="New Document" style={{
            background: 'transparent', border: 'none', cursor: 'pointer', padding: 4,
            borderRadius: 3, color: '#5b6a8a', display: 'flex', alignItems: 'center', gap: 3, fontSize: 10,
          }}><Trash2 size={12} /> New</button>
          <button title="Settings" style={{
            background: 'transparent', border: 'none', cursor: 'pointer', padding: 4,
            borderRadius: 3, color: '#5b6a8a', display: 'flex',
          }}><Settings size={13} /></button>
        </div>
      </div>

      {/* ============ RIBBON TAB STRIP ============ */}
      <div style={{
        display: 'flex', alignItems: 'flex-end', padding: '0 8px',
        background: 'linear-gradient(180deg, rgba(21,29,53,0.5), rgba(21,29,53,0.8))',
        borderBottom: '1px solid rgba(255,255,255,0.06)',
      }}>
        <div style={{
          width: 32, height: 32, borderRadius: 6, margin: '4px 8px 4px 4px',
          background: 'linear-gradient(135deg,#3b82f6,#8b5cf6)',
          display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer',
          fontSize: 10, fontWeight: 800, color: '#fff',
        }}>QS</div>
        {RIBBON_TABS.map(tab => (
          <button key={tab.id}
            className={`ribbon-tab ${activeTab === tab.id ? 'active' : ''}`}
            onClick={() => setActiveTab(tab.id)}>
            {tab.label}
          </button>
        ))}
      </div>

      {/* ============ RIBBON TOOLBAR ============ */}
      <div style={{
        display: 'flex', alignItems: 'stretch', padding: '6px 12px', gap: 0,
        background: 'rgba(21,29,53,0.95)', borderBottom: '1px solid rgba(255,255,255,0.06)',
        minHeight: 62, flexWrap: 'wrap',
      }}>
        {activeTab === 'home' && (<>
          {/* Clipboard group */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" onClick={() => navigator.clipboard.readText().then(t => setInput(p => p + t))} title="Paste">
                <Clipboard size={16} /><span>Paste</span>
              </button>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
                <button className="t-btn" style={{ padding: '3px 8px' }} title="Cut"><Scissors size={13} /></button>
                <button className="t-btn" style={{ padding: '3px 8px' }} title="Copy"><Copy size={13} /></button>
              </div>
            </div>
            <div style={S.grpLabel}>Clipboard</div>
          </div>
          <div style={S.sep} />

          {/* Font group */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" onClick={() => toolbarAction('bold')} title="Bold (Ctrl+B)"><Bold size={15} /><span>Bold</span></button>
              <button className="t-btn" onClick={() => toolbarAction('italic')} title="Italic (Ctrl+I)"><Italic size={15} /><span>Italic</span></button>
              <button className="t-btn" title="Underline"><Underline size={15} /><span>Underline</span></button>
            </div>
            <div style={S.grpLabel}>Font</div>
          </div>
          <div style={S.sep} />

          {/* Paragraph group */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" onClick={() => toolbarAction('bullets')} title="Bullets"><List size={15} /><span>Bullets</span></button>
              <button className="t-btn" onClick={() => toolbarAction('numbering')} title="Numbering"><ListOrdered size={15} /><span>Number</span></button>
              <button className="t-btn" title="Align Left"><AlignLeft size={15} /><span>Left</span></button>
              <button className="t-btn" title="Center"><AlignCenter size={15} /><span>Center</span></button>
              <button className="t-btn" title="Align Right"><AlignRight size={15} /><span>Right</span></button>
            </div>
            <div style={S.grpLabel}>Paragraph</div>
          </div>
          <div style={S.sep} />

          {/* Editing group */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" title="Find"><Search size={15} /><span>Find</span></button>
              <button className="t-btn" title="Replace"><RefreshCw size={15} /><span>Replace</span></button>
            </div>
            <div style={S.grpLabel}>Editing</div>
          </div>
          <div style={S.sep} />

          {/* Voice Input group */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className={`t-btn ${isListening ? 'active-tool' : ''}`}
                onClick={isListening ? stopListening : startListening} title="Voice Input">
                {isListening ? <MicOff size={15} color="#ef4444" /> : <Mic size={15} color="#FF9933" />}
                <span style={{ color: isListening ? '#ef4444' : undefined }}>{isListening ? 'Stop' : 'Dictate'}</span>
              </button>
              <button className="t-btn" onClick={() => setShowVoicePicker(!showVoicePicker)} title="Voice Language">
                <Globe size={15} />
                <span>{VOICE_LANGS.find(l => l.code === voiceLang)?.label}</span>
              </button>
            </div>
            <div style={S.grpLabel}>{'\ud83c\udfa4'} Voice</div>
          </div>
        </>)}

        {activeTab === 'insert' && (<>
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" onClick={() => toolbarAction('table')} title="Insert Table"><Table size={15} /><span>Table</span></button>
              <button className="t-btn" title="Insert Image"><Image size={15} /><span>Image</span></button>
              <button className="t-btn" title="Insert Link"><Link2 size={15} /><span>Link</span></button>
            </div>
            <div style={S.grpLabel}>Illustrations</div>
          </div>
          <div style={S.sep} />
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn" onClick={() => toolbarAction('h1')} title="Heading 1"><Type size={18} /><span>H1</span></button>
              <button className="t-btn" onClick={() => toolbarAction('h2')} title="Heading 2"><Type size={15} /><span>H2</span></button>
              <button className="t-btn" onClick={() => toolbarAction('h3')} title="Heading 3"><Type size={12} /><span>H3</span></button>
              <button className="t-btn" onClick={() => toolbarAction('code')} title="Code Block"><Code size={15} /><span>Code</span></button>
              <button className="t-btn" onClick={() => toolbarAction('quote')} title="Block Quote"><Quote size={15} /><span>Quote</span></button>
            </div>
            <div style={S.grpLabel}>Text</div>
          </div>
        </>)}

        {activeTab === 'format' && (<>
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn"><AlignLeft size={15} /><span>Left</span></button>
              <button className="t-btn"><AlignCenter size={15} /><span>Center</span></button>
              <button className="t-btn"><AlignRight size={15} /><span>Right</span></button>
            </div>
            <div style={S.grpLabel}>Alignment</div>
          </div>
          <div style={S.sep} />
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn"><Palette size={15} /><span>Theme</span></button>
            </div>
            <div style={S.grpLabel}>Styles</div>
          </div>
        </>)}

        {activeTab === 'view' && (<>
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className={`t-btn ${sidebarOpen ? 'active-tool' : ''}`}
                onClick={() => setSidebarOpen(!sidebarOpen)}>
                {sidebarOpen ? <PanelLeftClose size={15} /> : <PanelLeftOpen size={15} />}
                <span>Sidebar</span>
              </button>
              <button className="t-btn"><Eye size={15} /><span>Reading</span></button>
            </div>
            <div style={S.grpLabel}>Show</div>
          </div>
          <div style={S.sep} />
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1, alignItems: 'center' }}>
              <button className="t-btn" onClick={() => setZoom(z => Math.max(50, z - 10))}>
                <span style={{ fontSize: 14, fontWeight: 800 }}>-</span><span>Out</span>
              </button>
              <span style={{ fontSize: 11, color: '#f0f4ff', minWidth: 36, textAlign: 'center' }}>{zoom}%</span>
              <button className="t-btn" onClick={() => setZoom(z => Math.min(200, z + 10))}>
                <span style={{ fontSize: 14, fontWeight: 800 }}>+</span><span>In</span>
              </button>
            </div>
            <div style={S.grpLabel}>Zoom</div>
          </div>
        </>)}

        {activeTab === 'help' && (<>
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <div style={{ display: 'flex', gap: 1 }}>
              <button className="t-btn"><HelpCircle size={15} /><span>Help</span></button>
              <button className="t-btn"><MessageSquare size={15} /><span>Feedback</span></button>
              <button className="t-btn" onClick={() => sendMessage('Tell me about DPDP Act 2023')}><BookOpen size={15} /><span>DPDP Guide</span></button>
            </div>
            <div style={S.grpLabel}>Assistance</div>
          </div>
        </>)}

        {/* Voice picker popup */}
        {showVoicePicker && (
          <div style={{
            position: 'absolute', top: 130, left: 300, zIndex: 100,
            background: 'rgba(21,29,53,0.98)', border: '1px solid rgba(139,92,246,0.2)',
            borderRadius: 10, padding: 12, display: 'flex', flexWrap: 'wrap', gap: 4,
            boxShadow: '0 8px 32px rgba(0,0,0,0.4)', maxWidth: 340,
          }}>
            <div style={{ width: '100%', fontSize: 10, color: '#8b5cf6', fontWeight: 700, marginBottom: 4 }}>
              {'\ud83c\udfa4'} Select Voice Language
            </div>
            {VOICE_LANGS.map(l => (
              <button key={l.code} onClick={() => { setVoiceLang(l.code); setShowVoicePicker(false) }}
                style={{
                  padding: '4px 10px', fontSize: 11, borderRadius: 6, cursor: 'pointer',
                  background: voiceLang === l.code ? 'rgba(139,92,246,0.2)' : 'rgba(255,255,255,0.03)',
                  border: `1px solid ${voiceLang === l.code ? '#8b5cf6' : 'rgba(255,255,255,0.06)'}`,
                  color: voiceLang === l.code ? '#a78bfa' : '#5b6a8a',
                  fontWeight: voiceLang === l.code ? 700 : 500,
                }}>{l.label}</button>
            ))}
          </div>
        )}
      </div>

      {/* ============ MAIN BODY: SIDEBAR + DOCUMENT ============ */}
      <div style={{ display: 'flex', flex: 1, overflow: 'hidden' }}>

        {/* ---- LEFT SIDEBAR ---- */}
        {sidebarOpen && (
          <div style={{
            width: 240, flexShrink: 0, display: 'flex', flexDirection: 'column',
            borderRight: '1px solid rgba(255,255,255,0.06)',
            background: 'rgba(15,22,41,0.95)',
          }}>
            {/* Sidebar tab strip */}
            <div style={{ display: 'flex', borderBottom: '1px solid rgba(255,255,255,0.06)' }}>
              {[
                { id: 'modules', icon: Shield, label: 'Modules' },
                { id: 'history', icon: History, label: 'History' },
                { id: 'bookmarks', icon: Bookmark, label: 'Saved' },
              ].map(t => (
                <button key={t.id} onClick={() => setSidebarTab(t.id)} style={{
                  flex: 1, padding: '8px 4px', cursor: 'pointer', fontSize: 9, fontWeight: 600,
                  background: sidebarTab === t.id ? 'rgba(59,130,246,0.1)' : 'transparent',
                  border: 'none', borderBottom: sidebarTab === t.id ? '2px solid #3b82f6' : '2px solid transparent',
                  color: sidebarTab === t.id ? '#60a5fa' : '#5b6a8a',
                  display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2,
                }}>
                  <t.icon size={13} />{t.label}
                </button>
              ))}
            </div>

            {/* Sidebar content */}
            <div style={{ flex: 1, overflowY: 'auto', padding: 8 }}>
              {sidebarTab === 'modules' && (
                <>
                  <div style={{ padding: '6px 8px', fontSize: 9, fontWeight: 700, color: '#3a4565', textTransform: 'uppercase', letterSpacing: 1 }}>
                    DPDP Knowledge Modules
                  </div>
                  {MODULES.map((m, i) => (
                    <div key={i} className="sidebar-item" onClick={() => sendMessage(m.query)}>
                      <div style={{
                        width: 28, height: 28, borderRadius: 6, flexShrink: 0,
                        background: `${m.color}15`, display: 'flex', alignItems: 'center', justifyContent: 'center',
                      }}><m.icon size={13} color={m.color} /></div>
                      <div>
                        <div style={{ fontSize: 11, fontWeight: 600, color: '#c4cfee' }}>{m.name}</div>
                        <div style={{ fontSize: 9, color: '#3a4565' }}>{m.desc}</div>
                      </div>
                    </div>
                  ))}
                  <div style={{ marginTop: 12, padding: 10, borderRadius: 8, background: 'rgba(255,153,51,0.06)', border: '1px solid rgba(255,153,51,0.12)' }}>
                    <div style={{ fontSize: 9, fontWeight: 700, color: '#FF9933', marginBottom: 4 }}>{'\ud83c\uddee\ud83c\uddf3'} India-First Platform</div>
                    <div style={{ fontSize: 9, color: '#5b6a8a', lineHeight: 1.5 }}>
                      Voice: 12 Indian languages{'\n'}
                      Knowledge: DPDP Act 2023{'\n'}
                      Quantum-Safe Encrypted
                    </div>
                  </div>
                </>
              )}
              {sidebarTab === 'history' && (
                <>
                  <div style={{ padding: '6px 8px', fontSize: 9, fontWeight: 700, color: '#3a4565', textTransform: 'uppercase', letterSpacing: 1 }}>
                    Conversations
                  </div>
                  {chatHistory.map(h => (
                    <div key={h.id} className="sidebar-item" style={{
                      background: h.active ? 'rgba(59,130,246,0.08)' : undefined,
                      borderColor: h.active ? 'rgba(59,130,246,0.15)' : undefined,
                    }}>
                      <MessageSquare size={13} color={h.active ? '#3b82f6' : '#3a4565'} />
                      <div>
                        <div style={{ fontSize: 11, fontWeight: 600, color: '#c4cfee' }}>{h.title}</div>
                        <div style={{ fontSize: 9, color: '#3a4565' }}>{h.date} • {messages.length} msgs</div>
                      </div>
                    </div>
                  ))}
                </>
              )}
              {sidebarTab === 'bookmarks' && (
                <>
                  <div style={{ padding: '6px 8px', fontSize: 9, fontWeight: 700, color: '#3a4565', textTransform: 'uppercase', letterSpacing: 1 }}>
                    Bookmarked Responses
                  </div>
                  {bookmarkedMsgs.length === 0 ? (
                    <div style={{ padding: 20, textAlign: 'center', color: '#3a4565', fontSize: 11 }}>
                      <Bookmark size={20} style={{ margin: '0 auto 8px', display: 'block', opacity: 0.3 }} />
                      No bookmarks yet.{'\n'}Click the bookmark icon on any response to save it.
                    </div>
                  ) : bookmarkedMsgs.map(idx => (
                    <div key={idx} className="sidebar-item" onClick={() => { /* scroll to msg */ }}>
                      <Star size={13} color="#f59e0b" />
                      <div style={{ fontSize: 10, color: '#c4cfee', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                        {messages[idx]?.content?.slice(0, 50)}...
                      </div>
                    </div>
                  ))}
                </>
              )}
            </div>
          </div>
        )}

        {/* ---- DOCUMENT AREA (Main Chat) ---- */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', background: 'rgba(10,14,26,0.4)' }}>

          {/* Voice listening banner */}
          {isListening && (
            <div style={{
              display: 'flex', alignItems: 'center', gap: 8, padding: '8px 20px',
              background: 'rgba(239,68,68,0.08)', borderBottom: '1px solid rgba(239,68,68,0.15)',
            }}>
              <div style={{ width: 8, height: 8, borderRadius: '50%', background: '#ef4444', animation: 'pulse3 1s linear infinite' }} />
              <span style={{ fontSize: 11, color: '#ef4444', fontWeight: 700 }}>
                {'\ud83c\udfa4'} Listening in {VOICE_LANGS.find(l => l.code === voiceLang)?.name}...
              </span>
              <span style={{ fontSize: 10, color: '#5b6a8a', marginLeft: 'auto' }}>
                {VOICE_LANGS.find(l => l.code === voiceLang)?.label}
              </span>
            </div>
          )}

          {/* Ruler bar (Word-style) */}
          <div style={{
            height: 20, background: 'rgba(21,29,53,0.6)',
            borderBottom: '1px solid rgba(255,255,255,0.04)',
            display: 'flex', alignItems: 'center', paddingLeft: sidebarOpen ? 0 : 20,
          }}>
            <div style={{ flex: 1, height: 12, margin: '0 20px', position: 'relative' }}>
              {[0,1,2,3,4,5,6,7,8].map(i => (
                <div key={i} style={{
                  position: 'absolute', left: `${i * 12.5}%`, top: 0,
                  width: 1, height: i % 2 === 0 ? 10 : 6, background: 'rgba(255,255,255,0.1)',
                }}>
                  {i % 2 === 0 && <span style={{ position: 'absolute', top: -1, left: 4, fontSize: 7, color: '#3a4565' }}>{i}</span>}
                </div>
              ))}
            </div>
          </div>

          {/* Messages / Document content */}
          <div ref={scrollRef} style={{
            flex: 1, overflowY: 'auto', padding: '20px 40px',
            transform: `scale(${zoom/100})`, transformOrigin: 'top center',
          }}>
            {/* Welcome state */}
            {messages.length === 0 && (
              <div className="msg-enter" style={{ textAlign: 'center', padding: '50px 20px' }}>
                <div style={{
                  width: 64, height: 64, borderRadius: 16, margin: '0 auto 16px',
                  background: 'linear-gradient(135deg,#FF9933,#fff,#138808)',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  boxShadow: '0 6px 24px rgba(255,153,51,0.25)',
                }}><Sparkles size={28} color="#1a1a2e" /></div>
                <h2 style={{ fontSize: 22, fontWeight: 800, color: '#f0f4ff', margin: '0 0 4px' }}>
                  {'\ud83d\ude4f'} QShield AI Assistant
                </h2>
                <p style={{ fontSize: 12, color: '#5b6a8a', margin: '0 0 6px' }}>
                  DPDP Act 2023 Compliance Intelligence
                </p>
                <p style={{ fontSize: 10, color: '#3a4565', margin: '0 0 30px' }}>
                  Use the sidebar modules or type a question below. Voice input supports 12 Indian languages.
                </p>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2,1fr)', gap: 8, maxWidth: 500, margin: '0 auto' }}>
                  {MODULES.slice(0, 4).map((m, i) => (
                    <button key={i} className="sidebar-item" onClick={() => sendMessage(m.query)}
                      style={{ textAlign: 'left', background: 'rgba(21,29,53,0.6)', borderColor: 'rgba(255,255,255,0.04)' }}>
                      <m.icon size={14} color={m.color} />
                      <div>
                        <div style={{ fontSize: 11, fontWeight: 600, color: '#c4cfee' }}>{m.name}</div>
                        <div style={{ fontSize: 9, color: '#3a4565' }}>{m.desc}</div>
                      </div>
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* Message list */}
            {messages.map((msg, i) => (
              <div key={i} className="msg-enter" style={{
                marginBottom: 16, display: 'flex', gap: 10,
                flexDirection: msg.role === 'user' ? 'row-reverse' : 'row',
              }}>
                {/* Avatar */}
                <div style={{
                  width: 30, height: 30, borderRadius: msg.role === 'user' ? '50%' : 8, flexShrink: 0,
                  background: msg.role === 'user'
                    ? 'linear-gradient(135deg,#3b82f6,#2563eb)'
                    : 'linear-gradient(135deg,#8b5cf6,#6d28d9)',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                }}>
                  {msg.role === 'user' ? <User size={14} color="#fff" /> : <Sparkles size={14} color="#fff" />}
                </div>

                {/* Content */}
                <div style={{ maxWidth: msg.role === 'user' ? '60%' : '80%', minWidth: 0 }}>
                  <div style={{
                    fontSize: 9, color: '#5b6a8a', marginBottom: 3,
                    display: 'flex', alignItems: 'center', gap: 6,
                    flexDirection: msg.role === 'user' ? 'row-reverse' : 'row',
                  }}>
                    <span style={{ fontWeight: 600 }}>{msg.role === 'user' ? 'You' : 'QShield AI'}</span>
                    <span>{formatTime(msg.timestamp)}</span>
                    {msg.confidence && <span style={{ color: '#22c55e', fontSize: 8 }}>{msg.confidence}%</span>}
                  </div>

                  <div style={{
                    padding: msg.role === 'user' ? '10px 16px' : '14px 18px',
                    borderRadius: msg.role === 'user' ? '14px 14px 4px 14px' : '14px 14px 14px 4px',
                    background: msg.role === 'user' ? 'linear-gradient(135deg,#3b82f6,#2563eb)' : 'rgba(21,29,53,0.8)',
                    border: msg.role === 'user' ? 'none' : '1px solid rgba(255,255,255,0.06)',
                    color: msg.role === 'user' ? '#fff' : '#c4cfee',
                    fontSize: 13, lineHeight: 1.7,
                  }}>
                    {msg.role === 'user' ? msg.content : renderMarkdown(msg.content)}
                    {msg.sections && msg.sections.length > 0 && (
                      <div style={{ marginTop: 10, display: 'flex', gap: 4, flexWrap: 'wrap' }}>
                        {msg.sections.map((s, j) => (
                          <span key={j} style={{
                            padding: '2px 8px', borderRadius: 4, fontSize: 9, fontWeight: 600,
                            background: 'rgba(59,130,246,0.12)', color: '#60a5fa',
                            border: '1px solid rgba(59,130,246,0.2)',
                          }}>{s}</span>
                        ))}
                      </div>
                    )}
                    {msg.source && (
                      <div style={{ marginTop: 6, fontSize: 9, color: '#3a4565', display: 'flex', alignItems: 'center', gap: 3 }}>
                        <BookOpen size={9} /> {msg.source}
                      </div>
                    )}
                  </div>

                  {/* Action buttons */}
                  {msg.role === 'assistant' && (
                    <div style={{ display: 'flex', gap: 2, marginTop: 4 }}>
                      <button className="t-btn" style={{ flexDirection: 'row', gap: 3, padding: '3px 6px', minWidth: 0, fontSize: 9 }}
                        onClick={() => copyMessage(msg.content, i)}>
                        {copied === i ? <><Check size={10} color="#22c55e" />Copied</> : <><Copy size={10} />Copy</>}
                      </button>
                      <button className="t-btn" style={{ flexDirection: 'row', gap: 3, padding: '3px 6px', minWidth: 0, fontSize: 9 }}>
                        <ThumbsUp size={10} />Helpful
                      </button>
                      <button className="t-btn" style={{ flexDirection: 'row', gap: 3, padding: '3px 6px', minWidth: 0, fontSize: 9 }}
                        onClick={() => toggleBookmark(i)}>
                        <Bookmark size={10} color={bookmarkedMsgs.includes(i) ? '#f59e0b' : undefined}
                          fill={bookmarkedMsgs.includes(i) ? '#f59e0b' : 'none'} />
                        {bookmarkedMsgs.includes(i) ? 'Saved' : 'Save'}
                      </button>
                      <button className="t-btn" style={{ flexDirection: 'row', gap: 3, padding: '3px 6px', minWidth: 0, fontSize: 9 }}
                        onClick={() => sendMessage(messages[i-1]?.content)}>
                        <RefreshCw size={10} />Redo
                      </button>
                    </div>
                  )}
                </div>
              </div>
            ))}

            {/* Thinking */}
            {loading && (
              <div className="msg-enter" style={{ display: 'flex', gap: 10, marginBottom: 16 }}>
                <div style={{
                  width: 30, height: 30, borderRadius: 8, flexShrink: 0,
                  background: 'linear-gradient(135deg,#8b5cf6,#6d28d9)',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                }}><Sparkles size={14} color="#fff" /></div>
                <div>
                  <div style={{ fontSize: 9, color: '#5b6a8a', marginBottom: 3 }}>QShield AI</div>
                  <div style={{
                    padding: '12px 18px', background: 'rgba(21,29,53,0.8)',
                    border: '1px solid rgba(255,255,255,0.06)', borderRadius: '14px 14px 14px 4px',
                    display: 'flex', alignItems: 'center', gap: 6,
                  }}>
                    {[0,1,2].map(j => <div key={j} className="dot-pulse" style={{
                      width: 7, height: 7, borderRadius: '50%',
                      background: 'linear-gradient(135deg,#3b82f6,#8b5cf6)',
                    }} />)}
                    <span style={{ fontSize: 11, color: '#5b6a8a', marginLeft: 4 }}>Analyzing...</span>
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* ---- INPUT AREA ---- */}
          <div style={{
            padding: '10px 20px', borderTop: '1px solid rgba(255,255,255,0.06)',
            background: 'rgba(21,29,53,0.6)',
          }}>
            <form onSubmit={e => { e.preventDefault(); sendMessage() }}
              style={{ display: 'flex', gap: 6, alignItems: 'flex-end' }}>
              <textarea
                ref={inputRef} value={input}
                onChange={e => { setInput(e.target.value); e.target.style.height = 'auto'; e.target.style.height = Math.min(e.target.scrollHeight, 100) + 'px' }}
                onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); sendMessage() } }}
                placeholder={isListening ? 'Listening...' : 'Ask about DPDP compliance...'}
                rows={1}
                style={{
                  flex: 1, padding: '10px 14px', resize: 'none',
                  background: 'rgba(10,14,26,0.5)', border: '1px solid rgba(255,255,255,0.08)',
                  borderRadius: 10, color: '#f0f4ff', fontSize: 13, lineHeight: 1.5,
                  outline: 'none', fontFamily: "'Segoe UI','Inter',system-ui,sans-serif",
                  boxSizing: 'border-box',
                }}
              />
              <button type="button" onClick={isListening ? stopListening : startListening}
                className={isListening ? 'mic-glow' : ''}
                style={{
                  width: 40, height: 40, borderRadius: 10, flexShrink: 0,
                  background: isListening ? '#ef4444' : 'rgba(255,153,51,0.12)',
                  border: `1px solid ${isListening ? '#ef4444' : 'rgba(255,153,51,0.25)'}`,
                  cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center',
                }}>
                {isListening ? <MicOff size={16} color="#fff" /> : <Mic size={16} color="#FF9933" />}
              </button>
              <button type="submit" disabled={loading || !input.trim()}
                style={{
                  width: 40, height: 40, borderRadius: 10, flexShrink: 0,
                  background: input.trim() ? 'linear-gradient(135deg,#3b82f6,#2563eb)' : 'rgba(59,130,246,0.12)',
                  border: 'none', cursor: input.trim() ? 'pointer' : 'default',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  opacity: input.trim() ? 1 : 0.4,
                }}>
                <Send size={16} color="#fff" />
              </button>
            </form>
          </div>
        </div>
      </div>

      {/* ============ STATUS BAR (Bottom) ============ */}
      <div style={{
        display: 'flex', alignItems: 'center', padding: '0 4px', height: 22,
        background: 'linear-gradient(90deg, #1a237e, #0d47a1)',
        borderTop: '1px solid rgba(255,255,255,0.06)',
      }}>
        <div className="status-section">
          <span>{'\ud83d\udcc4'} Page 1 of 1</span>
        </div>
        <div className="status-section">
          <span>{wordCount} words</span>
        </div>
        <div className="status-section">
          <span>{messages.length} messages</span>
        </div>
        <div className="status-section">
          <span>{'\ud83c\udfa4'} {VOICE_LANGS.find(l => l.code === voiceLang)?.name}</span>
        </div>
        <div style={{ flex: 1 }} />
        <div className="status-section">
          <span style={{ color: '#22c55e' }}>{'\u25cf'} AI Online</span>
        </div>
        <div className="status-section">
          <span>{'\ud83c\uddee\ud83c\uddf3'} India-First</span>
        </div>
        <div className="status-section" style={{ borderRight: 'none' }}>
          <button onClick={() => setZoom(z => Math.max(50, z-10))} style={{ background: 'none', border: 'none', color: '#5b6a8a', cursor: 'pointer', fontSize: 10 }}>−</button>
          <span>{zoom}%</span>
          <button onClick={() => setZoom(z => Math.min(200, z+10))} style={{ background: 'none', border: 'none', color: '#5b6a8a', cursor: 'pointer', fontSize: 10 }}>+</button>
        </div>
      </div>
    </div>
  )
}
