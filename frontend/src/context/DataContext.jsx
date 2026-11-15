import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { useAuth } from './AuthContext'
import { request } from '../utils/api'
const DataContext = createContext(null)
const EMPTY = { students: [], faculty: [], courses: [], resources: [], activities: [], bookings: [], notifications: [], requests: [], users: [] }
export function DataProvider({ children }) {
  const { user } = useAuth()
  const [state, setState] = useState(EMPTY)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const refresh = useCallback(async () => {
    try {
      const [data, requests, users] = await Promise.all([request('/state'), request('/requests'), user.role === 'ADMIN' ? request('/admin/users') : Promise.resolve([])])
      setState({ ...EMPTY, ...data, requests, users }); setError('')
    }
    catch (e) { setError(e.message); throw e }
    finally { setLoading(false) }
  }, [user.uid, user.role])
  useEffect(() => { refresh().catch(() => {}) }, [refresh])
  const mutate = useCallback(async (path, method, body) => {
    try {
      const saved = await request(path, { method, ...(body ? { body: JSON.stringify(body) } : {}) })
      await refresh()
      return saved
    } catch (e) { setError(e.message); throw e }
  }, [refresh])
  const add = useCallback((c, item) => mutate(`/${c}`, 'POST', item), [mutate])
  const update = useCallback((c, id, item) => mutate(`/${c}/${id}`, 'PUT', item), [mutate])
  const remove = useCallback((c, id) => mutate(`/${c}/${id}`, 'DELETE'), [mutate])
  const markAllRead = useCallback(() => {}, [])
  const value = useMemo(() => ({ state, add, update, remove, mutate, markAllRead, refresh }), [state, add, update, remove, mutate, markAllRead, refresh])
  return <DataContext.Provider value={value}>
    {error && <div role="alert" style={{ padding: 16, background: '#fff0ed', color: '#a22' }}>{error} <button onClick={() => refresh().catch(() => {})}>Retry connection</button> <button onClick={() => setError('')}>Dismiss</button></div>}
    {loading ? <p style={{ padding: 30 }}>Connecting to Campusly database…</p> : children}
  </DataContext.Provider>
}
export function useData() {
  const ctx = useContext(DataContext)
  if (!ctx) throw new Error('useData must be used inside DataProvider')
  return ctx
}
