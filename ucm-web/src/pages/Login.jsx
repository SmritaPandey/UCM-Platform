import React, { useState } from 'react'
import { Shield, Lock, User, Eye, EyeOff, Zap, AlertTriangle, Globe } from 'lucide-react'

// === Multi-language strings for Login ===
const LOGIN_STRINGS = {
  en: { title: 'QS-IDAM', subtitle: 'Quantum-Safe Identity & Access Management', username: 'Username', password: 'Password', signIn: 'Sign In', quickAccess: 'Quick Access', error_creds: 'Enter username and password', error_conn: 'Connection error — is the backend running?', error_invalid: 'Invalid credentials', compliance: 'DPDP Act 2023 • Post-Quantum Encryption • ISO 27001', remember: 'Secure Login', admin: 'Admin', dpo: 'DPO', regulator: 'Regulator', citizen: 'Citizen', selectLang: 'Language' },
  hi: { title: 'QS-IDAM', subtitle: 'क्वांटम-सेफ पहचान एवं पहुँच प्रबंधन', username: 'उपयोगकर्ता नाम', password: 'पासवर्ड', signIn: 'साइन इन करें', quickAccess: 'त्वरित पहुँच', error_creds: 'उपयोगकर्ता नाम और पासवर्ड दर्ज करें', error_conn: 'कनेक्शन त्रुटि', error_invalid: 'अमान्य क्रेडेंशियल', compliance: 'DPDP अधिनियम 2023 • पोस्ट-क्वांटम एन्क्रिप्शन • ISO 27001', remember: 'सुरक्षित लॉगिन', admin: 'प्रशासक', dpo: 'DPO', regulator: 'नियामक', citizen: 'नागरिक', selectLang: 'भाषा' },
  bn: { title: 'QS-IDAM', subtitle: 'কোয়ান্টাম-সেফ পরিচয় ও অ্যাক্সেস ম্যানেজমেন্ট', username: 'ব্যবহারকারী নাম', password: 'পাসওয়ার্ড', signIn: 'সাইন ইন', quickAccess: 'দ্রুত অ্যাক্সেস', error_creds: 'ব্যবহারকারী নাম এবং পাসওয়ার্ড দিন', error_conn: 'সংযোগ ত্রুটি', error_invalid: 'অবৈধ শংসাপত্র', compliance: 'DPDP আইন ২০২৩ • পোস্ট-কোয়ান্টাম • ISO 27001', remember: 'নিরাপদ লগইন', admin: 'অ্যাডমিন', dpo: 'DPO', regulator: 'নিয়ন্ত্রক', citizen: 'নাগরিক', selectLang: 'ভাষা' },
  te: { title: 'QS-IDAM', subtitle: 'క్వాంటం-సేఫ్ గుర్తింపు & యాక్సెస్ నిర్వహణ', username: 'వినియోగదారు పేరు', password: 'పాస్‌వర్డ్', signIn: 'సైన్ ఇన్', quickAccess: 'త్వరిత యాక్సెస్', error_creds: 'వినియోగదారు పేరు మరియు పాస్‌వర్డ్ నమోదు చేయండి', error_conn: 'కనెక్షన్ ఎర్రర్', error_invalid: 'చెల్లని ఆధారాలు', compliance: 'DPDP చట్టం 2023 • పోస్ట్-క్వాంటం • ISO 27001', remember: 'సురక్షిత లాగిన్', admin: 'అడ్మిన్', dpo: 'DPO', regulator: 'రెగ్యులేటర్', citizen: 'పౌరుడు', selectLang: 'భాష' },
  ta: { title: 'QS-IDAM', subtitle: 'குவாண்டம்-சேஃப் அடையாளம் & அணுகல் மேலாண்மை', username: 'பயனர் பெயர்', password: 'கடவுச்சொல்', signIn: 'உள்நுழை', quickAccess: 'விரைவு அணுகல்', error_creds: 'பயனர் பெயர் மற்றும் கடவுச்சொல் உள்ளிடவும்', error_conn: 'இணைப்பு பிழை', error_invalid: 'தவறான சான்றுகள்', compliance: 'DPDP சட்டம் 2023 • போஸ்ட்-குவாண்டம் • ISO 27001', remember: 'பாதுகாப்பான உள்நுழைவு', admin: 'நிர்வாகி', dpo: 'DPO', regulator: 'ஒழுங்குமுறையாளர்', citizen: 'குடிமகன்', selectLang: 'மொழி' },
  mr: { title: 'QS-IDAM', subtitle: 'क्वांटम-सेफ ओळख आणि प्रवेश व्यवस्थापन', username: 'वापरकर्ता नाव', password: 'पासवर्ड', signIn: 'साइन इन', quickAccess: 'जलद प्रवेश', error_creds: 'वापरकर्ता नाव आणि पासवर्ड प्रविष्ट करा', error_conn: 'कनेक्शन त्रुटी', error_invalid: 'अवैध क्रेडेंशियल', compliance: 'DPDP कायदा 2023 • पोस्ट-क्वांटम • ISO 27001', remember: 'सुरक्षित लॉगिन', admin: 'प्रशासक', dpo: 'DPO', regulator: 'नियामक', citizen: 'नागरिक', selectLang: 'भाषा' },
  gu: { title: 'QS-IDAM', subtitle: 'ક્વોન્ટમ-સેફ ઓળખ અને એક્સેસ મેનેજમેન્ટ', username: 'વપરાશકર્તા નામ', password: 'પાસવર્ડ', signIn: 'સાઇન ઇન', quickAccess: 'ઝડપી ઍક્સેસ', error_creds: 'વપરાશકર્તા નામ અને પાસવર્ડ દાખલ કરો', error_conn: 'કનેક્શન ભૂલ', error_invalid: 'અમાન્ય ઓળખપત્ર', compliance: 'DPDP અધિનિયમ 2023 • ISO 27001', remember: 'સુરક્ષિત લૉગિન', admin: 'એડમિન', dpo: 'DPO', regulator: 'નિયામક', citizen: 'નાગરિક', selectLang: 'ભાષા' },
  kn: { title: 'QS-IDAM', subtitle: 'ಕ್ವಾಂಟಮ್-ಸೇಫ್ ಗುರುತು & ಪ್ರವೇಶ ನಿರ್ವಹಣೆ', username: 'ಬಳಕೆದಾರ ಹೆಸರು', password: 'ಪಾಸ್‌ವರ್ಡ್', signIn: 'ಸೈನ್ ಇನ್', quickAccess: 'ತ್ವರಿತ ಪ್ರವೇಶ', error_creds: 'ಬಳಕೆದಾರ ಹೆಸರು ಮತ್ತು ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ', error_conn: 'ಸಂಪರ್ಕ ದೋಷ', error_invalid: 'ಅಮಾನ್ಯ ರುಜುವಾತುಗಳು', compliance: 'DPDP ಕಾಯಿದೆ 2023 • ISO 27001', remember: 'ಸುರಕ್ಷಿತ ಲಾಗಿನ್', admin: 'ನಿರ್ವಾಹಕ', dpo: 'DPO', regulator: 'ನಿಯಂತ್ರಕ', citizen: 'ನಾಗರಿಕ', selectLang: 'ಭಾಷೆ' },
  ml: { title: 'QS-IDAM', subtitle: 'ക്വാണ്ടം-സേഫ് ഐഡന്റിറ്റി & ആക്സസ് മാനേജ്മെന്റ്', username: 'ഉപയോക്തൃനാമം', password: 'പാസ്‌വേഡ്', signIn: 'സൈൻ ഇൻ', quickAccess: 'ദ്രുത ആക്സസ്', error_creds: 'ഉപയോക്തൃനാമവും പാസ്‌വേഡും നൽകുക', error_conn: 'കണക്ഷൻ പിശക്', error_invalid: 'അസാധുവായ ക്രെഡൻഷ്യലുകൾ', compliance: 'DPDP ആക്ട് 2023 • ISO 27001', remember: 'സുരക്ഷിത ലോഗിൻ', admin: 'അഡ്മിൻ', dpo: 'DPO', regulator: 'റെഗുലേറ്റർ', citizen: 'പൗരൻ', selectLang: 'ഭാഷ' },
  pa: { title: 'QS-IDAM', subtitle: 'ਕੁਆਂਟਮ-ਸੇਫ਼ ਪਛਾਣ ਅਤੇ ਐਕਸੈਸ ਪ੍ਰਬੰਧਨ', username: 'ਵਰਤੋਂਕਾਰ ਨਾਮ', password: 'ਪਾਸਵਰਡ', signIn: 'ਸਾਈਨ ਇਨ', quickAccess: 'ਤੁਰੰਤ ਪਹੁੰਚ', error_creds: 'ਵਰਤੋਂਕਾਰ ਨਾਮ ਅਤੇ ਪਾਸਵਰਡ ਦਰਜ ਕਰੋ', error_conn: 'ਕਨੈਕਸ਼ਨ ਗਲਤੀ', error_invalid: 'ਅਵੈਧ ਕ੍ਰੇਡੈਂਸ਼ੀਅਲ', compliance: 'DPDP ਐਕਟ 2023 • ISO 27001', remember: 'ਸੁਰੱਖਿਅਤ ਲੌਗਇਨ', admin: 'ਐਡਮਿਨ', dpo: 'DPO', regulator: 'ਰੈਗੂਲੇਟਰ', citizen: 'ਨਾਗਰਿਕ', selectLang: 'ਭਾਸ਼ਾ' },
  ur: { title: 'QS-IDAM', subtitle: 'کوانٹم سیف شناخت اور رسائی انتظام', username: 'صارف نام', password: 'پاسورڈ', signIn: 'سائن ان', quickAccess: 'فوری رسائی', error_creds: 'صارف نام اور پاسورڈ درج کریں', error_conn: 'کنکشن خرابی', error_invalid: 'غلط اسناد', compliance: 'DPDP ایکٹ 2023 • ISO 27001', remember: 'محفوظ لاگ ان', admin: 'ایڈمن', dpo: 'DPO', regulator: 'ریگولیٹر', citizen: 'شہری', selectLang: 'زبان' },
  or: { title: 'QS-IDAM', subtitle: 'କ୍ୱାଣ୍ଟମ-ସେଫ ପରିଚୟ & ଆକ୍ସେସ ପରିଚାଳନା', username: 'ଚାଳକ ନାମ', password: 'ପାସୱାର୍ଡ', signIn: 'ସାଇନ ଇନ', quickAccess: 'ଶୀଘ୍ର ଆକ୍ସେସ', error_creds: 'ଚାଳକ ନାମ ଏବଂ ପାସୱାର୍ଡ ଦିଅନ୍ତୁ', error_conn: 'ସଂଯୋଗ ତ୍ରୁଟି', error_invalid: 'ଅବୈଧ ପ୍ରମାଣପତ୍ର', compliance: 'DPDP ଆଇନ 2023 • ISO 27001', remember: 'ସୁରକ୍ଷିତ ଲଗଇନ', admin: 'ଆଡ୍‌ମିନ', dpo: 'DPO', regulator: 'ନିୟନ୍ତ୍ରକ', citizen: 'ନାଗରିକ', selectLang: 'ଭାଷା' },
  as: { title: 'QS-IDAM', subtitle: 'কোৱাণ্টাম-ছেফ পৰিচয় আৰু একচেছ ব্যৱস্থাপনা', username: 'ব্যৱহাৰকাৰী নাম', password: 'পাছৱৰ্ড', signIn: 'ছাইন ইন', quickAccess: 'দ্ৰুত একচেছ', error_creds: 'ব্যৱহাৰকাৰী নাম আৰু পাছৱৰ্ড দিয়ক', error_conn: 'সংযোগ ত্ৰুটি', error_invalid: 'অবৈধ প্ৰমাণপত্ৰ', compliance: 'DPDP আইন 2023 • ISO 27001', remember: 'সুৰক্ষিত লগইন', admin: 'এডমিন', dpo: 'DPO', regulator: 'নিয়ন্ত্ৰক', citizen: 'নাগৰিক', selectLang: 'ভাষা' },
}

