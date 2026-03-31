import React, { useState, useEffect, createContext, useContext } from 'react'
import Login from './pages/Login'
import { BrowserRouter, Routes, Route, NavLink, useLocation, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard, Shield, Building2, FileText, Mic, Globe,
  AlertTriangle, ClipboardList, Settings as SettingsIcon, Heart, ChevronRight, ChevronDown,
  CheckCircle2, Scale, MessageSquare, GitBranch, Eye, BookOpen, Award, Flame, Bot,
  Bell, Search, User, HelpCircle, Printer, Download, RefreshCw, Home, 
  Lock, Database, BarChart3, PieChart, FileSearch, Zap, LogOut,
  Link2, ArrowLeftRight, Brain, Wallet, Info
} from 'lucide-react'
import FeatureGuide from './components/FeatureGuide'
import Dashboard from './pages/Dashboard'
import Sectors from './pages/Sectors'
import ConsentForm from './pages/ConsentForm'
import VoiceConsent from './pages/VoiceConsent'
import ConsentManager from './pages/ConsentManager'
import AuditTrail from './pages/AuditTrail'
import LanguageCenter from './pages/LanguageCenter'
import DPODashboard from './pages/DPODashboard'
import ComplianceDashboard from './pages/ComplianceDashboard'
import GrievanceCenter from './pages/GrievanceCenter'
import DataLineage from './pages/DataLineage'
import RegulatorDashboard from './pages/RegulatorDashboard'
import PolicyDashboard from './pages/PolicyDashboard'
import SelfAssessment from './pages/SelfAssessment'
import RiskDashboard from './pages/RiskDashboard'
import AIChat from './pages/AIChat'
import SettingsPage from './pages/Settings'
import BreachNotification from './pages/BreachNotification'
import ConsentLedger from './pages/ConsentLedger'
import CreditScore from './pages/CreditScore'
import ComplianceExchange from './pages/ComplianceExchange'
import PrivacyTech from './pages/PrivacyTech'
import AIGovernancePage from './pages/AIGovernance'
import ConsentWalletPage from './pages/ConsentWallet'
import DataPrincipalDashboard from './pages/DataPrincipalDashboard'
import DataUsageViewer from './pages/DataUsageViewer'
import ConsentValidationDashboard from './pages/ConsentValidationDashboard'
import RBIComplianceDashboard from './pages/RBIComplianceDashboard'
import PIIDiscoveryDashboard from './pages/PIIDiscoveryDashboard'
import ConnectorDashboard from './pages/ConnectorDashboard'
import VendorRiskDashboard from './pages/VendorRiskDashboard'
import IncidentResponseDashboard from './pages/IncidentResponseDashboard'
import CustomerRightsPortal from './pages/CustomerRightsPortal'
import BreachSimulationPage from './pages/BreachSimulationPage'

// === Global Settings Context ===
const SettingsContext = createContext({ settings: {}, refreshSettings: () => {} })
export const useSettings = () => useContext(SettingsContext)

function SettingsProvider({ children }) {
  const [settings, setSettings] = useState({})
  const refreshSettings = () => {
    fetch('/api/v1/settings')
      .then(r => r.json())
      .then(data => setSettings(data))
      .catch(() => {})
  }
  useEffect(() => { refreshSettings() }, [])

  // Apply theme class to document body
  useEffect(() => {
    const theme = settings['display.theme'] || 'dark'
    document.documentElement.setAttribute('data-theme', theme)
  }, [settings['display.theme']])

  return (
    <SettingsContext.Provider value={{ settings, refreshSettings }}>
      {children}
    </SettingsContext.Provider>
  )
}

