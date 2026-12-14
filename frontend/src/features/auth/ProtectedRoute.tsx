import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'

type SessionState = 'loading' | 'authenticated' | 'signed-out'

export function ProtectedRoute({ state, children }: { state: SessionState; children: ReactNode }) {
  if (state === 'loading') {
    return <main className="centered-state"><p role="status">Checking your session…</p></main>
  }
  if (state === 'signed-out') {
    return (
      <main className="centered-state">
        <div className="panel">
          <h1>Your session has ended</h1>
          <p>Your unsaved form entries remain in this browser where possible. Sign in again to continue.</p>
          <Link className="action-link" to="/login">Return to sign in</Link>
        </div>
      </main>
    )
  }
  return children
}
