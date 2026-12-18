import { useEffect, useRef, useState } from 'react'
import { api, ApiError } from './api'
import type { Task } from './TaskForm'

type Change = { actor: string, timestamp: string, details: string }
type Props = { task: Task, setTask: (task: Task) => void, path: string, onDenied: () => void }

export function TaskDetail({ task, setTask, path, onDenied }: Props) {
  const [history, setHistory] = useState<Change[]>()
  const [comment, setComment] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const request = useRef<AbortController | null>(null)
  useEffect(() => () => request.current?.abort(), [])

  const editable = task.canUpdate && task.status !== 'Completed'
  const checked = task.checked ?? []
  const ready = checked.length === task.checklist.length
  const numbered = new Set(task.checklist).size !== task.checklist.length

  async function run(action: 'progress' | 'complete' | 'history' | 'refresh', body?: object) {
    if (busy) return
    request.current = new AbortController()
    const { signal } = request.current
    setBusy(true)
    setError('')
    setNotice('')
    try {
      if (action === 'progress' || action === 'complete') {
        await api(path + '/' + action, {
          method: body ? 'PATCH' : 'POST', signal,
          headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
        })
        if (signal.aborted) return
        if (body && 'comment' in body) setComment('')
        setNotice(action === 'complete' ? 'Task completed.' : 'Progress saved.')
      }
      if (action !== 'history') {
        const updated = await api<Task>(path, { signal })
        if (signal.aborted) return
        setTask(updated)
      }
      if (action === 'history' || history) {
        const rows = await api<Change[]>(path + '/history', { signal })
        if (!signal.aborted) setHistory(rows)
      }
    } catch (e) {
      if (signal.aborted) return
      if (e instanceof ApiError && e.status === 403) return onDenied()
      setHistory(undefined)
      setError(e instanceof ApiError && e.status === 409
        ? 'The task has changed. Refresh to check its status and remaining items.'
        : 'Could not confirm the latest changes. Refresh and check task history before trying again.')
    } finally {
      if (!signal.aborted) setBusy(false)
    }
  }

  return <section className="task-progress" aria-label="Task progress">
    <div className="roster-row">
      {editable ? <label>Status
        <select value={task.status} disabled={busy} onChange={e => void run('progress', { status: e.target.value })}>
          <option>Open</option><option>In progress</option>
        </select>
      </label> : <strong>{task.status}</strong>}
      <button className="appoint" disabled={busy} onClick={() => void run('refresh')}>Refresh progress</button>
    </div>
    {task.checklist.length > 0 && <fieldset>
      <legend>Checklist &middot; {checked.length} of {task.checklist.length} checked</legend>
      {task.checklist.map((label, index) => <label className="supporter" key={index}>
        <input type="checkbox" checked={checked.includes(index+1)} disabled={!editable || busy}
          onChange={e => void run('progress', { item: index+1, checked: e.target.checked })} />
        {numbered ? `${index + 1}. ${label}` : label}
      </label>)}
    </fieldset>}
    {editable && <>
      {task.isPic ? <>
        {!ready && <p>Check all items before confirming completion.</p>}
        <button disabled={busy || !ready} onClick={() => void run('complete')}>Confirm completion</button>
      </> : ready && <p>Waiting for the PIC to confirm completion.</p>}
      <form onSubmit={e => { e.preventDefault(); void run('progress', { comment }) }}>
        <label>Comment<textarea rows={2} maxLength={2000} required value={comment}
          readOnly={busy} onChange={e => setComment(e.target.value)} /></label>
        <button className="appoint" disabled={busy || !comment.trim()}>Add comment</button>
      </form>
    </>}
    <div role="status">{busy ? 'Updating view...' : notice}</div>
    {error && <p role="alert">{error}</p>}
    <button className="appoint" disabled={busy} aria-expanded={!!history}
      onClick={() => history ? setHistory(undefined) : void run('history')}>
      {history ? 'Hide history' : 'Task history'}
    </button>
    {history && <ol aria-label="Task history">
      {history.map((entry,index) => <li key={index}>
        <div className="roster-row"><b>{entry.actor}</b>
          <time dateTime={entry.timestamp}>{new Date(entry.timestamp).toLocaleString()}</time>
        </div>
        <div className="change-text">{entry.details}</div>
      </li>)}
    </ol>}
  </section>
}