const LANG_OPTIONS = [
  { code: 'en', label: 'English', native: 'English' },
  { code: 'hi', label: 'Hindi', native: 'हिन्दी' },
  { code: 'bn', label: 'Bengali', native: 'বাংলা' },
  { code: 'te', label: 'Telugu', native: 'తెలుగు' },
  { code: 'ta', label: 'Tamil', native: 'தமிழ்' },
  { code: 'mr', label: 'Marathi', native: 'मराठी' },
  { code: 'gu', label: 'Gujarati', native: 'ગુજરાતી' },
  { code: 'kn', label: 'Kannada', native: 'ಕನ್ನಡ' },
  { code: 'ml', label: 'Malayalam', native: 'മലയാളം' },
  { code: 'pa', label: 'Punjabi', native: 'ਪੰਜਾਬੀ' },
  { code: 'ur', label: 'Urdu', native: 'اردو' },
  { code: 'or', label: 'Odia', native: 'ଓଡ଼ିଆ' },
  { code: 'as', label: 'Assamese', native: 'অসমীয়া' },
]

export default function Login({ onLogin }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [lang, setLang] = useState('en')

  const t = LOGIN_STRINGS[lang] || LOGIN_STRINGS.en

  const handleSubmit = async (e) => {
    if (e) e.preventDefault()
    setError('')
    setLoading(true)

    // Demo users — always work, no backend needed
    const DEMO = {
      admin: { role: 'SUPER_ADMIN', pass: 'admin123', name: 'System Administrator' },
      dpo: { role: 'DPO', pass: 'dpo123', name: 'Data Protection Officer' },
      regulator: { role: 'REGULATOR', pass: 'reg123', name: 'Regulator' },
      citizen: { role: 'DATA_PRINCIPAL', pass: 'citizen123', name: 'Data Principal' },
    }

    // Check demo users FIRST (instant login, no backend dependency)
    const demo = DEMO[username]
    if (demo && password === demo.pass) {
      const user = { username, role: demo.role, name: demo.name }
      localStorage.setItem('qs_token', 'demo-token-' + username)
      localStorage.setItem('qs_user', JSON.stringify(user))
      setLoading(false)
      onLogin(user, 'demo-token-' + username)
      return
    }

    // For non-demo users, try backend
    try {
      const res = await fetch('/api/v1/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      })
      const data = await res.json()
      if (!res.ok) {
        setError(data.error || t.error_invalid)
        setLoading(false)
        return
      }
      localStorage.setItem('qs_token', data.token)
      localStorage.setItem('qs_user', JSON.stringify(data.user))
      onLogin(data.user, data.token)
    } catch (err) {
      setError(t.error_invalid)
    }
    setLoading(false)
  }

  const demoUsers = [
    { username: 'admin', password: 'admin123', role: 'SUPER_ADMIN', label: t.admin },
    { username: 'dpo', password: 'dpo123', role: 'DPO', label: t.dpo },
    { username: 'regulator', password: 'reg123', role: 'REGULATOR', label: t.regulator },
    { username: 'citizen', password: 'citizen123', role: 'DATA_PRINCIPAL', label: t.citizen },
  ]

  const fillDemo = (u) => {
    setUsername(u.username)
    setPassword(u.password)
    setError('')
    // Auto-login after brief delay for state update
    setTimeout(() => {
      document.querySelector('.login-btn')?.click()
    }, 100)
  }

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
      background: 'linear-gradient(135deg, #0a0e1a 0%, #111a3a 30%, #0d1025 60%, #0a0e1a 100%)',
      fontFamily: "'Inter','Segoe UI',system-ui,sans-serif",
      position: 'relative', overflow: 'hidden',
    }}>
      {/* Animated background particles */}
      <div style={{ position: 'absolute', inset: 0, overflow: 'hidden', pointerEvents: 'none' }}>
        {[...Array(6)].map((_, i) => (
          <div key={i} style={{
            position: 'absolute',
            width: 300 + i * 80, height: 300 + i * 80,
            borderRadius: '50%',
            background: `radial-gradient(circle, ${
              ['rgba(59,130,246,0.08)', 'rgba(139,92,246,0.06)', 'rgba(34,197,94,0.05)'][i % 3]
            } 0%, transparent 70%)`,
            left: `${(i * 23) % 80}%`, top: `${(i * 17) % 70}%`,
            animation: `float${i % 3} ${8 + i * 2}s ease-in-out infinite`,
          }} />
        ))}
      </div>

      <style>{`
        @keyframes float0 { 0%,100% { transform: translateY(0) rotate(0deg); } 50% { transform: translateY(-30px) rotate(5deg); } }
        @keyframes float1 { 0%,100% { transform: translateY(0) rotate(0deg); } 50% { transform: translateY(20px) rotate(-3deg); } }
        @keyframes float2 { 0%,100% { transform: translateX(0); } 50% { transform: translateX(-20px); } }
        @keyframes pulse-glow { 0%,100% { box-shadow: 0 0 20px rgba(59,130,246,0.3); } 50% { box-shadow: 0 0 40px rgba(59,130,246,0.5); } }
        @keyframes slideUp { from { opacity:0; transform:translateY(30px); } to { opacity:1; transform:translateY(0); } }
        @keyframes spin { to { transform: rotate(360deg); } }
        .login-card { animation: slideUp 0.6s ease-out; }
        .login-input:focus { border-color: #3b82f6 !important; box-shadow: 0 0 0 3px rgba(59,130,246,0.15) !important; }
        .login-btn:hover { transform: translateY(-1px); box-shadow: 0 8px 25px rgba(59,130,246,0.3); }
        .demo-chip:hover { background: rgba(59,130,246,0.15) !important; border-color: #3b82f6 !important; }
        .lang-chip:hover { background: rgba(139,92,246,0.15) !important; border-color: #8b5cf6 !important; }
      `}</style>

      <div className="login-card" style={{
        width: 460, maxWidth: '92vw', background: 'rgba(21,29,53,0.95)',
        backdropFilter: 'blur(20px)', borderRadius: 20,
        border: '1px solid rgba(255,255,255,0.08)',
        boxShadow: '0 25px 80px rgba(0,0,0,0.5), 0 0 1px rgba(59,130,246,0.3)',
        padding: '40px 40px 32px', position: 'relative', zIndex: 1,
      }}>

        {/* Language Selector — top of card */}
        <div style={{
          display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 6,
          marginBottom: 24, flexWrap: 'wrap',
        }}>
          <Globe size={13} style={{ color: '#8b5cf6', marginRight: 2 }} />
          {LANG_OPTIONS.map(l => (
            <button key={l.code} className="lang-chip"
              onClick={() => setLang(l.code)}
              style={{
                padding: '3px 8px', fontSize: 10, fontWeight: lang === l.code ? 700 : 500,
                background: lang === l.code ? 'rgba(139,92,246,0.2)' : 'rgba(255,255,255,0.03)',
                border: `1px solid ${lang === l.code ? '#8b5cf6' : 'rgba(255,255,255,0.06)'}`,
                borderRadius: 6, color: lang === l.code ? '#a78bfa' : '#5b6a8a',
                cursor: 'pointer', transition: 'all 0.2s ease',
              }}
            >
              {l.native}
            </button>
          ))}
        </div>

        {/* Logo & Branding */}
        <div style={{ textAlign: 'center', marginBottom: 28 }}>
          <div style={{
            width: 60, height: 60, borderRadius: 16, margin: '0 auto 14px',
            background: 'linear-gradient(135deg, #3b82f6, #8b5cf6)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            animation: 'pulse-glow 3s ease-in-out infinite',
          }}>
            <Shield size={30} color="#fff" />
          </div>
          <h1 style={{ color: '#f0f4ff', fontSize: 22, fontWeight: 800, margin: 0, letterSpacing: '-0.5px' }}>
            {t.title}
          </h1>
          <p style={{ color: '#5b6a8a', fontSize: 12, margin: '4px 0 0', letterSpacing: '0.3px' }}>
            {t.subtitle}
          </p>
        </div>

        {/* Error */}
        {error && (
          <div style={{
            background: 'rgba(239,68,68,0.1)', border: '1px solid rgba(239,68,68,0.3)',
            borderRadius: 10, padding: '10px 14px', marginBottom: 16,
            display: 'flex', alignItems: 'center', gap: 8,
          }}>
            <AlertTriangle size={16} color="#ef4444" />
            <span style={{ color: '#ef4444', fontSize: 13 }}>{error}</span>
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSubmit}>
          <div style={{ marginBottom: 14 }}>
            <label style={{ color: '#8b9cc5', fontSize: 11, fontWeight: 600, display: 'block', marginBottom: 5 }}>
              {t.username}
            </label>
            <div style={{ position: 'relative' }}>
              <User size={16} color="#5b6a8a" style={{ position: 'absolute', left: 14, top: 13 }} />
              <input
                className="login-input"
                type="text" value={username} onChange={e => setUsername(e.target.value)}
                placeholder={t.username}
                required
                style={{
                  width: '100%', padding: '12px 14px 12px 40px', fontSize: 14,
                  background: 'rgba(10,14,26,0.6)', border: '1px solid rgba(255,255,255,0.1)',
                  borderRadius: 10, color: '#f0f4ff', outline: 'none',
                  transition: 'all 0.2s ease', boxSizing: 'border-box',
                }}
              />
            </div>
          </div>

          <div style={{ marginBottom: 22 }}>
            <label style={{ color: '#8b9cc5', fontSize: 11, fontWeight: 600, display: 'block', marginBottom: 5 }}>
              {t.password}
            </label>
            <div style={{ position: 'relative' }}>
              <Lock size={16} color="#5b6a8a" style={{ position: 'absolute', left: 14, top: 13 }} />
              <input
                className="login-input"
                type={showPassword ? 'text' : 'password'}
                value={password} onChange={e => setPassword(e.target.value)}
                placeholder={t.password}
                required
                style={{
                  width: '100%', padding: '12px 44px 12px 40px', fontSize: 14,
                  background: 'rgba(10,14,26,0.6)', border: '1px solid rgba(255,255,255,0.1)',
                  borderRadius: 10, color: '#f0f4ff', outline: 'none',
                  transition: 'all 0.2s ease', boxSizing: 'border-box',
                }}
              />
              <button type="button" onClick={() => setShowPassword(!showPassword)}
                style={{
                  position: 'absolute', right: 12, top: 10, background: 'none',
                  border: 'none', cursor: 'pointer', padding: 4,
                }}>
                {showPassword ? <EyeOff size={16} color="#5b6a8a" /> : <Eye size={16} color="#5b6a8a" />}
              </button>
            </div>
          </div>

          <button className="login-btn" type="submit" disabled={loading}
            style={{
              width: '100%', padding: '14px 0', fontSize: 15, fontWeight: 700,
              background: 'linear-gradient(135deg, #3b82f6, #2563eb)',
              color: '#fff', border: 'none', borderRadius: 10, cursor: 'pointer',
              transition: 'all 0.2s ease', opacity: loading ? 0.7 : 1,
              display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8,
            }}
          >
            {loading ? (
              <span style={{ display: 'inline-block', width: 18, height: 18, border: '2px solid #fff', borderTopColor: 'transparent', borderRadius: '50%', animation: 'spin 0.6s linear infinite' }} />
            ) : (
              <>
                <Zap size={16} />
                {t.signIn}
              </>
            )}
          </button>
        </form>

        {/* Quick Demo Login */}
        <div style={{ marginTop: 24, borderTop: '1px solid rgba(255,255,255,0.06)', paddingTop: 18 }}>
          <p style={{ color: '#5b6a8a', fontSize: 10, textAlign: 'center', margin: '0 0 10px', textTransform: 'uppercase', letterSpacing: 1 }}>
            {t.quickAccess}
          </p>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', justifyContent: 'center' }}>
            {demoUsers.map(u => (
              <button key={u.username} className="demo-chip"
                onClick={() => fillDemo(u)}
                style={{
                  padding: '6px 14px', fontSize: 11, fontWeight: 600,
                  background: 'rgba(255,255,255,0.04)', border: '1px solid rgba(255,255,255,0.08)',
                  borderRadius: 8, color: '#8b9cc5', cursor: 'pointer',
                  transition: 'all 0.2s ease',
                }}
              >
                {u.label}
              </button>
            ))}
          </div>
        </div>

        {/* Footer */}
        <div style={{ textAlign: 'center', marginTop: 20 }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 6 }}>
            <div style={{ width: 6, height: 6, borderRadius: '50%', background: '#22c55e' }} />
            <span style={{ color: '#5b6a8a', fontSize: 10 }}>
              {t.compliance}
            </span>
          </div>
        </div>
      </div>
    </div>
  )
}
