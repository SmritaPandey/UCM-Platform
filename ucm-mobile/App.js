/**
 * UCM Mobile — Data Principal App
 * 
 * Purpose-built for DATA PRINCIPALS (citizens/users) only.
 * No admin dashboards, no operational tools.
 * 
 * Screens:
 * 1. My Consents — View/manage your consents with pie chart
 * 2. My Privacy — Privacy score gauge + data usage breakdown
 * 3. Voice — Voice consent grant/revoke 
 * 4. Wallet — Consent wallet + notifications
 * 5. Profile — Settings, grievance filing, language
 */

import React, { useState, useContext, createContext, useEffect } from 'react';
import {
  View, Text, TouchableOpacity, StyleSheet, ScrollView,
  StatusBar, Switch, Platform, TextInput, Alert, ActivityIndicator, Animated, Dimensions
} from 'react-native';
import { NavigationContainer } from '@react-navigation/native';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';

const Tab = createBottomTabNavigator();
const { width: SCREEN_WIDTH } = Dimensions.get('window');

// ================================================================
// THEME SYSTEM
// ================================================================
const THEMES = {
  dark: {
    key: 'dark', label: 'Dark', icon: '🌙',
    bg: '#0a0e1a', surface: '#151d35', surface2: '#1c2545',
    primary: '#3b82f6', accent: '#8b5cf6',
    success: '#22c55e', warning: '#f59e0b', danger: '#ef4444',
    text: '#f0f4ff', textMuted: '#5b6a8a', textDim: '#3a4565',
    border: 'rgba(255,255,255,0.08)',
    statusBar: 'light-content',
    tabBg: '#151d35', tabBorder: 'rgba(255,255,255,0.08)',
  },
  light: {
    key: 'light', label: 'Light', icon: '☀️',
    bg: '#f0f4f8', surface: '#ffffff', surface2: '#f8fafc',
    primary: '#2563eb', accent: '#7c3aed',
    success: '#16a34a', warning: '#d97706', danger: '#dc2626',
    text: '#0f172a', textMuted: '#64748b', textDim: '#94a3b8',
    border: 'rgba(0,0,0,0.08)',
    statusBar: 'dark-content',
    tabBg: '#ffffff', tabBorder: 'rgba(0,0,0,0.08)',
  },
};

const ThemeContext = createContext({ theme: THEMES.dark, themeName: 'dark', setThemeName: () => {} });
const useTheme = () => useContext(ThemeContext);

// ================================================================
// NATIVE SVG-EQUIVALENT CHART COMPONENTS (React Native)
// ================================================================

// Pie Chart rendered with View rotation tricks
function MobilePieChart({ data, size = 120 }) {
  const total = data.reduce((a, d) => a + d.value, 0);
  if (total === 0) return null;
  
  return (
    <View style={{ alignItems: 'center' }}>
      <View style={{ width: size, height: size, borderRadius: size/2, overflow: 'hidden', position: 'relative' }}>
        {/* Conic gradient approximation using segments */}
        {data.map((d, i) => {
          const pct = (d.value / total) * 100;
          const startPct = data.slice(0, i).reduce((a, x) => a + (x.value / total) * 100, 0);
          return (
            <View key={i} style={{
              position: 'absolute', top: 0, left: 0, width: size, height: size,
              borderRadius: size/2,
              borderWidth: size/4,
              borderColor: 'transparent',
              borderTopColor: d.color,
              borderRightColor: pct > 25 ? d.color : 'transparent',
              borderBottomColor: pct > 50 ? d.color : 'transparent',
              borderLeftColor: pct > 75 ? d.color : 'transparent',
              transform: [{ rotate: `${startPct * 3.6}deg` }],
            }} />
          );
        })}
        {/* Center hole for donut */}
        <View style={{ position: 'absolute', top: size*0.25, left: size*0.25, width: size*0.5, height: size*0.5, borderRadius: size*0.25, backgroundColor: THEMES.dark.surface }} />
      </View>
      {/* Legend */}
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'center', gap: 8, marginTop: 10 }}>
        {data.map((d, i) => (
          <View key={i} style={{ flexDirection: 'row', alignItems: 'center', gap: 4 }}>
            <View style={{ width: 8, height: 8, borderRadius: 2, backgroundColor: d.color }} />
            <Text style={{ fontSize: 10, color: THEMES.dark.textMuted }}>{d.label} ({Math.round((d.value/total)*100)}%)</Text>
          </View>
        ))}
      </View>
    </View>
  );
}

// Horizontal bar chart
function MobileBarChart({ data, theme }) {
  const max = Math.max(...data.map(d => d.value), 1);
  return (
    <View style={{ gap: 8 }}>
      {data.map((d, i) => (
        <View key={i}>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', marginBottom: 4 }}>
            <Text style={{ fontSize: 11, color: theme.textMuted }}>{d.label}</Text>
            <Text style={{ fontSize: 11, fontWeight: '700', color: theme.text }}>{d.value}</Text>
          </View>
          <View style={{ height: 8, borderRadius: 4, backgroundColor: theme.surface2 }}>
            <View style={{ height: 8, borderRadius: 4, backgroundColor: d.color || theme.primary, width: `${(d.value / max) * 100}%` }} />
          </View>
        </View>
      ))}
    </View>
  );
}

