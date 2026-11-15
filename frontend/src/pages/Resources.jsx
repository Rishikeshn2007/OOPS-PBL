import ManagementPage from '../components/ManagementPage'
import { Badge } from '../components/ui'
import { BUILDINGS } from '../data/mock'

export const RESOURCE_TYPES = ['Classroom', 'Lab', 'Seminar Hall', 'Auditorium', 'Meeting Room', 'Equipment']

const columns = [
  {
    key: 'name',
    label: 'Resource',
    render: (r) => (
      <div>
        <div className="strong">{r.name}</div>
        <div className="small faint">{r.building}</div>
      </div>
    ),
  },
  { key: 'type', label: 'Type' },
  { key: 'capacity', label: 'Capacity', render: (r) => `${r.capacity} ${r.type === 'Equipment' ? 'units' : 'seats'}` },
  { key: 'status', label: 'Status', render: (r) => <Badge>{r.status}</Badge> },
]

const fields = [
  { name: 'name', label: 'Name', required: true, full: true },
  { name: 'type', label: 'Type', type: 'select', options: RESOURCE_TYPES, required: true },
  { name: 'building', label: 'Building', type: 'select', options: BUILDINGS, required: true },
  { name: 'capacity', label: 'Capacity', type: 'number', min: 1, required: true },
  { name: 'status', label: 'Status', type: 'select', options: ['Available', 'Maintenance'], required: true },
]

export default function Resources() {
  return (
    <ManagementPage
      title="Resources"
      lead="Rooms, labs and halls."
      accent="Keep every campus space accounted for."
      collection="resources"
      singular="Resource"
      columns={columns}
      fields={fields}
      searchKeys={['name', 'type', 'building']}
      filters={[
        { key: 'type', label: 'All types', options: RESOURCE_TYPES },
        { key: 'building', label: 'All buildings', options: BUILDINGS },
        { key: 'status', label: 'All statuses', options: ['Available', 'Maintenance'] },
      ]}
    />
  )
}
