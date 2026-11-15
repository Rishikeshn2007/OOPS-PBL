import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { request, setTokenProvider } from '../utils/api'
import { firebaseClient } from '../utils/firebase'
const AuthContext = createContext(null)
export function AuthProvider({ children }) {
 const [user, setUser] = useState(null)
 const [loading, setLoading] = useState(true)
 const [error, setError] = useState('')
 const refresh = useCallback(async () => {
  try { const account = await request('/auth/me'); setUser(account); setError(''); return account }
  catch (e) { if (e.status === 401) setUser(null); else setError(e.message); return null }
 }, [])
 useEffect(() => {
  let active = true, unsubscribe
  ;(async () => {
   const account = await refresh()
   if (account?.role !== 'ADMIN' && import.meta.env.VITE_FIREBASE_API_KEY) {
    try {
     const sdk = await firebaseClient()
     setTokenProvider(() => sdk.auth.currentUser?.getIdToken() || null)
     if (active) unsubscribe = sdk.onIdTokenChanged(sdk.auth, () => { if (active) refresh() })
    } catch (e) { if (active) setError(e.message) }
   }
  })().finally(() => { if (active) setLoading(false) })
  return () => { active = false; unsubscribe?.() }
 }, [refresh])
 useEffect(() => {
  const check = () => refresh()
  window.addEventListener('campusly-auth-refresh', check)
  const timer = setInterval(() => { if (user) refresh() }, 30000)
  return () => { clearInterval(timer); window.removeEventListener('campusly-auth-refresh', check) }
 }, [refresh, user])
 const signInWithGoogle = async () => {
  setLoading(true); setError('')
  try {
   await request('/auth/logout', { method: 'POST' })
   const sdk = await firebaseClient()
   const provider = new sdk.GoogleAuthProvider()
   provider.setCustomParameters({ prompt: 'select_account' })
   const result = await sdk.signInWithPopup(sdk.auth, provider)
   setTokenProvider(() => sdk.auth.currentUser?.getIdToken() || null)
   setUser(await request('/auth/me'))
  } catch (e) { setError(e.message) }
  finally { setLoading(false) }
 }
 const signInAdmin = async (email, password) => {
  setLoading(true); setError('')
  try {
   const admin = await request('/auth/admin/login', { method: 'POST', body: JSON.stringify({ email, password }) })
   setTokenProvider(async () => null); setUser(admin)
  } catch (e) { setError(e.message) }
  finally { setLoading(false) }
 }
 const signOut = async () => {
  try {
   await request('/auth/logout', { method: 'POST' })
   setTokenProvider(async () => null); setUser(null); setError('')
   if (import.meta.env.VITE_FIREBASE_API_KEY) { const sdk = await firebaseClient(); await sdk.signOut(sdk.auth) }
  } catch (e) { setError(e.message) }
 }
 return <AuthContext.Provider value={{ user, loading, error, refresh, signInWithGoogle, signInAdmin, signOut }}>{children}</AuthContext.Provider>
}
export function useAuth() { return useContext(AuthContext) }

