import ManagementPage from '../components/ManagementPage'
import { useData } from '../context/DataContext'
import { DEPARTMENTS } from '../data/mock'

function Instructor({ id }) {
  const { state } = useData()
  return state.faculty.find(f => f.id === id)?.name || 'Unassigned'
}

function Seats({ row }) {
  const pct = Math.min(100, Math.round((row.enrolled / row.seats) * 100))
  return (
    <div className="seats">
      <div className="bar-track" aria-hidden="true">
        <div className="bar-fill" style={{ width: `${pct}%` }} />
      </div>
      <span className="small muted">
        {row.enrolled}/{row.seats}
      </span>
    </div>
  )
}

const columns = [
  {
    key: 'title',
    label: 'Course',
    render: (r) => (
      <div>
        <div className="strong">{r.title}</div>
        <div className="small faint">{r.code}</div>
      </div>
    ),
  },
  { key: 'department', label: 'Department' },
  { key: 'facultyId', label: 'Instructor', render: (r) => <Instructor id={r.facultyId} /> },
  { key: 'semester', label: 'Sem', render: (r) => `Sem ${r.semester}` },
  { key: 'credits', label: 'Credits' },
  { key: 'enrolled', label: 'Enrolment', render: (r) => <Seats row={r} /> },
]

export default function Courses() {
  const { state } = useData()
  const fields = [
    { name: 'title', label: 'Course title', required: true, full: true },
    { name: 'code', label: 'Course code', required: true, placeholder: 'CS201' },
    { name: 'department', label: 'Department', type: 'select', options: DEPARTMENTS, required: true },
    {
      name: 'facultyId',
      label: 'Instructor',
      type: 'select',
      options: state.faculty.map((f) => ({ value: f.id, label: f.name })),
      required: true,
      full: true,
    },
    { name: 'semester', label: 'Semester', type: 'number', min: 1, max: 8, required: true },
    { name: 'credits', label: 'Credits', type: 'number', min: 1, max: 6, required: true },
    { name: 'seats', label: 'Total seats', type: 'number', min: 1, required: true },
    { name: 'enrolled', label: 'Enrolled', type: 'number', min: 0, required: true },
  ]

  return (
    <ManagementPage
      title="Courses"
      lead="Curriculum, simplified."
      accent="Plan courses, instructors and seat capacity."
      collection="courses"
      singular="Course"
      columns={columns}
      fields={fields}
      searchKeys={['title', 'code', 'department']}
      searchPlaceholder="Search by title, code or instructor…"
      filters={[
        { key: 'department', label: 'All departments', options: DEPARTMENTS },
        { key: 'semester', label: 'All semesters', options: ['1', '2', '3', '4', '5', '6', '7', '8'] },
      ]}
    />
  )
}
