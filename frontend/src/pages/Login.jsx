import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { LogoMark } from '../components/Logo'
export default function Login({ admin = false }) {
 const { user, loading, error, signInWithGoogle, signInAdmin } = useAuth()
 const [email, setEmail] = useState('')
 const [password, setPassword] = useState('')
 if (user) return <Navigate to={user.status !== 'APPROVED' ? '/approval' : user.role === 'ADMIN' ? '/admin' : '/resources'} replace />
 return <main className="login"><div className="login-card">
  <div className="login-brand"><LogoMark size={36} /><span className="brand-name">Campusly</span></div>
  <h1 className="login-title">{admin ? 'Admin sign in' : 'Your campus, simplified.'}</h1>
  <p className="page-lead">{admin ? 'Use your configured administrator Gmail and Campusly admin password.' : 'Sign in with Google to request access. An administrator must approve your registration.'}</p>
  {admin ? <form className="approval-form" onSubmit={e => { e.preventDefault(); signInAdmin(email, password) }}>
   <label>Administrator Gmail<input type="email" autoComplete="username" value={email} onChange={e => setEmail(e.target.value)} required /></label>
   <label>Admin password<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} required maxLength={72} /></label>
   <button className="google-btn" disabled={loading}>Sign in to dashboard</button>
  </form> : <button className="google-btn" onClick={signInWithGoogle} disabled={loading}>{loading ? 'Connecting…' : 'Continue with Google'}</button>}
  {error && <p role="alert" className="error-text">{error}</p>}
  <p className="small faint login-note"><Link to={admin ? '/login' : '/admin/login'}>{admin ? 'User Google sign-in' : 'Administrator sign-in'}</Link></p>
 </div></main>
}

