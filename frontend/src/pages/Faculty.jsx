import ManagementPage from '../components/ManagementPage'
import { Avatar, Badge } from '../components/ui'
import { DEPARTMENTS } from '../data/mock'

const DESIGNATIONS = ['Professor', 'Associate Professor', 'Assistant Professor', 'Lecturer']

const columns = [
  {
    key: 'name',
    label: 'Faculty',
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
  { key: 'department', label: 'Department' },
  { key: 'designation', label: 'Designation' },
  { key: 'status', label: 'Status', render: (r) => <Badge>{r.status}</Badge> },
]

const fields = [
  { name: 'name', label: 'Full name', required: true, full: true },
  { name: 'email', label: 'Email', type: 'email', required: true, full: true },
  { name: 'department', label: 'Department', type: 'select', options: DEPARTMENTS, required: true },
  { name: 'designation', label: 'Designation', type: 'select', options: DESIGNATIONS, required: true },
  { name: 'status', label: 'Status', type: 'select', options: ['Active', 'On leave'], required: true },
]

export default function Faculty() {
  return (
    <ManagementPage
      title="Faculty"
      lead="The people who teach."
      accent="Manage profiles, departments and availability."
      collection="faculty"
      singular="Faculty"
      columns={columns}
      fields={fields}
      searchKeys={['name', 'email', 'designation']}
      searchPlaceholder="Search faculty…"
      filters={[
        { key: 'department', label: 'All departments', options: DEPARTMENTS },
        { key: 'designation', label: 'All designations', options: DESIGNATIONS },
        { key: 'status', label: 'All statuses', options: ['Active', 'On leave'] },
      ]}
    />
  )
}
