import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import { QrCode } from './QrCode'
import './visitors.css'

type Props = { eventId: number, role: string, archived: boolean }
type WindowData = { start: string, end: string, code: string }
type Totals = { total: number, daily: { day: string, submissions: number }[], window: WindowData | null }

export function VisitorPanel({ role, ...props }: Props) {
  const [open, setOpen] = useState(false)
  if (!['DIRECTOR', 'HICOM', 'LEADER'].includes(role)) return null
  return <details className="visitors" onToggle={e => setOpen(e.currentTarget.open)}>
    <summary>Visitors</summary>
    {open && <VisitorTotals {...props} role={role} />}
  </details>
}

function VisitorTotals({ eventId, role, archived }: Props) {
  const path = '/events/' + eventId
  const [totals, setTotals] = useState<Totals>()
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    api<Totals>(path + '/visitor-totals', { signal: controller.signal })
      .then(setTotals)
      .catch(() => { if (!controller.signal.aborted) setError('Could not load visitor totals.') })
    return () => controller.abort()
  }, [path, revision])

  async function create(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!totals) return
    const data = Object.fromEntries(new FormData(event.currentTarget))
    if (data.end <= data.start) return setError('Choose a closing time after the opening time.')
    setError('')
    setSaving(true)
    try {
      const result = await api<WindowData>(path + '/visitor-window', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data),
      })
      setTotals({ ...totals, window: result })
    } catch (error) {
      setError(error instanceof ApiError && error.status === 409
        ? 'This event already has a window or is archived. Refresh totals.'
        : 'Could not save the visitor window. Refresh totals before trying again.')
    } finally { setSaving(false) }
  }

  return <div>
    {error && <p role="alert">{error}</p>}
    {!totals && !error ? <p role="status">Loading visitor totals…</p> :
      <div className="event-actions">
        {totals && <strong>Submissions ({totals.total})</strong>}
        <button className="secondary" disabled={saving}
          onClick={() => { setTotals(undefined); setError(''); setRevision(revision + 1) }}>Refresh totals</button>
      </div>}
    {totals && <>
      {totals.daily.length ? <table>
        <thead><tr><th>Date (MYT)</th><th>Submissions</th></tr></thead>
        <tbody>{totals.daily.map(row => <tr key={row.day}><td>{row.day}</td><td>{row.submissions}</td></tr>)}</tbody>
      </table> : <p>No check-ins yet.</p>}
      {!archived && role !== 'LEADER' && (totals.window ? <Share data={totals.window} /> :
        <form onSubmit={create}>
          <p>Choose the check-in window in Malaysia time. Once saved, the times are fixed.</p>
          <div className="event-dates">
            <label>Opens<input type="datetime-local" name="start" required /></label>
            <label>Closes<input type="datetime-local" name="end" required /></label>
          </div>
          <button disabled={saving}>{saving ? 'Creating…' : 'Create visitor QR'}</button>
        </form>)}
    </>}
  </div>
}

function Share({ data }: { data: WindowData }) {
  const link = location.origin + '/visitor#' + data.code
  const [feedback, setFeedback] = useState('')
  async function copy() {
    try { await navigator.clipboard.writeText(link); setFeedback('Link copied.') }
    catch { setFeedback('Select and copy the link above.') }
  }
  return <div className="visitor-share">
    <QrCode value={link} label="Visitor check-in QR code" />
    <div>
      <p>{data.start.replace('T', ' ')} – {data.end.replace('T', ' ')} MYT</p>
      <label>Visitor link<input readOnly value={link} onFocus={e => e.target.select()} /></label>
      <button onClick={copy}>Copy link</button>
      <span role="status"> {feedback}</span>
    </div>
  </div>
}
