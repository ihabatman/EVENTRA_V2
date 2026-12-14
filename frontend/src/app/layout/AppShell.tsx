import type { ReactNode } from 'react'
import { NavLink } from 'react-router-dom'
import './AppShell.css'

type NavigationItem = {
  label: string
  to: string
}

type AppShellProps = {
  currentEventName: string | null
  navigation: NavigationItem[]
  account?: { displayName: string; email: string } | null
  onLogout?: () => Promise<unknown> | unknown
  children: ReactNode
}

export function AppShell({ currentEventName, navigation, account, onLogout, children }: AppShellProps) {
  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">Skip to main content</a>
      <aside className="app-sidebar">
        <div className="brand" aria-label="EVENTRA home">
          <span className="brand-mark" aria-hidden="true">E</span>
          <span>
            <strong>EVENTRA</strong>
            <small>Event operations</small>
          </span>
        </div>

        <nav aria-label="Primary navigation">
          <ul className="primary-nav">
            {navigation.map((item) => (
              <li key={item.to}>
                <NavLink to={item.to} end={item.to === '/'}>
                  {item.label}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
      </aside>

      <div className="app-workspace">
        <header className="topbar">
          <div>
            <span className="scope-label">Current event</span>
            <strong>{currentEventName ?? 'No event selected'}</strong>
          </div>
          <div className="topbar-actions">
            <span className="phase-badge">Web Phase 1</span>
            {account && onLogout && (
              <div className="topbar-account">
                <span>
                  <strong>{account.displayName}</strong>
                  <small>{account.email}</small>
                </span>
                <button className="secondary-button" type="button" onClick={() => void onLogout()}>Sign out</button>
              </div>
            )}
          </div>
        </header>
        <main id="main-content" tabIndex={-1}>{children}</main>
      </div>
    </div>
  )
}