// === Global Language Context for Auto-Translation ===
const LANGUAGES = [
  { code: 'en', name: 'English', native: 'English' },
  { code: 'hi', name: 'Hindi', native: 'हिन्दी' },
  { code: 'bn', name: 'Bengali', native: 'বাংলা' },
  { code: 'te', name: 'Telugu', native: 'తెలుగు' },
  { code: 'ta', name: 'Tamil', native: 'தமிழ்' },
  { code: 'mr', name: 'Marathi', native: 'मराठी' },
  { code: 'gu', name: 'Gujarati', native: 'ગુજરાતી' },
  { code: 'kn', name: 'Kannada', native: 'ಕನ್ನಡ' },
  { code: 'ml', name: 'Malayalam', native: 'മലയാളം' },
  { code: 'pa', name: 'Punjabi', native: 'ਪੰਜਾਬੀ' },
  { code: 'ur', name: 'Urdu', native: 'اردو' },
  { code: 'or', name: 'Odia', native: 'ଓଡ଼ିଆ' },
  { code: 'as', name: 'Assamese', native: 'অসমীয়া' },
]

// UI strings for auto-translation
const UI_STRINGS = {
  en: {
    dashboard: 'Dashboard', sectors: 'Sector Explorer', consent: 'Consent Form', voice: 'Voice Consent',
    manage: 'Consent Manager', compliance: 'Compliance Mapping', grievances: 'Grievances', lineage: 'Data Lineage',
    languages: 'Languages', audit: 'Audit Trail', policies: 'Policy Engine', assessment: 'Self-Assessment',
    risks: 'Risk & GRC', aiChat: 'AI Assistant', dpo: 'DPO Dashboard', regulator: 'Regulator Board',
    consentMgmt: 'Consent Management', governance: 'Governance & GRC', intelligence: 'AI & Intelligence',
    stakeholders: 'Stakeholder Views', systemOnline: 'System Online', search: 'Search modules...',
    file: 'File', view: 'View', tools: 'Tools', help: 'Help', notifications: 'Notifications',
    print: 'Print', export: 'Export', refresh: 'Refresh', home: 'Home', settings: 'Settings',
    sysName: 'UCCMP', sysSubtitle: 'DPDP Act 2023', complianceBadge: 'DPDP Act 2023 Compliant',
    breachNotification: 'Breach Notification', purposes: 'Data Processing Purposes',
  },
  hi: {
    dashboard: 'डैशबोर्ड', sectors: 'क्षेत्र अन्वेषक', consent: 'सहमति प्रपत्र', voice: 'वॉइस सहमति',
    manage: 'सहमति प्रबंधक', compliance: 'अनुपालन मैपिंग', grievances: 'शिकायतें', lineage: 'डेटा वंशावली',
    languages: 'भाषाएं', audit: 'ऑडिट ट्रेल', policies: 'नीति इंजन', assessment: 'स्वमूल्यांकन',
    risks: 'जोखिम और GRC', aiChat: 'AI सहायक', dpo: 'DPO डैशबोर्ड', regulator: 'नियामक बोर्ड',
    consentMgmt: 'सहमति प्रबंधन', governance: 'शासन और GRC', intelligence: 'AI और बुद्धिमत्ता',
    stakeholders: 'हितधारक दृश्य', systemOnline: 'सिस्टम ऑनलाइन', search: 'मॉड्यूल खोजें...',
    file: 'फ़ाइल', view: 'दृश्य', tools: 'उपकरण', help: 'मदद', notifications: 'सूचनाएं',
    print: 'प्रिंट', export: 'निर्यात', refresh: 'रीफ्रेश', home: 'होम', settings: 'सेटिंग्स',
    sysName: 'UCCMP', sysSubtitle: 'DPDP अधिनियम 2023', complianceBadge: 'DPDP अधिनियम 2023 अनुपालित',
    breachNotification: 'उल्लंघन अधिसूचना', purposes: 'डेटा प्रसंस्करण उद्देश्य',
  },
  bn: {
    dashboard: 'ড্যাশবোর্ড', sectors: 'সেক্টর এক্সপ্লোরার', consent: 'সম্মতি ফর্ম', voice: 'ভয়েস সম্মতি',
    manage: 'সম্মতি ম্যানেজার', compliance: 'কমপ্লায়েন্স ম্যাপিং', grievances: 'অভিযোগ', lineage: 'ডেটা লিনিয়েজ',
    languages: 'ভাষা', audit: 'অডিট ট্রেইল', policies: 'পলিসি ইঞ্জিন', assessment: 'স্ব-মূল্যায়ন',
    risks: 'ঝুঁকি এবং GRC', aiChat: 'AI সহকারী', dpo: 'DPO ড্যাশবোর্ড', regulator: 'নিয়ন্ত্রক বোর্ড',
    consentMgmt: 'সম্মতি ব্যবস্থাপনা', governance: 'শাসন এবং GRC', intelligence: 'AI এবং বুদ্ধিমত্তা',
    stakeholders: 'স্টেকহোল্ডার ভিউ', systemOnline: 'সিস্টেম অনলাইন', search: 'মডিউল খুঁজুন...',
    file: 'ফাইল', view: 'দেখুন', tools: 'টুলস', help: 'সাহায্য', notifications: 'বিজ্ঞপ্তি',
    print: 'প্রিন্ট', export: 'এক্সপোর্ট', refresh: 'রিফ্রেশ', home: 'হোম', settings: 'সেটিংস',
    sysName: 'UCCMP', sysSubtitle: 'DPDP আইন ২০২৩', complianceBadge: 'DPDP আইন ২০২৩ কমপ্লায়েন্ট',
    breachNotification: 'লঙ্ঘন বিজ্ঞপ্তি', purposes: 'ডেটা প্রসেসিং উদ্দেশ্য',
  },
  te: {
    dashboard: 'డాష్‌బోర్డ్', sectors: 'సెక్టార్ ఎక్స్‌ప్లోరర్', consent: 'అనుమతి ఫారం', voice: 'వాయిస్ అనుమతి',
    manage: 'అనుమతి మేనేజర్', compliance: 'కంప్లయన్స్ మ్యాపింగ్', grievances: 'ఫిర్యాదులు', lineage: 'డేటా లీనేజ్',
    languages: 'భాషలు', audit: 'ఆడిట్ ట్రైల్', policies: 'పాలసీ ఇంజిన్', assessment: 'స్వీయ-మూల్యాంకనం',
    risks: 'రిస్క్ & GRC', aiChat: 'AI అసిస్టెంట్', dpo: 'DPO డాష్‌బోర్డ్', regulator: 'రెగ్యులేటర్ బోర్డ్',
    consentMgmt: 'అనుమతి నిర్వహణ', governance: 'గవర్నెన్స్ & GRC', intelligence: 'AI & ఇంటెలిజెన్స్',
    stakeholders: 'స్టేక్‌హోల్డర్ వ్యూస్', systemOnline: 'సిస్టం ఆన్‌లైన్', search: 'మాడ్యూల్స్ వెతకండి...',
    file: 'ఫైల్', view: 'వ్యూ', tools: 'టూల్స్', help: 'సహాయం', notifications: 'నోటిఫికేషన్‌లు',
    print: 'ప్రింట్', export: 'ఎక్స్‌పోర్ట్', refresh: 'రిఫ్రెష్', home: 'హోమ్', settings: 'సెట్టింగ్‌లు',
    sysName: 'UCCMP', sysSubtitle: 'DPDP చట్టం 2023', complianceBadge: 'DPDP చట్టం 2023 కంప్లయంట్',
    breachNotification: 'ఉల్లంఘన నోటిఫికేషన్', purposes: 'డేటా ప్రాసెసింగ్ ప్రయోజనాలు',
  },
  ta: {
    dashboard: 'டாஷ்போர்டு', sectors: 'துறை எக்ஸ்ப்ளோரர்', consent: 'ஒப்புதல் படிவம்', voice: 'குரல் ஒப்புதல்',
    manage: 'ஒப்புதல் மேலாளர்', compliance: 'இணக்க வரைபடம்', grievances: 'புகார்கள்', lineage: 'தரவு பரம்பரை',
    languages: 'மொழிகள்', audit: 'தணிக்கை', policies: 'கொள்கை இயந்திரம்', assessment: 'சுய மதிப்பீடு',
    risks: 'ஆபத்து & GRC', aiChat: 'AI உதவியாளர்', dpo: 'DPO டாஷ்போர்டு', regulator: 'ஒழுங்குமுறை வாரியம்',
    consentMgmt: 'ஒப்புதல் மேலாண்மை', governance: 'ஆளுமை & GRC', intelligence: 'AI & நுண்ணறிவு',
    stakeholders: 'பங்குதாரர் பார்வைகள்', systemOnline: 'சிஸ்டம் ஆன்லைன்', search: 'தொகுதிகளைத் தேடு...',
    sysName: 'UCCMP', sysSubtitle: 'DPDP சட்டம் 2023', complianceBadge: 'DPDP சட்டம் 2023 இணக்கமானது',
    breachNotification: 'மீறல் அறிவிப்பு', purposes: 'தரவு செயலாக்க நோக்கங்கள்',
  },
  mr: {
    dashboard: 'डॅशबोर्ड', sectors: 'क्षेत्र एक्सप्लोरर', consent: 'संमती अर्ज', voice: 'आवाज संमती',
    manage: 'संमती व्यवस्थापक', compliance: 'अनुपालन मॅपिंग', grievances: 'तक्रारी', lineage: 'डेटा वंशावळ',
    languages: 'भाषा', audit: 'ऑडिट ट्रेल', policies: 'धोरण इंजिन', assessment: 'स्वमूल्यांकन',
    risks: 'जोखीम आणि GRC', aiChat: 'AI सहाय्यक', dpo: 'DPO डॅशबोर्ड', regulator: 'नियामक मंडळ',
    consentMgmt: 'संमती व्यवस्थापन', governance: 'शासन आणि GRC', intelligence: 'AI आणि बुद्धिमत्ता',
    stakeholders: 'भागधारक दृश्य', systemOnline: 'सिस्टम ऑनलाइन', search: 'मॉड्यूल्स शोधा...',
    sysName: 'UCCMP', sysSubtitle: 'DPDP कायदा 2023', complianceBadge: 'DPDP कायदा 2023 अनुपालित',
    breachNotification: 'उल्लंघन अधिसूचना', purposes: 'डेटा प्रक्रिया उद्देश',
  },
}

