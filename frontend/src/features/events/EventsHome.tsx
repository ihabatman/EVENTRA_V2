import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../auth/authContextValue'
import { CreateEventPage } from './CreateEventPage'
import { EventSwitcher } from './EventSwitcher'
import * as eventsApi from './eventsApi'
import { useEventScope } from './useEventScope'

export function EventsHome({ onScopeChange }: { onScopeChange: (name: string | null) => void }) {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const eventScope = useEventScope(onScopeChange)
  const [creating, setCreating] = useState(false)
  const create = useMutation({ mutationFn: eventsApi.createEvent })
  const { events, selected } = eventScope

  if (eventScope.status === 'loading') return <p role="status">Loading assigned events…</p>
  if (eventScope.status === 'error') return <div className="form-alert" role="alert">Assigned events could not be loaded. Refresh to try again.</div>

  if (creating) return <CreateEventPage onCancel={() => setCreating(false)} onCreate={async (input) => {
    const created = await create.mutateAsync(input)
    await queryClient.invalidateQueries({ queryKey: ['events'] })
    eventScope.selectEvent(created.publicId)
    setCreating(false)
  }} />

  return (
    <>
      <div className="page-heading">
        <div><span className="eyebrow">Workspace</span><h1>Event operations</h1></div>
        {user?.roles.includes('PROGRAM_DIRECTOR') && <button className="primary-button fit-button" onClick={() => setCreating(true)}>Create event</button>}
      </div>
      <p className="page-intro">Work only appears for events assigned to your account.</p>
      <section className="panel">
        <EventSwitcher events={events} selectedId={selected?.publicId ?? null} onSelect={eventScope.selectEvent} />
        {selected ? (
          <div className="event-summary">
            <div><span className="scope-label">Status</span><strong>{selected.status}</strong></div>
            <div><span className="scope-label">Venue</span><strong>{selected.venue}</strong></div>
            <div><span className="scope-label">Proposed date</span><strong>{new Date(`${selected.proposedDate}T00:00:00`).toLocaleDateString()}</strong></div>
          </div>
        ) : <p>Create a draft event if you are a Program Director, or ask to be assigned to an existing event.</p>}
      </section>
    </>
  )
}
