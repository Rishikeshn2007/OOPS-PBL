let tokenProvider = async () => null
export function setTokenProvider(provider) { tokenProvider = provider }
export async function request(path, options = {}) {
 let token = null
 if (path !== '/auth/admin/login' && path !== '/auth/logout') {
  try { token = await tokenProvider() }
  catch {
   const error = new Error('Your Google session expired. Please sign in again.')
   error.status = 401
   if (path !== '/auth/me') window.dispatchEvent(new Event('campusly-auth-refresh'))
   throw error
  }
 }
 const response = await fetch(`/api${path}`, {
  ...options, credentials: 'same-origin',
  headers: { 'Content-Type': 'application/json', 'X-Campusly-Request': 'true',
   ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers },
 })
 if (!response.ok) {
  const body = await response.json().catch(() => ({}))
  const error = new Error(body.message || `Request failed (${response.status})`)
  error.status = response.status
  if (path !== '/auth/me' && (response.status === 401 || response.status === 403)) window.dispatchEvent(new Event('campusly-auth-refresh'))
  throw error
 }
 return response.status === 204 ? null : response.json()
}

