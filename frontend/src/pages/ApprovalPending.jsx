import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
export default function ApprovalPending() {
 const { user, loading, error, refresh, signOut } = useAuth()
 if (loading) return <p className="container">Checking account…</p>
 if (!user) return <Navigate to="/login" replace />
 if (user.status === 'APPROVED') return <Navigate to={user.role === 'ADMIN' ? '/admin' : '/resources'} replace />
 return <main className="login"><div className="login-card">
  <h1>{user.status === 'REJECTED' ? 'Registration rejected' : 'Awaiting admin approval'}</h1>
  <p>{user.email}</p><p>Registration status: <strong>{user.status}</strong>.</p>
  <p>{user.status === 'REJECTED' ? 'Contact your campus administrator about access.' : 'Your registration has been sent for review. Access will open after approval.'}</p>
  {error && <p role="alert">{error}</p>}
  <button className="google-btn" onClick={refresh}>Check approval status</button>
  <button className="link-btn" onClick={signOut}>Sign out</button>
 </div></main>
}