// Gauge-like score display
function MobileGauge({ score, max = 100, size = 140, label, theme }) {
  const pct = (score / max) * 100;
  const color = pct >= 70 ? theme.success : pct >= 40 ? theme.warning : theme.danger;
  return (
    <View style={{ alignItems: 'center' }}>
      <View style={{
        width: size, height: size, borderRadius: size/2,
        borderWidth: 10, borderColor: theme.surface2,
        alignItems: 'center', justifyContent: 'center',
        position: 'relative',
      }}>
        {/* Colored arc overlay */}
        <View style={{
          position: 'absolute', top: -10, left: -10,
          width: size, height: size, borderRadius: size/2,
          borderWidth: 10,
          borderColor: 'transparent',
          borderTopColor: color,
          borderRightColor: pct > 25 ? color : 'transparent',
          borderBottomColor: pct > 50 ? color : 'transparent',
          borderLeftColor: pct > 75 ? color : 'transparent',
          transform: [{ rotate: '-45deg' }],
        }} />
        <Text style={{ fontSize: 28, fontWeight: '800', color: theme.text }}>{score}</Text>
        <Text style={{ fontSize: 10, color: theme.textMuted }}>{label}</Text>
      </View>
    </View>
  );
}

// ================================================================
// DATA
// ================================================================
const MY_CONSENTS = [
  { id: 'C-001', org: 'HDFC Bank', sector: 'BFSI', purpose: 'KYC Verification', status: 'GRANTED', date: '2024-01-15', expiry: '2025-01-15' },
  { id: 'C-002', org: 'Apollo Hospital', sector: 'Healthcare', purpose: 'Medical Records', status: 'GRANTED', date: '2024-02-20', expiry: '2025-02-20' },
  { id: 'C-003', org: 'Flipkart', sector: 'E-Commerce', purpose: 'Purchase History', status: 'GRANTED', date: '2024-03-10', expiry: '2025-03-10' },
  { id: 'C-004', org: 'Jio Telecom', sector: 'Telecom', purpose: 'Usage Analytics', status: 'REVOKED', date: '2024-01-05', expiry: '—' },
  { id: 'C-005', org: 'Paytm', sector: 'Fintech', purpose: 'Transaction Data', status: 'GRANTED', date: '2024-04-15', expiry: '2025-04-15' },
  { id: 'C-006', org: 'Swiggy', sector: 'E-Commerce', purpose: 'Order Preferences', status: 'DENIED', date: '2024-05-01', expiry: '—' },
  { id: 'C-007', org: 'Govt Portal', sector: 'Government', purpose: 'Identity Verification', status: 'GRANTED', date: '2024-06-01', expiry: '2025-06-01' },
];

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
];

