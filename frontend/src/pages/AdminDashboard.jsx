import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useData } from '../context/DataContext'
import { PageHeader, Card } from '../components/ui'
import { fmtHour } from '../utils/date'
export default function AdminDashboard() {
 const { state, mutate, refresh } = useData()
 const [error, setError] = useState('')
 const [busy, setBusy] = useState('')
 const [filter, setFilter] = useState('PENDING')
 const [notes, setNotes] = useState({})
 const review = async (path, status, note) => {
  setBusy(path); setError('')
  try { await mutate(path, 'PUT', { status, note }) } catch (e) { setError(e.message) } finally { setBusy('') }
 }
 const actions = (path, note) => <div className="approval-controls">
  <button className="btn btn-primary" disabled={!!busy} onClick={() => review(path, 'APPROVED', note)}>Approve</button>
  <button className="btn btn-secondary" disabled={!!busy} onClick={() => review(path, 'REJECTED', note)}>Reject</button>
 </div>
 return <>
  <PageHeader title="Admin dashboard" lead="Review registrations and resource requests." accent="Manage campus access and reservations." />
  <div className="approval-controls"><Link to="/resources">Manage resources ({state.resources.length})</Link><Link to="/bookings">Monitor bookings ({state.bookings.length})</Link><button className="link-btn" onClick={() => refresh().catch(() => {})}>Refresh dashboard</button></div>
  {error && <p role="alert" className="error-text">{error}</p>}
  <label>Show status <select value={filter} onChange={e => setFilter(e.target.value)}><option value="">All</option>{['PENDING','APPROVED','REJECTED'].map(s => <option key={s}>{s}</option>)}</select></label>
  <div className="approval-grid">
   <Card title={'User registrations · ' + state.users.filter(u => u.status === 'PENDING').length + ' pending'}>
    {state.users.filter(u => !filter || u.status === filter).map(u => <article className="approval-item" key={u.uid}>
     <strong>{u.name}</strong><p>{u.email}</p><span className={'request-status status-' + u.status.toLowerCase()}>{u.status}</span>
     {actions('/admin/users/' + encodeURIComponent(u.uid))}
    </article>)}
    {!state.users.some(u => !filter || u.status === filter) && <p>No registrations in this view.</p>}
   </Card>
   <Card title={'Resource requests · ' + state.requests.filter(r => r.status === 'PENDING').length + ' pending'}>
    {state.requests.filter(r => !filter || r.status === filter).map(r => <article className="approval-item" key={r.id}>
     <strong>{state.resources.find(x => x.id === r.resourceId)?.name || r.resourceId}</strong>
     <span className={'request-status status-' + r.status.toLowerCase()}>{r.status}</span>
     <p>{r.email}</p><p>{r.date} · {fmtHour(r.start)}–{fmtHour(r.end)}</p><p>{r.purpose}</p>
     {r.status === 'PENDING' ? <><label>Review note (optional)<input maxLength={500} value={notes[r.id] || ''} onChange={e => setNotes({ ...notes, [r.id]: e.target.value })} /></label>{actions('/admin/requests/' + r.id, notes[r.id])}</> : <p>{r.reviewNote} {r.reviewedAt && '· ' + new Date(r.reviewedAt).toLocaleString()}</p>}
    </article>)}
    {!state.requests.some(r => !filter || r.status === filter) && <p>No resource requests in this view.</p>}
   </Card>
  </div>
 </>
}