const LangContext = createContext({ lang: 'en', t: (key) => key, setLang: () => {} })
export const useLang = () => useContext(LangContext)

function LangProvider({ children }) {
  const [lang, setLang] = useState('en')
  const t = (key) => (UI_STRINGS[lang] || UI_STRINGS.en)[key] || UI_STRINGS.en[key] || key
  return <LangContext.Provider value={{ lang, setLang, t }}>{children}</LangContext.Provider>
}

// === SIDEBAR — Grouped like MS Office Navigation ===
function Sidebar() {
  const { t } = useLang()
  const [collapsed, setCollapsed] = useState({})
  const [guideRoute, setGuideRoute] = useState(null)
  const toggle = (section) => setCollapsed(prev => ({ ...prev, [section]: !prev[section] }))

  const sections = [
    {
      title: t('consentMgmt'), icon: <Shield size={12} />,
      links: [
        { to: '/consent', icon: <FileText size={16} />, label: t('consent') },
        { to: '/voice', icon: <Mic size={16} />, label: t('voice') },
        { to: '/manage', icon: <ClipboardList size={16} />, label: t('manage') },
        { to: '/sectors', icon: <Building2 size={16} />, label: t('sectors') },
      ]
    },
    {
      title: t('governance'), icon: <Lock size={12} />,
      links: [
        { to: '/policies', icon: <BookOpen size={16} />, label: t('policies') },
        { to: '/risks', icon: <Flame size={16} />, label: t('risks') },
        { to: '/compliance', icon: <Scale size={16} />, label: t('compliance') },
        { to: '/assessment', icon: <Award size={16} />, label: t('assessment') },
        { to: '/audit', icon: <FileSearch size={16} />, label: t('audit') },
        { to: '/breach', icon: <AlertTriangle size={16} />, label: t('breachNotification') || 'Breach Notification' },
      ]
    },
    {
      title: t('intelligence'), icon: <Zap size={12} />,
      links: [
        { to: '/ai-chat', icon: <Bot size={16} />, label: t('aiChat') },
        { to: '/lineage', icon: <GitBranch size={16} />, label: t('lineage') },
        { to: '/grievances', icon: <MessageSquare size={16} />, label: t('grievances') },
        { to: '/languages', icon: <Globe size={16} />, label: t('languages') },
      ]
    },
    {
      title: t('stakeholders'), icon: <User size={12} />,
      links: [
        { to: '/dpo', icon: <Shield size={16} />, label: t('dpo') },
        { to: '/regulator', icon: <Eye size={16} />, label: t('regulator') },
      ]
    },
    {
      title: 'Trust Infrastructure', icon: <Database size={12} />,
      links: [
        { to: '/ledger', icon: <Link2 size={16} />, label: 'Consent Ledger' },
        { to: '/credit-score', icon: <Award size={16} />, label: 'Credit Score' },
        { to: '/ndce', icon: <ArrowLeftRight size={16} />, label: 'NDCE Exchange' },
        { to: '/pet', icon: <Lock size={16} />, label: 'Privacy Tech' },
        { to: '/ai-governance', icon: <Brain size={16} />, label: 'AI Governance' },
        { to: '/wallet', icon: <Wallet size={16} />, label: 'Consent Wallet' },
      ]
    },
    {
      title: 'Enterprise Intelligence', icon: <BarChart3 size={12} />,
      links: [
        { to: '/data-principal', icon: <User size={16} />, label: 'Data Principal' },
        { to: '/data-usage', icon: <Database size={16} />, label: 'Data Usage' },
        { to: '/consent-validation', icon: <CheckCircle2 size={16} />, label: 'Validation Engine' },
        { to: '/rbi-compliance', icon: <Shield size={16} />, label: 'RBI Advisory' },
        { to: '/pii-discovery', icon: <Search size={16} />, label: 'PII Discovery' },
        { to: '/connectors', icon: <Link2 size={16} />, label: 'API Connectors' },
      ]
    },
    {
      title: 'National Compliance', icon: <Scale size={12} />,
      links: [
        { to: '/vendor-risk', icon: <Building2 size={16} />, label: 'Vendor Risk' },
        { to: '/incident-response', icon: <AlertTriangle size={16} />, label: 'Incident Response' },
        { to: '/customer-rights', icon: <Heart size={16} />, label: 'Customer Rights' },
        { to: '/breach-simulation', icon: <Flame size={16} />, label: 'Breach Simulation' },
      ]
    },
    {
      title: 'System', icon: <SettingsIcon size={12} />,
      links: [
        { to: '/settings', icon: <SettingsIcon size={16} />, label: t('settings') },
      ]
    },
  ]

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <div className="sidebar-logo">
          <div className="sidebar-logo-icon">U</div>
          <div>
            <div className="sidebar-logo-text">UCCMP</div>
            <div className="sidebar-logo-sub">{t('sysSubtitle')}</div>
          </div>
        </div>
      </div>

      <nav className="sidebar-nav">
        {/* Home */}
        <div style={{ display: 'flex', alignItems: 'center' }}>
          <NavLink to="/" className={({isActive}) => `nav-link ${isActive ? 'active' : ''}`} style={{ flex: 1 }}>
            <Home size={16} /> {t('dashboard')}
          </NavLink>
          <button onClick={(e) => { e.preventDefault(); e.stopPropagation(); setGuideRoute('/'); }}
            className="guide-info-btn" title="Learn about this module">
            <Info size={12} />
          </button>
        </div>

        {/* Grouped sections */}
        {sections.map((section, si) => (
          <div key={si} className="nav-section">
            <div className="nav-section-title" onClick={() => toggle(si)}
              style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'space-between', userSelect: 'none' }}>
              <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>{section.icon} {section.title}</span>
              <ChevronDown size={10} style={{ transform: collapsed[si] ? 'rotate(-90deg)' : 'none', transition: 'transform 0.2s' }} />
            </div>
            {!collapsed[si] && section.links.map(link => (
              <div key={link.to} style={{ display: 'flex', alignItems: 'center' }}>
                <NavLink to={link.to} className={({isActive}) => `nav-link ${isActive ? 'active' : ''}`} style={{ flex: 1 }}>
                  {link.icon} {link.label}
                </NavLink>
                <button onClick={(e) => { e.preventDefault(); e.stopPropagation(); setGuideRoute(link.to); }}
                  className="guide-info-btn" title={`Learn about ${link.label}`}>
                  <Info size={12} />
                </button>
              </div>
            ))}
          </div>
        ))}
      </nav>

      <div className="sidebar-footer">
        <div className="dpdp-badge">
          <CheckCircle2 size={14} />
          {t('complianceBadge')}
        </div>
      </div>

      {/* Feature Guide Popup */}
      {guideRoute && <FeatureGuide route={guideRoute} onClose={() => setGuideRoute(null)} />}
    </aside>
  )
}