// ================================================================
// SCREEN 1: MY CONSENTS (Data Principal View)
// ================================================================
function MyConsentsScreen() {
  const { theme } = useTheme();
  const s = makeStyles(theme);
  const [filter, setFilter] = useState('ALL');

  const granted = MY_CONSENTS.filter(c => c.status === 'GRANTED').length;
  const revoked = MY_CONSENTS.filter(c => c.status === 'REVOKED').length;
  const denied = MY_CONSENTS.filter(c => c.status === 'DENIED').length;
  const filtered = filter === 'ALL' ? MY_CONSENTS : MY_CONSENTS.filter(c => c.status === filter);

  return (
    <ScrollView style={s.screen} contentContainerStyle={s.screenContent}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />
      <Text style={s.screenTitle}>My Consents</Text>
      <Text style={s.screenSubtitle}>Your data sharing permissions under DPDP Act 2023</Text>

      {/* Consent Summary with Pie Chart */}
      <View style={[s.card, { padding: 16, marginBottom: 16 }]}>
        <Text style={{ fontSize: 13, fontWeight: '700', color: theme.text, marginBottom: 12 }}>📊 Consent Overview</Text>
        <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-around' }}>
          <View style={{ alignItems: 'center' }}>
            <View style={{ width: 100, height: 100, borderRadius: 50, borderWidth: 8, borderColor: theme.surface2, alignItems: 'center', justifyContent: 'center' }}>
              <Text style={{ fontSize: 24, fontWeight: '800', color: theme.text }}>{MY_CONSENTS.length}</Text>
              <Text style={{ fontSize: 9, color: theme.textMuted }}>Total</Text>
            </View>
          </View>
          <View style={{ gap: 8 }}>
            <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
              <View style={{ width: 10, height: 10, borderRadius: 2, backgroundColor: theme.success }} />
              <Text style={{ fontSize: 12, color: theme.text }}>Granted: <Text style={{ fontWeight: '700' }}>{granted}</Text></Text>
            </View>
            <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
              <View style={{ width: 10, height: 10, borderRadius: 2, backgroundColor: theme.danger }} />
              <Text style={{ fontSize: 12, color: theme.text }}>Revoked: <Text style={{ fontWeight: '700' }}>{revoked}</Text></Text>
            </View>
            <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
              <View style={{ width: 10, height: 10, borderRadius: 2, backgroundColor: theme.warning }} />
              <Text style={{ fontSize: 12, color: theme.text }}>Denied: <Text style={{ fontWeight: '700' }}>{denied}</Text></Text>
            </View>
          </View>
        </View>
        {/* Bar breakdown by sector */}
        <View style={{ marginTop: 16 }}>
          <MobileBarChart data={[
            { label: 'E-Commerce', value: MY_CONSENTS.filter(c => c.sector === 'E-Commerce').length, color: theme.primary },
            { label: 'BFSI', value: MY_CONSENTS.filter(c => c.sector === 'BFSI').length, color: theme.accent },
            { label: 'Healthcare', value: MY_CONSENTS.filter(c => c.sector === 'Healthcare').length, color: theme.success },
            { label: 'Telecom', value: MY_CONSENTS.filter(c => c.sector === 'Telecom').length, color: theme.warning },
            { label: 'Government', value: MY_CONSENTS.filter(c => c.sector === 'Government').length, color: '#06b6d4' },
            { label: 'Fintech', value: MY_CONSENTS.filter(c => c.sector === 'Fintech').length, color: '#ec4899' },
          ]} theme={theme} />
        </View>
      </View>

      {/* Filter Tabs */}
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 16 }}>
        <View style={{ flexDirection: 'row', gap: 8 }}>
          {['ALL', 'GRANTED', 'REVOKED', 'DENIED'].map(f => (
            <TouchableOpacity key={f} onPress={() => setFilter(f)}
              style={[s.card, { paddingVertical: 6, paddingHorizontal: 14 },
                filter === f && { borderColor: theme.primary, backgroundColor: theme.primary + '18' }]}>
              <Text style={{ fontSize: 11, fontWeight: '600', color: filter === f ? theme.primary : theme.textMuted }}>{f}</Text>
            </TouchableOpacity>
          ))}
        </View>
      </ScrollView>

      {/* Consent Cards */}
      {filtered.map(c => (
        <View key={c.id} style={[s.card, { padding: 16, marginBottom: 10 }]}>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
            <Text style={{ fontSize: 14, fontWeight: '700', color: theme.text }}>{c.org}</Text>
            <View style={{ paddingHorizontal: 8, paddingVertical: 2, borderRadius: 4,
              backgroundColor: c.status === 'GRANTED' ? theme.success + '20' : c.status === 'REVOKED' ? theme.danger + '20' : theme.warning + '20' }}>
              <Text style={{ fontSize: 10, fontWeight: '700',
                color: c.status === 'GRANTED' ? theme.success : c.status === 'REVOKED' ? theme.danger : theme.warning }}>
                {c.status === 'GRANTED' ? '✅' : c.status === 'REVOKED' ? '❌' : '⛔'} {c.status}
              </Text>
            </View>
          </View>
          <Text style={{ fontSize: 11, color: theme.textMuted }}>Purpose: {c.purpose}</Text>
          <Text style={{ fontSize: 11, color: theme.textMuted }}>Sector: {c.sector} • Since: {c.date}</Text>
          {c.status === 'GRANTED' && (
            <TouchableOpacity style={{ marginTop: 10, backgroundColor: theme.danger + '15', paddingVertical: 8, borderRadius: 6, alignItems: 'center' }}>
              <Text style={{ fontSize: 11, fontWeight: '700', color: theme.danger }}>🔄 Revoke Consent</Text>
            </TouchableOpacity>
          )}
        </View>
      ))}

      <View style={{ backgroundColor: theme.success + '10', borderRadius: 8, padding: 10, marginTop: 8, alignItems: 'center' }}>
        <Text style={{ fontSize: 10, color: theme.success, textAlign: 'center' }}>🛡️ DPDP Act 2023 • Your data, your rights • Easy withdrawal anytime</Text>
      </View>
    </ScrollView>
  );
}

