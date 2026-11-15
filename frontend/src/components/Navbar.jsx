import { useCallback, useEffect, useRef, useState } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import Logo from './Logo'
import Icon from './Icon'
import { IconButton } from './Button'
import { Avatar } from './ui'
import useClickOutside from '../hooks/useClickOutside'
import { useAuth } from '../context/AuthContext'
import { useData } from '../context/DataContext'

const LINKS = [
  { to: '/admin', label: 'Approvals' },
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/students', label: 'Students' },
  { to: '/faculty', label: 'Faculty' },
  { to: '/courses', label: 'Courses' },
  { to: '/resources', label: 'Resources' },
  { to: '/activities', label: 'Activities' },
  { to: '/bookings', label: 'Bookings' },
]

export default function Navbar() {
  const { user, signOut } = useAuth()
  const links = user.role === 'ADMIN' ? LINKS : [{ to: '/resources', label: 'Resources' }, { to: '/requests', label: 'My requests' }]
  const { state, markAllRead } = useData()
  const [menuOpen, setMenuOpen] = useState(false)
  const [notifOpen, setNotifOpen] = useState(false)
  const [profileOpen, setProfileOpen] = useState(false)
  const location = useLocation()
  const notifRef = useRef(null)
  const profileRef = useRef(null)

  const closeNotif = useCallback(() => setNotifOpen(false), [])
  const closeProfile = useCallback(() => setProfileOpen(false), [])
  useClickOutside(notifRef, closeNotif, notifOpen)
  useClickOutside(profileRef, closeProfile, profileOpen)

  useEffect(() => {
    setMenuOpen(false)
    setNotifOpen(false)
    setProfileOpen(false)
  }, [location.pathname])

  const unread = state.notifications.filter((n) => !n.read).length
  const firstName = user?.name?.split(' ')[0] || 'Account'

  return (
    <header className="site-header">
      <div className="header-inner">
        <Logo />

        <nav className="nav-pill" aria-label="Primary">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              {l.label}
            </NavLink>
          ))}
        </nav>

        <div className="header-actions">
          <div className="menu-anchor" ref={notifRef}>
            <IconButton
              icon="bell"
              label="Notifications"
              badge={unread > 0}
              aria-expanded={notifOpen}
              onClick={() => {
                setNotifOpen((o) => !o)
                setProfileOpen(false)
              }}
            />
            {notifOpen && (
              <div className="dropdown dropdown-notif" role="menu">
                <div className="dropdown-head">
                  <strong>Notifications</strong>
                  {unread > 0 && (
                    <button type="button" className="link-btn" onClick={markAllRead}>
                      Mark all read
                    </button>
                  )}
                </div>
                <ul className="notif-list">
                  {state.notifications.map((n) => (
                    <li key={n.id} className={n.read ? '' : 'unread'}>
                      <span className="notif-dot" aria-hidden="true" />
                      <div>
                        <p>{n.title}</p>
                        <span className="small faint">{n.time}</span>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>

          <div className="menu-anchor" ref={profileRef}>
            <button
              type="button"
              className="profile-pill"
              aria-expanded={profileOpen}
              aria-label="Account menu"
              onClick={() => {
                setProfileOpen((o) => !o)
                setNotifOpen(false)
              }}
            >
              <Avatar name={user?.name} size={30} src={user?.picture} />
              <span className="profile-name">{firstName}</span>
              <Icon name="chevron" size={16} className="profile-chevron" />
            </button>
            {profileOpen && (
              <div className="dropdown dropdown-profile" role="menu">
                <div className="dropdown-head column">
                  <strong>{user?.name}</strong>
                  <span className="small faint">{user?.email}</span>
                </div>
                {user.role === 'ADMIN' && <a className="dropdown-item" href="/api/export" download>Export database records</a>}
                <button type="button" className="dropdown-item" onClick={signOut}>
                  <Icon name="logout" size={16} /> Sign out
                </button>
              </div>
            )}
          </div>

          <IconButton icon="logout" label="Sign out" className="logout-btn" onClick={signOut} />
          <IconButton
            icon={menuOpen ? 'close' : 'menu'}
            label={menuOpen ? 'Close menu' : 'Open menu'}
            className="menu-btn"
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((o) => !o)}
          />
        </div>
      </div>

      {menuOpen && (
        <nav className="mobile-nav" aria-label="Mobile">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => `mobile-link ${isActive ? 'active' : ''}`}>
              {l.label}
            </NavLink>
          ))}
        </nav>
      )}
    </header>
  )
}
