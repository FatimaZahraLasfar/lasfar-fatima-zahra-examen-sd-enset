// Toutes les requêtes passent par l'API Gateway (Spring Cloud Gateway)
const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080'

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (res.status === 204) return null
  let body = null
  try { body = await res.json() } catch { /* corps vide */ }
  if (!res.ok) throw new Error(body?.error || `Erreur HTTP ${res.status}`)
  return body
}

export const beneficiariesApi = {
  list: (keyword = '') =>
    request(`/api/beneficiaries${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ''}`),
  create: (b) => request('/api/beneficiaries', { method: 'POST', body: JSON.stringify(b) }),
  update: (id, b) => request(`/api/beneficiaries/${id}`, { method: 'PUT', body: JSON.stringify(b) }),
  remove: (id) => request(`/api/beneficiaries/${id}`, { method: 'DELETE' }),
}

export const transfersApi = {
  list: ({ status = '', beneficiaryId = '' } = {}) => {
    const p = new URLSearchParams()
    if (status) p.set('status', status)
    if (beneficiaryId) p.set('beneficiaryId', beneficiaryId)
    const qs = p.toString()
    return request(`/api/transfers${qs ? `?${qs}` : ''}`)
  },
  create: (t) => request('/api/transfers', { method: 'POST', body: JSON.stringify(t) }),
  execute: (id) => request(`/api/transfers/${id}/execute`, { method: 'PUT' }),
  reject: (id, reason) =>
    request(`/api/transfers/${id}/reject${reason ? `?reason=${encodeURIComponent(reason)}` : ''}`, { method: 'PUT' }),
  cancel: (id) => request(`/api/transfers/${id}/cancel`, { method: 'PUT' }),
}

export const chatApi = {
  send: (conversationId, message) =>
    request('/api/chat', { method: 'POST', body: JSON.stringify({ conversationId, message }) }),
}

// La projection (côté lecture CQRS) est asynchrone : petite pause avant de recharger
export const afterWrite = (fn) => new Promise((r) => setTimeout(() => r(fn()), 500))