// ================================================================
// SCREEN 2: MY PRIVACY SCORE
// ================================================================
function MyPrivacyScreen() {
  const { theme } = useTheme();
  const s = makeStyles(theme);
  const granted = MY_CONSENTS.filter(c => c.status === 'GRANTED').length;
  const total = MY_CONSENTS.length;
  const privacyScore = Math.round(((total - granted) / total) * 80 + 20); // Higher = more privacy

  return (
    <ScrollView style={s.screen} contentContainerStyle={s.screenContent}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />
      <Text style={s.screenTitle}>My Privacy Score</Text>
      <Text style={s.screenSubtitle}>How well is your data protected?</Text>

      {/* Privacy Score Gauge */}
      <View style={[s.card, { padding: 20, alignItems: 'center', marginBottom: 16 }]}>
        <MobileGauge score={privacyScore} max={100} size={160} label="Privacy Index" theme={theme} />
        <Text style={{ fontSize: 12, color: theme.textMuted, marginTop: 12, textAlign: 'center' }}>
          {privacyScore >= 70 ? '🟢 Your privacy is well-protected' : privacyScore >= 40 ? '🟡 Some data is shared — review as needed' : '🔴 Many consents active — consider revoking'}
        </Text>
      </View>

      {/* Data Usage Breakdown */}
      <View style={[s.card, { padding: 16, marginBottom: 16 }]}>
        <Text style={{ fontSize: 13, fontWeight: '700', color: theme.text, marginBottom: 12 }}>📊 Data Usage Breakdown</Text>
        <MobileBarChart data={[
          { label: 'KYC / Identity', value: 2, color: theme.primary },
          { label: 'Transaction Data', value: 1, color: theme.accent },
          { label: 'Medical Records', value: 1, color: theme.success },
          { label: 'Usage Analytics', value: 1, color: theme.warning },
          { label: 'Purchase History', value: 1, color: theme.danger },
        ]} theme={theme} />
      </View>

      {/* Privacy Tips */}
      <Text style={{ fontSize: 14, fontWeight: '700', color: theme.text, marginBottom: 12 }}>💡 Privacy Tips</Text>
      {[
        { tip: 'Review consents monthly — revoke unused permissions', icon: '🔄' },
        { tip: 'Use voice consent for secure, recorded authorization', icon: '🎤' },
        { tip: 'Check data processing purposes before granting consent', icon: '🔍' },
        { tip: 'File a grievance if data is misused', icon: '📝' },
      ].map((t, i) => (
        <View key={i} style={[s.card, { flexDirection: 'row', alignItems: 'center', gap: 10, padding: 14, marginBottom: 8 }]}>
          <Text style={{ fontSize: 20 }}>{t.icon}</Text>
          <Text style={{ flex: 1, fontSize: 12, color: theme.textMuted, lineHeight: 18 }}>{t.tip}</Text>
        </View>
      ))}

      {/* Your Rights */}
      <View style={[s.card, { padding: 16, marginTop: 8, backgroundColor: theme.accent + '10', borderColor: theme.accent + '30' }]}>
        <Text style={{ fontSize: 13, fontWeight: '700', color: theme.accent, marginBottom: 8 }}>⚖️ Your Rights Under DPDP Act</Text>
        {['Right to Access your data', 'Right to Correction of data', 'Right to Erasure (be forgotten)', 'Right to Data Portability', 'Right to Grievance Redressal'].map((r, i) => (
          <View key={i} style={{ flexDirection: 'row', alignItems: 'center', gap: 8, paddingVertical: 4 }}>
            <Text style={{ fontSize: 14 }}>✅</Text>
            <Text style={{ fontSize: 12, color: theme.text }}>{r}</Text>
          </View>
        ))}
      </View>
    </ScrollView>
  );
}