// === AUTH CONTEXT ===
const AuthContext = createContext({ user: null, token: null, login: () => {}, logout: () => {} })
export const useAuth = () => useContext(AuthContext)

function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('qs_user')) } catch { return null }
  })
  const [token, setToken] = useState(() => localStorage.getItem('qs_token'))

  const login = (u, t) => { setUser(u); setToken(t) }
  const logout = () => {
    setUser(null); setToken(null)
    localStorage.removeItem('qs_token')
    localStorage.removeItem('qs_user')
  }

  return <AuthContext.Provider value={{ user, token, login, logout }}>{children}</AuthContext.Provider>
}

// === MS OFFICE STYLE TOP RIBBON ===
function TopRibbon() {
  const location = useLocation()
  const { lang, setLang, t } = useLang()
  const [searchOpen, setSearchOpen] = useState(false)

  const titles = {
    '/': t('dashboard'), '/dpo': t('dpo'), '/regulator': t('regulator'),
    '/sectors': t('sectors'), '/consent': t('consent'), '/voice': t('voice'),
    '/manage': t('manage'), '/compliance': t('compliance'), '/grievances': t('grievances'),
    '/lineage': t('lineage'), '/languages': t('languages'), '/audit': t('audit'),
    '/policies': t('policies'), '/assessment': t('assessment'),
    '/risks': t('risks'), '/ai-chat': t('aiChat'),
  }

  return (
    <div className="top-ribbon">
      {/* Menu Bar (MS Office style) */}
      <div className="menu-bar">
        <div className="menu-bar-left">
          <span className="menu-item">{t('sysName')}</span>
          <span className="menu-sep">|</span>
          <span className="menu-item-title">{titles[location.pathname] || 'UCCMP'}</span>
        </div>
        <div className="menu-bar-right">
          {/* Search */}
          <div className="menu-search">
            <Search size={13} />
            <input type="text" placeholder={t('search')} />
          </div>
          {/* Language Selector */}
          <div className="lang-dropdown">
            <Globe size={13} />
            <select value={lang} onChange={e => setLang(e.target.value)}>
              {LANGUAGES.map(l => <option key={l.code} value={l.code}>{l.native}</option>)}
            </select>
          </div>
          <button className="ribbon-icon-btn" title={t('notifications')}><Bell size={15} /></button>
          <button className="ribbon-icon-btn" title={t('settings')} onClick={() => window.location.href = '/settings'}><SettingsIcon size={15} /></button>
          <button className="ribbon-icon-btn" title={t('help')}><HelpCircle size={15} /></button>
          {(() => {
            const { user, logout } = useAuth()
            return user ? (
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <div style={{
                  background: 'rgba(59,130,246,0.15)', border: '1px solid rgba(59,130,246,0.3)',
                  borderRadius: 6, padding: '3px 10px', display: 'flex', alignItems: 'center', gap: 6,
                }}>
                  <User size={12} style={{ color: '#3b82f6' }} />
                  <span style={{ fontSize: 11, fontWeight: 600, color: '#3b82f6' }}>{user.fullName || user.username}</span>
                  <span style={{
                    background: 'rgba(139,92,246,0.2)', color: '#a78bfa', fontSize: 9, fontWeight: 700,
                    padding: '1px 6px', borderRadius: 4, marginLeft: 2,
                  }}>{user.role}</span>
                </div>
                <button className="ribbon-icon-btn" title="Logout" onClick={logout}
                  style={{ color: '#ef4444' }}>
                  <LogOut size={14} />
                </button>
              </div>
            ) : (
              <div className="user-avatar"><User size={14} /></div>
            )
          })()}
        </div>
      </div>

      {/* Toolbar (MS Office ribbon) */}
      <div className="toolbar">
        <div className="toolbar-group">
          <button className="toolbar-btn" title={t('home')} onClick={() => window.location.href = '/'}><Home size={14} /></button>
          <button className="toolbar-btn" title={t('refresh')} onClick={() => window.location.reload()}><RefreshCw size={14} /></button>
          <button className="toolbar-btn" title={t('print')} onClick={() => window.print()}><Printer size={14} /></button>
          <button className="toolbar-btn" title={t('export')}><Download size={14} /></button>
        </div>
        <div className="toolbar-divider" />
        <div className="toolbar-group">
          <span className="badge badge-green" style={{ fontSize: 10 }}>● {t('systemOnline')}</span>
        </div>
        <div className="toolbar-divider" />
        <div className="toolbar-group">
          <span style={{ fontSize: 10, color: 'var(--text-muted)' }}>DPDP Act 2023 • ISO 27001 • ISO 31000 • GDPR</span>
        </div>
      </div>
    </div>
  )
}

