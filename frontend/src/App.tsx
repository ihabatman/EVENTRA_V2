import { useEffect, useRef, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'

import { Archive } from './Archive'
import { VisitorPanel } from './VisitorPanel'
import { Inventory } from './Inventory'
import { Borrowing } from './Borrowing'
import { Reports } from './Reports'
import { Roster } from './Roster'
import { EventForm, type EventDetails } from './EventForm'

type AssignedEvent = EventDetails & {
  canCreate: boolean
  canInventory: boolean
  role: string
  archived: boolean
}

function eventId() {
  return location.pathname.match(/^\/events\/(\d+)$/)?.[1]
}

export function App() {
  const [events, setEvents] = useState<AssignedEvent[] | null>(null)
  const [selected, setSelected] = useState<AssignedEvent>()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(true)
  const [editing, setEditing] = useState(false)
  const [canCreate, setCanCreate] = useState(false)
  const [canInventory, setCanInventory] = useState(false)

  const pending = useRef<AbortController | null>(null)
  const signingOut = useRef(false)

  async function refresh(id = eventId()) {
    if (signingOut.current) return
    pending.current?.abort()
    const controller = new AbortController()
    pending.current = controller
    const { signal } = controller
    setEvents(null)
    setEditing(false)
    setCanCreate(false)
    setCanInventory(false)
    setBusy(true)
    setError('')
    setSelected(undefined)
    try {
      const list = await api<AssignedEvent[]>('/events', { signal })
      if (signal.aborted) return
      setEvents(list)
      if (list.length) {
        setCanCreate(list[0].canCreate)
        setCanInventory(list.some(event => event.canInventory))
      } else {
        const eligibility = await api<Pick<AssignedEvent, 'canCreate' | 'canInventory'>>('/events/eligibility', { signal })
        if (signal.aborted) return
        setCanCreate(eligibility.canCreate)
        setCanInventory(eligibility.canInventory)
      }
      if (id) {
        const event = await api<AssignedEvent>('/events/' + id, { signal })
        if (!signal.aborted) setSelected(event)
      }
    } catch (e) {
      if (signal.aborted) return
      if (e instanceof ApiError && e.status === 403) {
        history.replaceState(null, '', '/')
        setError('You no longer have access to this event.')
      } else if (!(e instanceof ApiError && e.status === 401)) {
        setError('Could not load your events. Reload the page to try again.')
      }
    } finally {
      if (!signal.aborted) setBusy(false)
    }
  }

  useEffect(() => {
    function clear() {
      pending.current?.abort()
      setBusy(false)
      setEvents(null)
      setSelected(undefined)
    }
    function restore(event: PageTransitionEvent) {
      if (event.persisted) void refresh()
    }
    function navigate() { void refresh() }
    window.addEventListener('session-ended', clear)
    window.addEventListener('pageshow', restore)
    window.addEventListener('popstate', navigate)
    navigate()
    return () => {
      pending.current?.abort()
      window.removeEventListener('session-ended', clear)
      window.removeEventListener('pageshow', restore)
      window.removeEventListener('popstate', navigate)
    }
  }, [])

  async function signIn(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      const body = new URLSearchParams({ email: String(form.get('email')).trim(), password: String(form.get('password')) })
      await api('/login', { method: 'POST', body })
      await refresh()
    } catch (e) {
      setError(e instanceof ApiError && e.status === 401
        ? 'Check your UniKL email and password and try again.'
        : 'Sign-in failed. Check your connection and try again.')
      setBusy(false)
    }
  }

  async function signOut() {
    signingOut.current = true
    pending.current?.abort()
    setBusy(true)
    try {
      await api('/logout', { method: 'POST' })
      history.replaceState(null, '', '/')
      setEvents(null)
      setSelected(undefined)
      setError('')
    } catch {
      setError('Could not confirm sign-out. Please try again.')
    } finally {
      signingOut.current = false
      setBusy(false)
    }
  }

  const past = location.search === '?past'
  const visible = events?.filter(item => Boolean(item.archived) === past) ?? []

  function go(path: string) {
    history.pushState(null, '', path)
    void refresh()
  }

  return <>
    <header>
      <strong className="brand">EVENTRA</strong>
      {events && <button disabled={busy} onClick={signOut}>Sign out</button>}
    </header>
    <main>
      {error && <p role="alert">{error}</p>}
      {busy ? <p role="status">Loading…</p> : !events ?
        <form className="login" onSubmit={signIn}>
          <h1>Sign in</h1>
          <p>Use your UniKL account to open your events.</p>
          <label>UniKL email<input type="email" autoComplete="username" name="email" required /></label>
          <label>Password<input type="password" autoComplete="current-password" name="password" required /></label>
          <button type="submit">Sign in</button>
        </form> : canInventory && location.pathname === '/inventory' ?
        <>
          <button onClick={() => go('/')}>← My events</button>
          <Inventory />
        </> : editing ?
        <EventForm event={selected} onCancel={() => selected ? setEditing(false) : void refresh()}
          onSaved={id => selected ? void refresh() : go('/events/' + id)} /> : selected ?
        <>
          <button onClick={() => go('/')}>← My events</button>
          {selected.archived && <button onClick={() => go('/?past')}>Past events</button>}
          <h1>{selected.name}</h1>
          <p>{selected.startDate} – {selected.endDate} · {selected.venue}</p>
          {selected.archived && <p>Archived</p>}
          {selected.description && <p>{selected.description}</p>}
          {selected.role === 'DIRECTOR' && <div className="event-actions">
            {!selected.archived && <button onClick={() => setEditing(true)}>Edit details</button>}
            <a href={'/api/events/' + selected.id + '/proposal'} download>Download approved proposal (PDF)</a>
          </div>}
          <VisitorPanel key={'visitors-' + selected.id} eventId={selected.id} role={selected.role} archived={selected.archived} />
          {['DIRECTOR','HICOM','LEADER'].includes(selected.role) &&
            <Borrowing key={'loans-' + selected.id} eventId={selected.id} />}
          {['DIRECTOR','HICOM','LEADER'].includes(selected.role) &&
            <Reports key={'reports-' + selected.id} eventId={selected.id} />}
          <Roster key={selected.id} eventId={selected.id} onDenied={() => void refresh()} />
          {!selected.archived && selected.role === 'DIRECTOR' &&
            <Archive key={'archive-' + selected.id} eventId={selected.id} onCompleted={() => void refresh()} />}
        </> :
        <>
          <div className="event-actions">
            <h1>{past ? 'Past events' : 'My events'}</h1>
            <button onClick={() => go(past ? '/' : '/?past')}>{past ? 'My events' : 'Past events'}</button>
            {!past && canInventory && <button onClick={() => go('/inventory')}>Equipment</button>}
            {!past && canCreate && <button onClick={() => setEditing(true)}>Create event</button>}
          </div>
          {past && !visible.length && <p>No past events assigned.</p>}
          {!past && events.length > 0 && !visible.length && <p>No active events assigned.</p>}
          {!past && !events.length && !canInventory && <section><h2>No events assigned</h2>
            <p>{canCreate ? 'Create your first event with an approved proposal.'
              : 'Ask your event director to check your committee appointment.'}</p></section>}
          {visible.map(item => <button className="event" key={item.id} onClick={() => go('/events/' + item.id)}>
            <span>{item.startDate}</span>
            <b>{item.name}</b>
            <span>{item.archived ? 'Archived' : item.role}</span>
            <span aria-hidden>→</span>
          </button>)}
        </>}
    </main>
  </>
}