// ================================================================
// SCREEN 3: VOICE CONSENT
// ================================================================
function VoiceConsentScreen() {
  const { theme } = useTheme();
  const [recording, setRecording] = useState(false);
  const [language, setLanguage] = useState('en');
  const [mode, setMode] = useState('grant');
  const [transcript, setTranscript] = useState('');
  const s = makeStyles(theme);

  const toggleRecording = () => {
    if (!recording) {
      setTranscript('');
      setRecording(true);
      setTimeout(() => {
        setTranscript(mode === 'grant'
          ? 'I consent to the processing of my personal data for KYC verification purposes.'
          : 'I wish to withdraw my consent for data processing.'
        );
        setRecording(false);
      }, 3000);
    } else {
      setRecording(false);
    }
  };

  return (
    <ScrollView style={s.screen} contentContainerStyle={s.screenContent}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />
      <Text style={s.screenTitle}>Voice Consent</Text>
      <Text style={s.screenSubtitle}>Speak to grant or withdraw consent — DPDP Act Section 6</Text>

      {/* Mode Toggle */}
      <View style={{ flexDirection: 'row', gap: 10, marginBottom: 20 }}>
        <TouchableOpacity
          style={[s.card, { flex: 1, alignItems: 'center', padding: 14 },
            mode === 'grant' && { borderColor: theme.success, backgroundColor: theme.success + '15' }]}
          onPress={() => setMode('grant')}>
          <Text style={{ fontSize: 13, fontWeight: '700', color: mode === 'grant' ? theme.success : theme.textMuted }}>✅ Grant</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[s.card, { flex: 1, alignItems: 'center', padding: 14 },
            mode === 'revoke' && { borderColor: theme.danger, backgroundColor: theme.danger + '15' }]}
          onPress={() => setMode('revoke')}>
          <Text style={{ fontSize: 13, fontWeight: '700', color: mode === 'revoke' ? theme.danger : theme.textMuted }}>❌ Revoke</Text>
        </TouchableOpacity>
      </View>

      {/* Mic Button */}
      <TouchableOpacity
        style={{
          width: 150, height: 150, borderRadius: 75, alignSelf: 'center',
          backgroundColor: recording ? (mode === 'grant' ? theme.success : theme.danger) : theme.primary,
          alignItems: 'center', justifyContent: 'center',
          ...Platform.select({
            ios: { shadowColor: theme.primary, shadowOffset: { width: 0, height: 0 }, shadowOpacity: 0.5, shadowRadius: 25 },
            android: { elevation: 12 },
          }),
        }}
        onPress={toggleRecording} activeOpacity={0.8}>
        <Text style={{ fontSize: 54 }}>{recording ? '⏹' : '🎤'}</Text>
      </TouchableOpacity>
      <Text style={{ marginTop: 16, fontSize: 15, fontWeight: '600', color: theme.text, textAlign: 'center' }}>
        {recording ? '🔴 Recording... Speak Now' : 'Tap to Record'}
      </Text>

      {/* Language Quick Select */}
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginTop: 28, marginBottom: 24 }}>
        <View style={{ flexDirection: 'row', gap: 8 }}>
          {LANGUAGES.slice(0, 8).map(lang => (
            <TouchableOpacity key={lang.code}
              style={[s.card, { paddingVertical: 8, paddingHorizontal: 16 },
                language === lang.code && { borderColor: theme.primary, backgroundColor: theme.primary + '18' }]}
              onPress={() => setLanguage(lang.code)}>
              <Text style={{ color: language === lang.code ? theme.primary : theme.textMuted, fontSize: 13, fontWeight: '600' }}>{lang.native}</Text>
            </TouchableOpacity>
          ))}
        </View>
      </ScrollView>

      {/* Transcript */}
      {transcript ? (
        <View style={[s.card, { padding: 18, marginBottom: 20 }]}>
          <Text style={{ fontSize: 12, color: theme.textMuted, fontWeight: '600', marginBottom: 8 }}>📝 Transcript</Text>
          <Text style={{ fontSize: 14, color: theme.text, lineHeight: 22 }}>{transcript}</Text>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginTop: 12 }}>
            <View style={{ backgroundColor: theme.success + '20', paddingHorizontal: 10, paddingVertical: 4, borderRadius: 6 }}>
              <Text style={{ fontSize: 11, fontWeight: '700', color: theme.success }}>
                Intent: {mode === 'grant' ? '✅ GRANT' : '❌ REVOKE'}
              </Text>
            </View>
            <Text style={{ fontSize: 11, color: theme.textMuted }}>Confidence: 94.7%</Text>
          </View>
        </View>
      ) : null}

      <View style={{ backgroundColor: theme.success + '10', borderWidth: 1, borderColor: theme.success + '30', borderRadius: 10, padding: 12, alignItems: 'center' }}>
        <Text style={{ fontSize: 11, color: theme.success, fontWeight: '500', textAlign: 'center' }}>
          🛡️ No Dark Patterns • Clear Language • Easy Withdrawal • DPDP Act Compliant
        </Text>
      </View>
    </ScrollView>
  );
}

// ================================================================
// SCREEN 4: WALLET & NOTIFICATIONS
// ================================================================
function WalletScreen() {
  const { theme } = useTheme();
  const s = makeStyles(theme);

  const notifications = [
    { id: 1, title: 'Consent Expiring', msg: 'Your HDFC Bank KYC consent expires in 30 days', time: '1h ago', type: 'warning' },
    { id: 2, title: 'Consent Granted', msg: 'Successfully granted consent to Govt Portal', time: '3h ago', type: 'success' },
    { id: 3, title: 'Data Access Request', msg: 'Flipkart accessed your purchase history', time: '1d ago', type: 'info' },
    { id: 4, title: 'Privacy Alert', msg: 'New data processing detected by Paytm', time: '2d ago', type: 'danger' },
    { id: 5, title: 'Consent Revoked', msg: 'Your Jio Telecom usage analytics consent was revoked', time: '3d ago', type: 'success' },
  ];

  return (
    <ScrollView style={s.screen} contentContainerStyle={s.screenContent}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />
      <Text style={s.screenTitle}>Consent Wallet</Text>
      <Text style={s.screenSubtitle}>Your digital consent portfolio & activity log</Text>

      {/* Wallet Summary */}
      <View style={[s.card, { padding: 20, marginBottom: 16, borderLeftWidth: 4, borderLeftColor: theme.primary }]}>
        <Text style={{ fontSize: 12, color: theme.textMuted, marginBottom: 4 }}>🏦 Total Digital Consents</Text>
        <Text style={{ fontSize: 32, fontWeight: '800', color: theme.text }}>{MY_CONSENTS.length}</Text>
        <View style={{ flexDirection: 'row', gap: 16, marginTop: 12 }}>
          {[
            { label: 'Active', count: MY_CONSENTS.filter(c => c.status === 'GRANTED').length, color: theme.success },
            { label: 'Revoked', count: MY_CONSENTS.filter(c => c.status === 'REVOKED').length, color: theme.danger },
            { label: 'Denied', count: MY_CONSENTS.filter(c => c.status === 'DENIED').length, color: theme.warning },
          ].map((s2, i) => (
            <View key={i} style={{ alignItems: 'center' }}>
              <Text style={{ fontSize: 18, fontWeight: '700', color: s2.color }}>{s2.count}</Text>
              <Text style={{ fontSize: 10, color: theme.textMuted }}>{s2.label}</Text>
            </View>
          ))}
        </View>
      </View>

      {/* Sector-wise distribution bar chart */}
      <View style={[s.card, { padding: 16, marginBottom: 16 }]}>
        <Text style={{ fontSize: 13, fontWeight: '700', color: theme.text, marginBottom: 12 }}>📊 Consents by Sector</Text>
        <MobileBarChart data={[
          { label: 'BFSI', value: 1, color: theme.primary },
          { label: 'Healthcare', value: 1, color: theme.success },
          { label: 'E-Commerce', value: 2, color: theme.accent },
          { label: 'Telecom', value: 1, color: theme.warning },
          { label: 'Fintech', value: 1, color: theme.danger },
          { label: 'Government', value: 1, color: '#06b6d4' },
        ]} theme={theme} />
      </View>

      {/* Notifications */}
      <Text style={{ fontSize: 14, fontWeight: '700', color: theme.text, marginBottom: 12 }}>🔔 Recent Activity</Text>
      {notifications.map(n => (
        <View key={n.id} style={[s.card, { flexDirection: 'row', gap: 12, padding: 14, marginBottom: 8 }]}>
          <Text style={{ fontSize: 20 }}>{n.type === 'warning' ? '⚠️' : n.type === 'success' ? '✅' : n.type === 'danger' ? '🚨' : 'ℹ️'}</Text>
          <View style={{ flex: 1 }}>
            <Text style={{ fontSize: 13, fontWeight: '600', color: theme.text }}>{n.title}</Text>
            <Text style={{ fontSize: 11, color: theme.textMuted, marginTop: 2 }}>{n.msg}</Text>
            <Text style={{ fontSize: 10, color: theme.textDim, marginTop: 4 }}>{n.time}</Text>
          </View>
        </View>
      ))}
    </ScrollView>
  );
}

