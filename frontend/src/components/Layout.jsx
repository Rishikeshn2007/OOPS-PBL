import { useEffect } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import Navbar from './Navbar'
import { useAuth } from '../context/AuthContext'
import { DataProvider } from '../context/DataContext'

export default function Layout() {
  const { user, loading } = useAuth()
  const { pathname } = useLocation()

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  if (loading) return <p className="container">Checking access…</p>
  if (!user) return <Navigate to="/login" replace />
  if (user.status !== 'APPROVED') return <Navigate to="/approval" replace />

  return (
    <DataProvider key={user.uid}><div className="app-shell">
      <a href="#main" className="skip-link">
        Skip to content
      </a>
      <Navbar />
      <main id="main" className="container page">
        <Outlet />
      </main>
      <footer className="footer container">
        <span>© 2026 Campusly</span>
        <span>Smart Campus Management</span>
      </footer>
    </div></DataProvider>
  )
}
