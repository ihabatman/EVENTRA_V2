import { useEffect, useRef, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'

export type EventDetails = {
  id: number
  name: string
  startDate: string
  endDate: string
  venue: string
  description: string
}

type Props = { event?: EventDetails, onCancel: () => void, onSaved: (id: number) => void }

export function EventForm({ event, onCancel, onSaved }: Props) {
  const [key] = useState(() => crypto.randomUUID())
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const pending = useRef<AbortController | null>(null)
  const heading = useRef<HTMLHeadingElement>(null)
  const proposal = useRef<HTMLInputElement>(null)

  useEffect(() => {
    heading.current?.focus()
    return () => pending.current?.abort()
  }, [])

  async function save(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const data = new FormData(e.currentTarget)
    if (!event) {
      const file = proposal.current?.files?.[0]
      if (!file?.size || file.size > 5 * 1024 * 1024) {
        setError('Choose a PDF no larger than 5 MiB.')
        return
      }
      data.set('proposal', file)
    }
    if (String(data.get('startDate')) > String(data.get('endDate'))) {
      setError('The end date must be on or after the start date.')
      return
    }
    const controller = new AbortController()
    pending.current = controller
    const { signal } = controller
    setSaving(true)
    setError('')
    try {
      if (event) {
        await api('/events/' + event.id, {
          method: 'PATCH', signal, headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(Object.fromEntries(data)),
        })
        if (!signal.aborted) onSaved(event.id)
      } else {
        data.set('key', key)
        const result = await api<{ id: number }>('/events', { method: 'POST', body: data, signal })
        if (!signal.aborted) onSaved(result.id)
      }
    } catch (error) {
      if (signal.aborted) return
      setSaving(false)
      const status = error instanceof ApiError ? error.status : 0
      if (status === 403) setError('You no longer have permission to save this event.')
      else if (status === 409) setError(event ? 'Archived events cannot be edited.'
        : 'The earlier submission was saved. Cancel and open it from My events.')
      else if (status === 400 || status === 413) setError(event ? 'Check the event details and dates.'
        : 'Check the event details and attach a complete PDF up to 5 MiB.')
      else setError('Could not confirm the save. Check your connection and try again with the same details.')
    }
  }

  return <section className="event-form">
    <h1 ref={heading} tabIndex={-1}>{event ? 'Edit details' : 'Create event'}</h1>
    <p>{event ? 'Your approved proposal will stay attached.'
      : 'Create the event once the university has approved your proposal.'}</p>
    <form onSubmit={save}>
      <fieldset disabled={saving}>
        <label>Event name<input name="name" defaultValue={event?.name} required maxLength={160} pattern=".*\S.*" /></label>
        <div className="event-dates">
          <label>Start date<input type="date" name="startDate" required defaultValue={event?.startDate} /></label>
          <label>End date<input type="date" name="endDate" required defaultValue={event?.endDate} /></label>
        </div>
        <label>Venue<input name="venue" defaultValue={event?.venue} required maxLength={200} pattern=".*\S.*" /></label>
        <label>Description (optional)<textarea name="description" rows={3} defaultValue={event?.description} /></label>
        {!event && <label>Approved proposal (PDF, up to 5 MiB)
          <input ref={proposal} name="proposal" type="file" required accept=".pdf,application/pdf" />
        </label>}
        {error && <p role="alert">{error}</p>}
        <div className="event-actions">
          <button type="submit">{saving ? 'Saving...' : event ? 'Save changes' : 'Create event'}</button>
          <button className="secondary" type="button" onClick={onCancel}>Cancel</button>
        </div>
      </fieldset>
    </form>
  </section>
}