function AppInner() {
  const { user, login } = useAuth()

  if (!user) {
    return <Login onLogin={login} />
  }

  return (
    <div className="app-layout">
      <Sidebar />
      <main className="main-content">
        <TopRibbon />
        <div className="page-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/dpo" element={<DPODashboard />} />
            <Route path="/regulator" element={<RegulatorDashboard />} />
            <Route path="/sectors" element={<Sectors />} />
            <Route path="/consent" element={<ConsentForm />} />
            <Route path="/voice" element={<VoiceConsent />} />
            <Route path="/manage" element={<ConsentManager />} />
            <Route path="/compliance" element={<ComplianceDashboard />} />
            <Route path="/grievances" element={<GrievanceCenter />} />
            <Route path="/lineage" element={<DataLineage />} />
            <Route path="/languages" element={<LanguageCenter />} />
            <Route path="/audit" element={<AuditTrail />} />
            <Route path="/policies" element={<PolicyDashboard />} />
            <Route path="/assessment" element={<SelfAssessment />} />
            <Route path="/risks" element={<RiskDashboard />} />
            <Route path="/ai-chat" element={<AIChat />} />
            <Route path="/settings" element={<SettingsPage onSettingsSaved={(s) => { /* refreshed via context */ }} />} />
            <Route path="/breach" element={<BreachNotification />} />
            <Route path="/ledger" element={<ConsentLedger />} />
            <Route path="/credit-score" element={<CreditScore />} />
            <Route path="/ndce" element={<ComplianceExchange />} />
            <Route path="/pet" element={<PrivacyTech />} />
            <Route path="/ai-governance" element={<AIGovernancePage />} />
            <Route path="/wallet" element={<ConsentWalletPage />} />
            <Route path="/data-principal" element={<DataPrincipalDashboard />} />
            <Route path="/data-usage" element={<DataUsageViewer />} />
            <Route path="/consent-validation" element={<ConsentValidationDashboard />} />
            <Route path="/rbi-compliance" element={<RBIComplianceDashboard />} />
            <Route path="/pii-discovery" element={<PIIDiscoveryDashboard />} />
            <Route path="/connectors" element={<ConnectorDashboard />} />
            <Route path="/vendor-risk" element={<VendorRiskDashboard />} />
            <Route path="/incident-response" element={<IncidentResponseDashboard />} />
            <Route path="/customer-rights" element={<CustomerRightsPortal />} />
            <Route path="/breach-simulation" element={<BreachSimulationPage />} />
          </Routes>
        </div>
      </main>
    </div>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <LangProvider>
        <SettingsProvider>
          <BrowserRouter>
            <AppInner />
          </BrowserRouter>
        </SettingsProvider>
      </LangProvider>
    </AuthProvider>
  )
}
