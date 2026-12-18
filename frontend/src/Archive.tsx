import { useEffect, useRef, useState } from 'react'
import { api, ApiError } from './api'

type Props = { eventId: number, onCompleted: () => void }

export function Archive({ eventId, onCompleted }: Props) {
  const [missing, setMissing] = useState<string[]>([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const pending = useRef<AbortController | null>(null)
  useEffect(() => () => pending.current?.abort(), [])

  async function complete(confirmed?: string[]) {
    const controller = new AbortController()
    pending.current = controller
    const { signal } = controller
    setBusy(true)
    setError('')
    const path = '/events/' + eventId
    try {
      const reports = confirmed ?? await api<string[]>(path + '/completion', { signal })
      if (signal.aborted) return
      if (!confirmed && reports.length) {
        setMissing(reports)
        return
      }
      await api(path + '/complete', {
        method: 'POST', signal, headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ acknowledgedMissing: reports }),
      })
      if (!signal.aborted) onCompleted()
    } catch (e) {
      setMissing([])
      setError(e instanceof ApiError && e.status === 409
        ? 'The event or reports changed, or the end date has not passed. Refresh the event before retrying.'
        : 'Could not confirm completion. Check the event and try again.')
    } finally {
      setBusy(false)
    }
  }

  return <section aria-label="Event completion">
    <h2>Event completion</h2>
    <p>After the last event day in Malaysia, completion permanently locks edits and keeps only daily visitor totals.</p>
    {error && <p role="alert">{error}</p>}
    {busy ? <p role="status">Checking completion...</p> : missing.length ?
      <>
        <p role="alert">The following reports are missing. Proceed without them?</p>
        <ul>{missing.map((name, i) => <li key={i}>{name}</li>)}</ul>
        <div className="event-actions">
          <button autoFocus onClick={() => setMissing([])}>Go back</button>
          <button onClick={() => void complete(missing)}>Proceed</button>
        </div>
      </> :
      <button onClick={() => void complete()}>{error ? 'Try again' : 'Complete event'}</button>}
  </section>
}
