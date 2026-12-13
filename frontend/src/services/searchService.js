const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const TOKEN_KEY = 'agent_token';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (t) => localStorage.setItem(TOKEN_KEY, t);
export const clearToken = () => localStorage.removeItem(TOKEN_KEY);

async function parse(res) {
  const data = await res.json().catch(() => ({}));
  if (res.status === 401) {
    clearToken();
    const err = new Error(data.error || 'Session expirée, reconnectez-vous.');
    err.status = 401;
    throw err;
  }
  if (!res.ok) throw new Error(data.error || `Erreur HTTP ${res.status}`);
  return data;
}

function authHeaders(extra = {}) {
  const token = getToken();
  return token ? { ...extra, Authorization: `Bearer ${token}` } : extra;
}

async function api(path, options = {}) {
  return parse(await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: authHeaders(options.headers || {}),
  }));
}

export async function login(email, password) {
  const res = await fetch(`${API_BASE}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });
  const data = await parse(res);
  setToken(data.token);
  return data.agent;
}

export async function me() {
  return api('/api/auth/me');
}

export async function searchProcedure(payload) {
  return api('/api/search', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
}

export async function sendFeedback(payload) {
  return api('/api/feedback', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
}

export async function listDocuments() {
  return api('/api/documents');
}

export async function listDepartments() {
  return api('/api/departments');
}

export async function uploadDocument(formData) {
  return api('/api/documents/upload', { method: 'POST', body: formData });
}

export async function deleteDocument(id) {
  return api(`/api/documents/${id}`, { method: 'DELETE' });
}

export async function checkHealth() {
  return parse(await fetch(`${API_BASE}/api/health`));
}

export async function getDocument(id) {
  return api(`/api/documents/${id}`);
}

export async function listConversations() {
  return api('/api/conversations');
}

export async function getConversation(id) {
  return api(`/api/conversations/${id}`);
}

export async function listSaved() {
  return api('/api/saved');
}

export async function saveProcedure(documentId) {
  return api('/api/saved', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ documentId }),
  });
}

export async function unsaveProcedure(documentId) {
  return api(`/api/saved/${documentId}`, { method: 'DELETE' });
}

export async function changePassword(currentPassword, newPassword) {
  return api('/api/auth/change-password', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ currentPassword, newPassword }),
  });
}
