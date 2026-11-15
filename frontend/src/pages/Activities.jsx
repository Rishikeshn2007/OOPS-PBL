import ManagementPage from '../components/ManagementPage'
import { Badge } from '../components/ui'
import { fmtShort } from '../utils/date'

const CATEGORIES = ['Academic', 'Technical', 'Workshop', 'Cultural', 'Sports', 'Career', 'Community']
const STATUSES = ['Upcoming', 'Ongoing', 'Completed', 'Cancelled']

const columns = [
  {
    key: 'title',
    label: 'Activity',
    render: (r) => (
      <div>
        <div className="strong">{r.title}</div>
        <div className="small faint">{r.organizer}</div>
      </div>
    ),
  },
  { key: 'category', label: 'Category' },
  { key: 'date', label: 'Date', render: (r) => fmtShort(r.date) },
  { key: 'venue', label: 'Venue' },
  { key: 'status', label: 'Status', render: (r) => <Badge>{r.status}</Badge> },
]

const fields = [
  { name: 'title', label: 'Title', required: true, full: true },
  { name: 'category', label: 'Category', type: 'select', options: CATEGORIES, required: true },
  { name: 'date', label: 'Date', type: 'date', required: true },
  { name: 'venue', label: 'Venue', required: true },
  { name: 'organizer', label: 'Organizer', required: true },
  { name: 'status', label: 'Status', type: 'select', options: STATUSES, required: true, full: true },
]

export default function Activities() {
  return (
    <ManagementPage
      title="Activities"
      lead="Campus life, organised."
      accent="Schedule events, workshops and meets."
      collection="activities"
      singular="Activity"
      columns={columns}
      fields={fields}
      searchKeys={['title', 'venue', 'organizer']}
      filters={[
        { key: 'category', label: 'All categories', options: CATEGORIES },
        { key: 'status', label: 'All statuses', options: STATUSES },
      ]}
    />
  )
}
