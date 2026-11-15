import { useMemo } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useData } from '../context/DataContext'
import { Card, StatCard, Badge } from '../components/ui'
import Icon from '../components/Icon'
import { fmtHour, fromISO, relativeDay, todayISO } from '../utils/date'

function greeting() {
  const h = new Date().getHours()
  if (h < 12) return 'Good morning'
  if (h < 17) return 'Good afternoon'
  return 'Good evening'
}

export default function Dashboard() {
  const { user } = useAuth()
  const { state } = useData()
  const today = todayISO()

  const stats = useMemo(() => {
    const classrooms = state.resources.filter((r) => r.type === 'Classroom')
    return {
      students: state.students.length,
      faculty: state.faculty.length,
      courses: state.courses.length,
      classrooms: classrooms.length,
      available: classrooms.filter((r) => r.status === 'Available').length,
      bookingsToday: state.bookings.filter((b) => b.date === today).length,
      active: state.students.filter((s) => s.status === 'Active').length,
    }
  }, [state, today])

  const upcoming = useMemo(
    () =>
      state.activities
        .filter((a) => a.date >= today && a.status !== 'Cancelled' && a.status !== 'Completed')
        .sort((a, b) => a.date.localeCompare(b.date))
        .slice(0, 5),
    [state.activities, today],
  )

  const recent = useMemo(
    () =>
      state.activities
        .filter((a) => a.date <= today && a.status !== 'Cancelled')
        .sort((a, b) => b.date.localeCompare(a.date))
        .slice(0, 5),
    [state.activities, today],
  )

  const todays = useMemo(
    () =>
      state.bookings
        .filter((b) => b.date === today)
        .sort((a, b) => a.start - b.start)
        .map((b) => ({ ...b, resource: state.resources.find((r) => r.id === b.resourceId) })),
    [state.bookings, state.resources, today],
  )

  const byDept = useMemo(() => {
    const m = {}
    state.students.forEach((s) => (m[s.department] = (m[s.department] || 0) + 1))
    const rows = Object.entries(m).sort((a, b) => b[1] - a[1])
    const max = Math.max(1, ...rows.map((r) => r[1]))
    return rows.map(([dept, n]) => ({ dept, n, pct: (n / max) * 100 }))
  }, [state.students])

  const first = user?.name?.split(' ')[0] || 'there'

  return (
    <>
      <div className="hero">
        <h1 className="hero-title">
          {greeting()},
          <br />
          <span className="grad-text">{first}</span>
          <span className="dot-accent">.</span>
        </h1>
        <p className="page-lead">
          <strong>Your campus at a glance.</strong> <em>Everything that matters today, in one place.</em>
        </p>
      </div>

      <div className="grid-stats">
        <StatCard label="Students" value={stats.students} hint={`${stats.active} active`} icon="cap" />
        <StatCard label="Faculty" value={stats.faculty} hint="Across all departments" icon="users" />
        <StatCard label="Courses" value={stats.courses} hint="This semester" icon="book" />
        <StatCard label="Classrooms" value={stats.classrooms} hint={`${stats.available} available`} icon="building" />
        <StatCard label="Bookings today" value={stats.bookingsToday} hint="Rooms & labs" icon="calendar" />
      </div>

      <div className="grid-2">
        <div className="stack">
          <Card
            title="Upcoming events"
            action={
              <Link to="/activities" className="link-btn">
                View all
              </Link>
            }
          >
            {upcoming.length ? (
              <ul className="list">
                {upcoming.map((a) => {
                  const dt = fromISO(a.date)
                  return (
                    <li key={a.id} className="list-item">
                      <div className="date-chip" aria-hidden="true">
                        <span className="date-chip-day">{dt.getDate()}</span>
                        <span className="date-chip-mon">{dt.toLocaleDateString('en-IN', { month: 'short' })}</span>
                      </div>
                      <div className="list-main">
                        <div className="strong">{a.title}</div>
                        <div className="small faint">
                          {relativeDay(a.date)} · {a.venue}
                        </div>
                      </div>
                      <Badge>{a.status}</Badge>
                    </li>
                  )
                })}
              </ul>
            ) : (
              <p className="muted">No upcoming events.</p>
            )}
          </Card>

          <Card
            title="Today’s bookings"
            action={
              <Link to="/bookings" className="link-btn">
                Open calendar
              </Link>
            }
          >
            {todays.length ? (
              <ul className="list">
                {todays.map((b) => (
                  <li key={b.id} className="list-item">
                    <div className="time-chip">
                      <Icon name="clock" size={14} />
                      {fmtHour(b.start)} – {fmtHour(b.end)}
                    </div>
                    <div className="list-main">
                      <div className="strong">{b.resource?.name || 'Removed resource'}</div>
                      <div className="small faint">
                        {b.purpose} · {b.bookedBy}
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="muted">Nothing booked for today.</p>
            )}
          </Card>
        </div>

        <div className="stack">
          <Card title="Recent activities">
            {recent.length ? (
              <ul className="list">
                {recent.map((a) => (
                  <li key={a.id} className="list-item">
                    <span className="timeline-dot" aria-hidden="true" />
                    <div className="list-main">
                      <div className="strong">{a.title}</div>
                      <div className="small faint">
                        {a.category} · {a.venue}
                      </div>
                    </div>
                    <span className="small faint nowrap">{relativeDay(a.date)}</span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="muted">No recent activity.</p>
            )}
          </Card>

          <Card title="Students by department">
            <ul className="bars">
              {byDept.map((r) => (
                <li key={r.dept} className="bar-row">
                  <span className="bar-label">{r.dept}</span>
                  <div className="bar-track" aria-hidden="true">
                    <div className="bar-fill" style={{ width: `${r.pct}%` }} />
                  </div>
                  <span className="bar-value">{r.n}</span>
                </li>
              ))}
            </ul>
          </Card>
        </div>
      </div>
    </>
  )
}
