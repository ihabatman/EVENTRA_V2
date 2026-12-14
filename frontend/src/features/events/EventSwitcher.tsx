import type { EventSummary } from './eventsApi'

type Props = {
  events: EventSummary[]
  selectedId: string | null
  onSelect: (publicId: string) => void
}

export function EventSwitcher({ events, selectedId, onSelect }: Props) {
  if (events.length === 0) return <p className="empty-note">No assigned events</p>
  return (
    <div className="event-switcher">
      <label htmlFor="current-event">Current event</label>
      <select id="current-event" value={selectedId ?? ''} onChange={(event) => onSelect(event.target.value)}>
        {events.map((event) => <option key={event.publicId} value={event.publicId}>{event.title}</option>)}
      </select>
    </div>
  )
}
