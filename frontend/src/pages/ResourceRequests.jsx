import { useState } from 'react'
import { useData } from '../context/DataContext'
import { PageHeader, Card } from '../components/ui'
import EntityForm from '../components/EntityForm'
import { todayISO, fmtHour } from '../utils/date'
export default function ResourceRequests() {
 const { state, mutate, refresh } = useData()
 const [filter, setFilter] = useState('')
 const [message, setMessage] = useState('')
 const fields = [
  { name: 'resourceId', label: 'Resource', type: 'select', required: true, full: true, options: state.resources.filter(r => r.status === 'Available').map(r => ({ value: r.id, label: r.name + ' · ' + r.building })) },
  { name: 'date', label: 'Date', type: 'date', required: true, full: true },
  { name: 'start', label: 'Start', type: 'select', numeric: true, required: true, options: Array.from({ length: 10 }, (_, i) => ({ value: i + 8, label: fmtHour(i + 8) })) },
  { name: 'end', label: 'End', type: 'select', numeric: true, required: true, options: Array.from({ length: 10 }, (_, i) => ({ value: i + 9, label: fmtHour(i + 9) })) },
  { name: 'purpose', label: 'Purpose', required: true, full: true },
 ]
 return <>
  <PageHeader title="My resource requests" lead="Request a campus resource." accent="Track your administrator’s decision here." />
  <div className="approval-grid">
   <Card title="New request">
    <p className="muted">Requests stay pending until approved. An approved request reserves the selected time.</p>
    {message && <p role="status">{message}</p>}
    <EntityForm fields={fields} initial={{ date: todayISO() }} submitLabel="Submit for approval"
     validate={v => v.end <= v.start ? { end: 'End must be after start' } : {}}
     onSubmit={async values => { await mutate('/requests', 'POST', values); setMessage('Request submitted. Status: PENDING.') }} />
   </Card>
   <Card title="Request history">
    <div className="approval-controls"><label>Filter status <select value={filter} onChange={e => setFilter(e.target.value)}><option value="">All</option>{['PENDING', 'APPROVED', 'REJECTED'].map(s => <option key={s}>{s}</option>)}</select></label><button className="link-btn" onClick={() => refresh().catch(() => {})}>Refresh</button></div>
    {state.requests.filter(r => !filter || r.status === filter).map(r => <article className="approval-item" key={r.id}>
     <strong>{state.resources.find(x => x.id === r.resourceId)?.name || r.resourceId}</strong>
     <span className={'request-status status-' + r.status.toLowerCase()}>{r.status}</span>
     <p>{r.date} · {fmtHour(r.start)}–{fmtHour(r.end)}</p><p>{r.purpose}</p>
     {r.reviewNote && <p>Admin note: {r.reviewNote}</p>}
     {r.reviewedAt && <small>Reviewed {new Date(r.reviewedAt).toLocaleString()}</small>}
    </article>)}
    {!state.requests.some(r => !filter || r.status === filter) && <p>No requests in this view.</p>}
   </Card>
  </div>
 </>
}

