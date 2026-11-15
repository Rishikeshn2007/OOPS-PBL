import ManagementPage from '../components/ManagementPage'
import { Avatar, Badge } from '../components/ui'
import { DEPARTMENTS } from '../data/mock'

const columns = [
  {
    key: 'name',
    label: 'Student',
    render: (r) => (
      <div className="person">
        <Avatar name={r.name} />
        <div>
          <div className="strong">{r.name}</div>
          <div className="small faint">{r.email}</div>
        </div>
      </div>
    ),
  },
  { key: 'usn', label: 'USN' },
  { key: 'department', label: 'Department' },
  { key: 'year', label: 'Year', render: (r) => `Year ${r.year}` },
  { key: 'status', label: 'Status', render: (r) => <Badge>{r.status}</Badge> },
]

const fields = [
  { name: 'name', label: 'Full name', required: true, full: true },
  { name: 'usn', label: 'USN', required: true, placeholder: 'U25E01CS101' },
  { name: 'email', label: 'Email', type: 'email', required: true },
  { name: 'department', label: 'Department', type: 'select', options: DEPARTMENTS, required: true },
  { name: 'year', label: 'Year', type: 'number', min: 1, max: 4, required: true },
  { name: 'status', label: 'Status', type: 'select', options: ['Active', 'On leave', 'Alumni'], required: true },
]

export default function Students() {
  return (
    <ManagementPage
      title="Students"
      lead="Every learner, one place."
      accent="Enrol, update and track student records."
      collection="students"
      singular="Student"
      columns={columns}
      fields={fields}
      searchKeys={['name', 'usn', 'email']}
      searchPlaceholder="Search by name, USN or email…"
      filters={[
        { key: 'department', label: 'All departments', options: DEPARTMENTS },
        { key: 'year', label: 'All years', options: ['1', '2', '3', '4'] },
        { key: 'status', label: 'All statuses', options: ['Active', 'On leave', 'Alumni'] },
      ]}
    />
  )
}
