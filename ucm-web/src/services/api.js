const API_BASE = '/api/v1';

async function request(url, options = {}) {
  const response = await fetch(`${API_BASE}${url}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  if (!response.ok) {
    const err = await response.text();
    throw new Error(err || response.statusText);
  }
  return response.json();
}

export const api = {
  // Sectors
  getSectors: () => request('/sectors'),
  getSector: (id) => request(`/sectors/${id}`),
  getConsentTemplate: (id) => request(`/sectors/${id}/consent-template`),
  getFormSchema: (id, lang = 'en') => request(`/sectors/${id}/form-schema?language=${lang}`),

  // Consent
  createConsent: (data) => request('/consent', { method: 'POST', body: JSON.stringify(data) }),
  getConsent: (id) => request(`/consent/${id}`),
  grantConsent: (id) => request(`/consent/${id}/grant`, { method: 'POST' }),
  revokeConsent: (id) => request(`/consent/${id}/revoke`, { method: 'POST' }),
  getConsentDashboard: () => request('/consent/dashboard'),
  getConsentByPrincipal: (id) => request(`/consent/principal/${id}`),

  // Voice
  captureVoiceConsent: (formData) => fetch(`${API_BASE}/consent/voice`, { method: 'POST', body: formData }).then(r => r.json()),
  revokeVoiceConsent: (formData) => fetch(`${API_BASE}/consent/revoke/voice`, { method: 'POST', body: formData }).then(r => r.json()),
  transcribe: (formData) => fetch(`${API_BASE}/voice/transcribe`, { method: 'POST', body: formData }).then(r => r.json()),

  // Platform
  getLanguages: () => request('/languages'),
  detectLanguage: (text) => request('/languages/detect', { method: 'POST', body: JSON.stringify({ text }) }),
  translate: (text, source, target) => request('/languages/translate', { method: 'POST', body: JSON.stringify({ text, source, target }) }),

  // Audit
  getAuditLog: () => request('/audit'),
  validateAuditChain: () => request('/audit/validate'),

  // Health
  health: () => request('/health'),
};
