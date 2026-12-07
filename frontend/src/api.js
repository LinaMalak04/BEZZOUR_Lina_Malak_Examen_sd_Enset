// Toutes les requetes passent par la Gateway (point d'entree unique)
export const GATEWAY = 'http://localhost:9999'

async function request(method, path, body) {
  const res = await fetch(GATEWAY + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined,
  })
  const text = await res.text()
  if (!res.ok) throw new Error(text || res.statusText)
  try { return JSON.parse(text) } catch { return text }
}

export const api = {
  // Beneficiaires
  getBeneficiaries: () => request('GET', '/queries/beneficiaries'),
  createBeneficiary: (b) => request('POST', '/commands/beneficiaries', b),
  // Virements
  getTransfers: () => request('GET', '/queries/transfers'),
  createTransfer: (t) => request('POST', '/commands/transfers', t),
  changeStatus: (id, status) => request('PUT', `/commands/transfers/${id}/status/${status}`),
  // Chatbot
  chat: (query) => request('GET', '/chat?query=' + encodeURIComponent(query)),
}
