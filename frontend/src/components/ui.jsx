import Icon from './Icon'

export function Card({ title, action, children, className = '', flush = false }) {
  return (
    <section className={`card ${className}`}>
      {(title || action) && (
        <header className="card-head">
          {title && <h2 className="card-title">{title}</h2>}
          {action}
        </header>
      )}
      <div className={flush ? '' : 'card-body'}>{children}</div>
    </section>
  )
}

export function StatCard({ label, value, hint, icon }) {
  return (
    <div className="card stat">
      <div className="stat-top">
        <span className="stat-label">{label}</span>
        {icon && <Icon name={icon} size={18} className="stat-icon" />}
      </div>
      <div className="stat-value">{value}</div>
      {hint && <div className="stat-hint">{hint}</div>}
    </div>
  )
}

const TONES = {
  Active: 'success',
  Available: 'success',
  Ongoing: 'success',
  Upcoming: 'info',
  'On leave': 'warn',
  Maintenance: 'warn',
  Cancelled: 'danger',
}

export function Badge({ children, tone }) {
  const t = tone || TONES[children] || 'neutral'
  return (
    <span className={`badge tone-${t}`}>
      <span className="dot" aria-hidden="true" />
      {children}
    </span>
  )
}

export function Avatar({ name = '', size = 36, src }) {
  const initials = name
    .replace(/^(Dr\.|Prof\.)\s*/i, '')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0])
    .join('')
    .toUpperCase()
  return (
    <span className="avatar" style={{ width: size, height: size, fontSize: size * 0.38 }}>
      {src ? <img src={src} alt="" referrerPolicy="no-referrer" /> : initials || '?'}
    </span>
  )
}

export function PageHeader({ title, lead, accent, description, actions }) {
  return (
    <div className="page-head">
      <div className="page-head-text">
        <h1 className="page-title">
          {title}
          <span className="dot-accent">.</span>
        </h1>
        {(lead || accent) && (
          <p className="page-lead">
            {lead && <strong>{lead}</strong>} {accent && <em>{accent}</em>}
          </p>
        )}
        {description && <p className="page-desc">{description}</p>}
      </div>
      {actions && <div className="page-actions">{actions}</div>}
    </div>
  )
}

export function EmptyState({ title, text, action }) {
  return (
    <div className="empty">
      <Icon name="inbox" size={28} />
      <h3>{title}</h3>
      {text && <p>{text}</p>}
      {action}
    </div>
  )
}
