export const pad = (n) => String(n).padStart(2, '0')

export const toISO = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`

export const fromISO = (s) => {
  const [y, m, d] = s.split('-').map(Number)
  return new Date(y, m - 1, d)
}

export const addDays = (d, n) => {
  const x = new Date(d)
  x.setDate(x.getDate() + n)
  return x
}

export const todayISO = () => toISO(new Date())

export const fmtLong = (s) =>
  fromISO(s).toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long' })

export const fmtShort = (s) =>
  fromISO(s).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })

export const fmtMonth = (d) =>
  d.toLocaleDateString('en-IN', { month: 'long', year: 'numeric' })

export const fmtHour = (h) => `${h % 12 || 12} ${h < 12 ? 'AM' : 'PM'}`

export const relativeDay = (s) => {
  const t = todayISO()
  if (s === t) return 'Today'
  if (s === toISO(addDays(new Date(), 1))) return 'Tomorrow'
  if (s === toISO(addDays(new Date(), -1))) return 'Yesterday'
  return fmtShort(s)
}

export const uid = () =>
  (typeof crypto !== 'undefined' && crypto.randomUUID && crypto.randomUUID()) ||
  Math.random().toString(36).slice(2) + Date.now().toString(36)
