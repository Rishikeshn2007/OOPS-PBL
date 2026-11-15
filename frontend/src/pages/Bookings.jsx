import { useMemo, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { useData } from '../context/DataContext'
import { Card, PageHeader, EmptyState } from '../components/ui'
import Button, { IconButton } from '../components/Button'
import Modal, { ConfirmDialog } from '../components/Modal'
import EntityForm from '../components/EntityForm'
import { FilterSelect } from '../components/Toolbar'
import { RESOURCE_TYPES } from './Resources'
import { addDays, fmtHour, fmtLong, fmtMonth, fromISO, pad, toISO, todayISO } from '../utils/date'

const OPEN = 8 // first bookable hour
const CLOSE = 18 // campus closes
const HOURS = Array.from({ length: CLOSE - OPEN }, (_, i) => OPEN + i)
const WEEKDAYS = ['S', 'M', 'T', 'W', 'T', 'F', 'S']

function MiniCalendar({ selected, onSelect, counts }) {
  const sel = fromISO(selected)
  const [view, setView] = useState(new Date(sel.getFullYear(), sel.getMonth(), 1))
  const today = todayISO()

  const cells = useMemo(() => {
    const first = new Date(view.getFullYear(), view.getMonth(), 1)
    const days = new Date(view.getFullYear(), view.getMonth() + 1, 0).getDate()
    const out = Array.from({ length: first.getDay() }, () => null)
    for (let d = 1; d <= days; d++) out.push(`${view.getFullYear()}-${pad(view.getMonth() + 1)}-${pad(d)}`)
    return out
  }, [view])

  const shift = (n) => setView(new Date(view.getFullYear(), view.getMonth() + n, 1))

  return (
    <div className="cal">
      <div className="cal-head">
        <strong>{fmtMonth(view)}</strong>
        <div className="cal-nav">
          <IconButton icon="left" label="Previous month" onClick={() => shift(-1)} />
          <IconButton icon="right" label="Next month" onClick={() => shift(1)} />
        </div>
      </div>
      <div className="cal-grid" role="grid" aria-label={fmtMonth(view)}>
        {WEEKDAYS.map((w, i) => (
          <span key={i} className="cal-weekday" aria-hidden="true">
            {w}
          </span>
        ))}
        {cells.map((iso, i) =>
          iso ? (
            <button
              key={iso}
              type="button"
              className={`cal-day ${iso === selected ? 'selected' : ''} ${iso === today ? 'today' : ''}`}
              aria-label={`${fmtLong(iso)}${counts[iso] ? `, ${counts[iso]} bookings` : ''}`}
              aria-pressed={iso === selected}
              onClick={() => onSelect(iso)}
            >
              {Number(iso.slice(8))}
              {counts[iso] ? <span className="cal-dot" aria-hidden="true" /> : null}
            </button>
          ) : (
            <span key={`e${i}`} />
          ),
        )}
      </div>
      <Button
        variant="secondary"
        size="sm"
        className="cal-today"
        onClick={() => {
          onSelect(today)
          setView(new Date())
        }}
      >
        Jump to today
      </Button>
    </div>
  )
}

export default function Bookings() {
  const { user } = useAuth()
  const { state, add, remove } = useData()
  const [selected, setSelected] = useState(todayISO())
  const [type, setType] = useState('')
  const [editor, setEditor] = useState(null) // prefill values
  const [toCancel, setToCancel] = useState(null)

  const today = todayISO()
  const nowHour = new Date().getHours()

  const counts = useMemo(() => {
    const m = {}
    state.bookings.forEach((b) => (m[b.date] = (m[b.date] || 0) + 1))
    return m
  }, [state.bookings])

  const resources = state.resources.filter((r) => !type || r.type === type)
  const dayBookings = useMemo(
    () => state.bookings.filter((b) => b.date === selected).sort((a, b) => a.start - b.start),
    [state.bookings, selected],
  )

  const isPast = (h) => selected < today || (selected === today && h < nowHour)

  const freeSlots = useMemo(() => {
    let n = 0
    state.resources.forEach((r) => {
      if (r.status !== 'Available') return
      HOURS.forEach((h) => {
        if (selected < today || (selected === today && h < nowHour)) return
        if (!dayBookings.some((b) => b.resourceId === r.id && h >= b.start && h < b.end)) n++
      })
    })
    return n
  }, [state.resources, dayBookings, selected, today, nowHour])

  const fields = [
    {
      name: 'resourceId',
      label: 'Resource',
      type: 'select',
      options: state.resources.filter((r) => r.status === 'Available').map((r) => ({ value: r.id, label: `${r.name} · ${r.building}` })),
      required: true,
      full: true,
    },
    { name: 'date', label: 'Date', type: 'date', required: true, full: true },
    {
      name: 'start',
      label: 'Start',
      type: 'select',
      numeric: true,
      options: HOURS.map((h) => ({ value: h, label: fmtHour(h) })),
      required: true,
    },
    {
      name: 'end',
      label: 'End',
      type: 'select',
      numeric: true,
      options: HOURS.map((h) => ({ value: h + 1, label: fmtHour(h + 1) })),
      required: true,
    },
    { name: 'purpose', label: 'Purpose', required: true, full: true, placeholder: 'e.g. DSA lecture' },
    { name: 'bookedBy', label: 'Booked by', required: true, full: true },
  ]

  const validate = (v) => {
    const errs = {}
    if (v.end <= v.start) errs.end = 'End must be after start'
    if (v.date < today) errs.date = 'Choose today or a future date'
    else if (v.date === today && v.start < nowHour) errs.start = 'That time has already passed'
    const clash = state.bookings.find(
      (b) => b.resourceId === v.resourceId && b.date === v.date && v.start < b.end && v.end > b.start,
    )
    if (clash) errs.resourceId = `Already booked ${fmtHour(clash.start)} – ${fmtHour(clash.end)} (${clash.purpose})`
    return errs
  }

  const openNew = (prefill = {}) =>
    setEditor({
      resourceId: '',
      date: selected < today ? today : selected,
      start: '',
      end: '',
      purpose: '',
      bookedBy: user?.name || '',
      ...prefill,
    })

  const rows = (r) => {
    const cells = []
    const unavailable = r.status !== 'Available'
    for (let h = OPEN; h < CLOSE; ) {
      const b = dayBookings.find((x) => x.resourceId === r.id && h >= x.start && h < x.end)
      if (b) {
        const span = Math.min(b.end, CLOSE) - h
        cells.push(
          <button
            key={h}
            type="button"
            className="slot-booked"
            style={{ gridColumn: `span ${span}` }}
            title={`${b.purpose} · ${b.bookedBy} · ${fmtHour(b.start)} – ${fmtHour(b.end)}`}
            onClick={() => setToCancel(b)}
            aria-label={`${b.purpose}, ${fmtHour(b.start)} to ${fmtHour(b.end)}. Select to cancel.`}
          >
            <span className="slot-booked-title">{b.purpose}</span>
            <span className="slot-booked-sub">{b.bookedBy}</span>
          </button>,
        )
        h += span
        continue
      }
      if (unavailable) cells.push(<span key={h} className="slot off" />)
      else if (isPast(h)) cells.push(<span key={h} className="slot past" />)
      else
        cells.push(
          <button
            key={h}
            type="button"
            className="slot free"
            aria-label={`Book ${r.name} at ${fmtHour(h)}`}
            onClick={() => openNew({ resourceId: r.id, start: h, end: h + 1 })}
          >
            <span aria-hidden="true">+</span>
          </button>,
        )
      h += 1
    }
    return cells
  }

  const resourceName = (id) => state.resources.find((r) => r.id === id)?.name || 'Removed resource'

  return (
    <>
      <PageHeader
        title="Bookings"
        lead="Book smarter."
        accent="See what’s free, claim it in a click."
        actions={
          <Button icon="plus" onClick={() => openNew()}>
            New booking
          </Button>
        }
      />

      <div className="booking-layout">
        <aside className="stack">
          <Card>
            <MiniCalendar selected={selected} onSelect={setSelected} counts={counts} />
          </Card>
          <Card title="Legend">
            <ul className="legend">
              <li><span className="swatch swatch-free" /> Available</li>
              <li><span className="swatch swatch-booked" /> Booked</li>
              <li><span className="swatch swatch-off" /> Past or unavailable</li>
            </ul>
          </Card>
        </aside>

        <Card
          className="avail-card"
          flush
          title={
            <span className="avail-title">
              {fmtLong(selected)}
              <span className="small faint"> · {freeSlots} free slots</span>
            </span>
          }
          action={
            <div className="avail-tools">
              <IconButton icon="left" label="Previous day" onClick={() => setSelected(toISO(addDays(fromISO(selected), -1)))} />
              <IconButton icon="right" label="Next day" onClick={() => setSelected(toISO(addDays(fromISO(selected), 1)))} />
              <FilterSelect label="All types" options={RESOURCE_TYPES} value={type} onChange={setType} />
            </div>
          }
        >
          <div className="avail-scroll">
            <div className="avail-grid" role="table" aria-label="Resource availability">
              <div className="avail-row avail-head" role="row">
                <span className="avail-name" role="columnheader">Resource</span>
                {HOURS.map((h) => (
                  <span key={h} className="avail-hour" role="columnheader">
                    {fmtHour(h)}
                  </span>
                ))}
              </div>
              {resources.map((r) => (
                <div key={r.id} className="avail-row" role="row">
                  <div className="avail-name" role="rowheader">
                    <div className="strong">{r.name}</div>
                    <div className="small faint">
                      {r.status === 'Available' ? `${r.type} · ${r.capacity}` : 'Under maintenance'}
                    </div>
                  </div>
                  {rows(r)}
                </div>
              ))}
              {!resources.length && <EmptyState title="No resources" text="Try another type filter." />}
            </div>
          </div>
        </Card>
      </div>

      <Card title={`Bookings on ${fmtLong(selected)}`} className="day-card">
        {dayBookings.length ? (
          <ul className="list">
            {dayBookings.map((b) => (
              <li key={b.id} className="list-item">
                <div className="time-chip">
                  {fmtHour(b.start)} – {fmtHour(b.end)}
                </div>
                <div className="list-main">
                  <div className="strong">{resourceName(b.resourceId)}</div>
                  <div className="small faint">
                    {b.purpose} · {b.bookedBy}
                  </div>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setToCancel(b)}>
                  Cancel
                </Button>
              </li>
            ))}
          </ul>
        ) : (
          <p className="muted">No bookings on this day. Pick a free slot above to make one.</p>
        )}
      </Card>

      {editor && (
        <Modal title="New booking" onClose={() => setEditor(null)}>
          <EntityForm
            fields={fields}
            initial={editor}
            validate={validate}
            submitLabel="Confirm booking"
            onCancel={() => setEditor(null)}
            onSubmit={async (v) => {
              await add('bookings', v)
              setSelected(v.date)
              setEditor(null)
            }}
          />
        </Modal>
      )}

      {toCancel && (
        <ConfirmDialog
          title="Cancel booking"
          confirmLabel="Cancel booking"
          message={`${resourceName(toCancel.resourceId)} · ${toCancel.purpose} (${fmtHour(toCancel.start)} – ${fmtHour(toCancel.end)}) will be released.`}
          onClose={() => setToCancel(null)}
          onConfirm={async () => {
            await remove('bookings', toCancel.id)
            setToCancel(null)
          }}
        />
      )}
    </>
  )
}
