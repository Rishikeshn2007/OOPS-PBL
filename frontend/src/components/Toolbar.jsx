import Icon from './Icon'

export function SearchInput({ value, onChange, placeholder = 'Search…' }) {
  return (
    <label className="search">
      <Icon name="search" size={18} />
      <input
        type="search"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        aria-label={placeholder}
      />
    </label>
  )
}

export function FilterSelect({ label, value, onChange, options }) {
  return (
    <select
      className="input select-input filter-select"
      value={value}
      onChange={(e) => onChange(e.target.value)}
      aria-label={label}
    >
      <option value="">{label}</option>
      {options.map((o) => (
        <option key={o} value={o}>
          {o}
        </option>
      ))}
    </select>
  )
}

export function Pager({ page, pages, total, shown, onPage }) {
  return (
    <div className="pager">
      <span className="muted small">
        Showing {shown} of {total}
      </span>
      {pages > 1 && (
        <div className="pager-controls">
          <button type="button" className="icon-btn" aria-label="Previous page" disabled={page <= 1} onClick={() => onPage(page - 1)}>
            <Icon name="left" size={18} />
          </button>
          <span className="small">
            {page} / {pages}
          </span>
          <button type="button" className="icon-btn" aria-label="Next page" disabled={page >= pages} onClick={() => onPage(page + 1)}>
            <Icon name="right" size={18} />
          </button>
        </div>
      )}
    </div>
  )
}