// ================================================================
// SCREEN 5: PROFILE, LANGUAGE, GRIEVANCE
// ================================================================
function ProfileScreen() {
  const { theme, themeName, setThemeName } = useTheme();
  const s = makeStyles(theme);
  const [activeLang, setActiveLang] = useState('en');
  const [grievanceText, setGrievanceText] = useState('');
  const [showGrievance, setShowGrievance] = useState(false);

  return (
    <ScrollView style={s.screen} contentContainerStyle={s.screenContent}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />
      <Text style={s.screenTitle}>My Profile</Text>
      <Text style={s.screenSubtitle}>Settings, language, and grievance filing</Text>

      {/* User Info */}
      <View style={[s.card, { padding: 20, marginBottom: 16, alignItems: 'center' }]}>
        <View style={{ width: 60, height: 60, borderRadius: 30, backgroundColor: theme.primary + '25',
          alignItems: 'center', justifyContent: 'center', marginBottom: 8 }}>
          <Text style={{ fontSize: 28 }}>👤</Text>
        </View>
        <Text style={{ fontSize: 16, fontWeight: '700', color: theme.text }}>Data Principal</Text>
        <Text style={{ fontSize: 11, color: theme.textMuted }}>citizen@example.com</Text>
        <View style={{ marginTop: 8, paddingHorizontal: 10, paddingVertical: 4, borderRadius: 8, backgroundColor: theme.success + '18' }}>
          <Text style={{ fontSize: 10, fontWeight: '700', color: theme.success }}>✅ DPDP Verified Citizen</Text>
        </View>
      </View>

      {/* Theme */}
      <Text style={{ fontSize: 12, fontWeight: '700', color: theme.primary, textTransform: 'uppercase', letterSpacing: 1, marginBottom: 10 }}>Appearance</Text>
      <View style={{ flexDirection: 'row', gap: 10, marginBottom: 24 }}>
        {Object.values(THEMES).map(t => (
          <TouchableOpacity key={t.key} onPress={() => setThemeName(t.key)} activeOpacity={0.7}
            style={[s.card, { flex: 1, padding: 14, alignItems: 'center',
              borderColor: themeName === t.key ? theme.primary : theme.border,
              backgroundColor: themeName === t.key ? theme.primary + '12' : theme.surface }]}>
            <Text style={{ fontSize: 24, marginBottom: 4 }}>{t.icon}</Text>
            <Text style={{ fontSize: 12, fontWeight: '700', color: themeName === t.key ? theme.primary : theme.text }}>{t.label}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Language Selection */}
      <Text style={{ fontSize: 12, fontWeight: '700', color: theme.primary, textTransform: 'uppercase', letterSpacing: 1, marginBottom: 10 }}>Language</Text>
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 24 }}>
        <View style={{ flexDirection: 'row', gap: 8 }}>
          {LANGUAGES.map(lang => (
            <TouchableOpacity key={lang.code}
              style={[s.card, { paddingVertical: 8, paddingHorizontal: 14 },
                activeLang === lang.code && { borderColor: theme.primary, backgroundColor: theme.primary + '18' }]}
              onPress={() => setActiveLang(lang.code)}>
              <Text style={{ color: activeLang === lang.code ? theme.primary : theme.textMuted, fontSize: 12, fontWeight: '600' }}>
                {lang.native}
              </Text>
            </TouchableOpacity>
          ))}
        </View>
      </ScrollView>

      {/* File Grievance */}
      <Text style={{ fontSize: 12, fontWeight: '700', color: theme.primary, textTransform: 'uppercase', letterSpacing: 1, marginBottom: 10 }}>Grievance</Text>
      <View style={[s.card, { padding: 16, marginBottom: 16 }]}>
        <Text style={{ fontSize: 13, fontWeight: '600', color: theme.text, marginBottom: 8 }}>📝 File a Grievance</Text>
        <Text style={{ fontSize: 11, color: theme.textMuted, marginBottom: 12 }}>
          Under DPDP Act 2023, you have the right to file a grievance against any Data Fiduciary.
        </Text>
        {!showGrievance ? (
          <TouchableOpacity onPress={() => setShowGrievance(true)}
            style={{ backgroundColor: theme.accent + '15', paddingVertical: 10, borderRadius: 8, alignItems: 'center' }}>
            <Text style={{ fontSize: 12, fontWeight: '700', color: theme.accent }}>✍️ Start Filing</Text>
          </TouchableOpacity>
        ) : (
          <View>
            <TextInput
              placeholder="Describe your grievance..."
              placeholderTextColor={theme.textDim}
              multiline numberOfLines={4}
              value={grievanceText}
              onChangeText={setGrievanceText}
              style={{
                backgroundColor: theme.surface2, borderWidth: 1, borderColor: theme.border,
                borderRadius: 8, padding: 12, color: theme.text, fontSize: 13,
                textAlignVertical: 'top', minHeight: 100, marginBottom: 12,
              }}
            />
            <TouchableOpacity
              onPress={() => { Alert.alert('Submitted', 'Your grievance has been filed successfully.'); setShowGrievance(false); setGrievanceText(''); }}
              style={{ backgroundColor: theme.primary, borderRadius: 8, padding: 12, alignItems: 'center' }}>
              <Text style={{ color: '#fff', fontSize: 13, fontWeight: '700' }}>📤 Submit Grievance</Text>
            </TouchableOpacity>
          </View>
        )}
      </View>

      {/* App Info */}
      <View style={{ marginTop: 16, alignItems: 'center', paddingVertical: 20 }}>
        <Text style={{ fontSize: 14, fontWeight: '700', color: theme.text }}>UCM Mobile v2.0.0</Text>
        <Text style={{ fontSize: 11, color: theme.textMuted, marginTop: 4 }}>QShield AI — Data Principal App</Text>
        <Text style={{ fontSize: 11, color: theme.textMuted, marginTop: 2 }}>DPDP Act 2023 • Your Data, Your Rights</Text>
      </View>
    </ScrollView>
  );
}

