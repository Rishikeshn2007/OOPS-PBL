import { Link } from 'react-router-dom'

export function LogoMark({ size = 30 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 32 32" fill="none" aria-hidden="true">
      <defs>
        <linearGradient id="logo-grad" x1="4" y1="28" x2="28" y2="4" gradientUnits="userSpaceOnUse">
          <stop stopColor="#0a5cff" />
          <stop offset="1" stopColor="#00cfff" />
        </linearGradient>
      </defs>
      <path d="M25 10.5A10 10 0 1 0 25 21.5" stroke="url(#logo-grad)" strokeWidth="4.5" strokeLinecap="round" />
    </svg>
  )
}

export default function Logo({ to = '/dashboard', size }) {
  return (
    <Link to={to} className="brand" aria-label="Campusly home">
      <LogoMark size={size} />
      <span className="brand-name">Campusly</span>
    </Link>
  )
}