// ================================================================
// LOGIN SCREEN — Data Principal Auth
// ================================================================
function LoginScreen({ onLogin, theme }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [lang, setLang] = useState('en');

  const handleLogin = async () => {
    if (!username || !password) { setError('Enter username and password'); return; }
    setLoading(true); setError('');
    try {
      const res = await fetch('http://localhost:9090/api/v1/auth/login', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.error || 'Login failed'); setLoading(false); return; }
      onLogin(data.user, data.token);
    } catch (e) { setError('Connection error'); }
    setLoading(false);
  };

  return (
    <ScrollView style={{ flex: 1, backgroundColor: theme.bg }}
      contentContainerStyle={{ justifyContent: 'center', padding: 32, minHeight: '100%' }}>
      <StatusBar barStyle={theme.statusBar} backgroundColor={theme.bg} />

      <View style={{ alignItems: 'center', marginBottom: 32 }}>
        <View style={{ width: 60, height: 60, borderRadius: 16, backgroundColor: theme.primary + '25', alignItems: 'center', justifyContent: 'center', marginBottom: 12 }}>
          <Text style={{ fontSize: 28 }}>🛡️</Text>
        </View>
        <Text style={{ fontSize: 22, fontWeight: '800', color: theme.text }}>UCM Citizen</Text>
        <Text style={{ fontSize: 11, color: theme.textMuted, marginTop: 4, textAlign: 'center' }}>Data Principal Portal — DPDP Act 2023</Text>
      </View>

      {error ? (
        <View style={{ backgroundColor: theme.danger + '15', borderRadius: 10, padding: 10, marginBottom: 16, borderWidth: 1, borderColor: theme.danger + '30' }}>
          <Text style={{ color: theme.danger, fontSize: 12, textAlign: 'center' }}>⚠️ {error}</Text>
        </View>
      ) : null}

      <TextInput placeholder="Username" placeholderTextColor={theme.textDim}
        value={username} onChangeText={setUsername} autoCapitalize="none"
        style={{ backgroundColor: theme.surface, borderWidth: 1, borderColor: theme.border, borderRadius: 10, padding: 14, fontSize: 14, color: theme.text, marginBottom: 12 }} />
      <TextInput placeholder="Password" placeholderTextColor={theme.textDim}
        value={password} onChangeText={setPassword} secureTextEntry
        style={{ backgroundColor: theme.surface, borderWidth: 1, borderColor: theme.border, borderRadius: 10, padding: 14, fontSize: 14, color: theme.text, marginBottom: 20 }} />

      <TouchableOpacity onPress={handleLogin} disabled={loading}
        style={{ backgroundColor: theme.primary, borderRadius: 10, padding: 16, alignItems: 'center', opacity: loading ? 0.7 : 1 }}>
        {loading ? <ActivityIndicator color="#fff" /> :
          <Text style={{ color: '#fff', fontSize: 15, fontWeight: '700' }}>⚡ Sign In</Text>}
      </TouchableOpacity>

      <Text style={{ textAlign: 'center', color: theme.textDim, fontSize: 10, marginTop: 24, marginBottom: 10, textTransform: 'uppercase', letterSpacing: 1 }}>Quick Demo Access</Text>
      <View style={{ flexDirection: 'row', justifyContent: 'center', gap: 8 }}>
        <TouchableOpacity onPress={() => { setUsername('citizen'); setPassword('citizen123'); setError(''); }}
          style={{ backgroundColor: theme.surface, borderWidth: 1, borderColor: theme.border, borderRadius: 8, paddingHorizontal: 14, paddingVertical: 8 }}>
          <Text style={{ color: theme.textMuted, fontSize: 11, fontWeight: '600' }}>👤 Citizen</Text>
        </TouchableOpacity>
      </View>

      <Text style={{ textAlign: 'center', color: theme.textDim, fontSize: 9, marginTop: 24 }}>DPDP Act 2023 • Your Data, Your Rights</Text>
    </ScrollView>
  );
}

// ================================================================
// STYLES
// ================================================================
function makeStyles(t) {
  return StyleSheet.create({
    screen: { flex: 1, backgroundColor: t.bg },
    screenContent: { paddingHorizontal: 20, paddingTop: 60, paddingBottom: 100 },
    screenTitle: { fontSize: 26, fontWeight: '800', color: t.text, marginBottom: 4 },
    screenSubtitle: { fontSize: 13, color: t.textMuted, marginBottom: 24 },
    card: { backgroundColor: t.surface, borderRadius: 12, borderWidth: 1, borderColor: t.border },
  });
}

// ================================================================
// MAIN APP — Data Principal Only
// ================================================================
function TabIcon({ label, focused }) {
  const icons = {
    'My Consents': focused ? '📋' : '📄',
    'Privacy': focused ? '🛡️' : '🔒',
    'Voice': focused ? '🎤' : '🎙️',
    'Wallet': focused ? '💼' : '📁',
    'Profile': focused ? '👤' : '🧑',
  };
  return <Text style={{ fontSize: 22 }}>{icons[label] || '📱'}</Text>;
}

export default function App() {
  const [themeName, setThemeName] = useState('dark');
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const theme = THEMES[themeName];

  const handleLogin = (u, t) => { setUser(u); setToken(t); };

  const navTheme = {
    dark: themeName !== 'light',
    colors: { primary: theme.primary, background: theme.bg, card: theme.surface, text: theme.text, border: theme.border, notification: theme.danger },
  };

  if (!user) {
    return (
      <ThemeContext.Provider value={{ theme, themeName, setThemeName }}>
        <LoginScreen onLogin={handleLogin} theme={theme} />
      </ThemeContext.Provider>
    );
  }

  return (
    <ThemeContext.Provider value={{ theme, themeName, setThemeName }}>
      <NavigationContainer theme={navTheme}>
        <Tab.Navigator
          screenOptions={({ route }) => ({
            headerShown: false,
            tabBarIcon: ({ focused }) => <TabIcon label={route.name} focused={focused} />,
            tabBarActiveTintColor: theme.primary,
            tabBarInactiveTintColor: theme.textMuted,
            tabBarStyle: {
              backgroundColor: theme.tabBg, borderTopColor: theme.tabBorder,
              height: Platform.OS === 'ios' ? 85 : 65,
              paddingBottom: Platform.OS === 'ios' ? 20 : 8, paddingTop: 8,
            },
            tabBarLabelStyle: { fontSize: 10, fontWeight: '600' },
          })}>
          <Tab.Screen name="My Consents" component={MyConsentsScreen} />
          <Tab.Screen name="Privacy" component={MyPrivacyScreen} />
          <Tab.Screen name="Voice" component={VoiceConsentScreen} />
          <Tab.Screen name="Wallet" component={WalletScreen} />
          <Tab.Screen name="Profile" component={ProfileScreen} />
        </Tab.Navigator>
      </NavigationContainer>
    </ThemeContext.Provider>
  );
}
