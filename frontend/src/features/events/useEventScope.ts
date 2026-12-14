import { useEffect, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import type { EventSummary } from './eventsApi'
import { listEvents } from './eventsApi'

export type EventScopeStatus = 'loading' | 'error' | 'empty' | 'ready'

export type EventScope = {
  status: EventScopeStatus
  events: EventSummary[]
  selected: EventSummary | null
  eventId: string
  selectEvent: (publicId: string) => void
}

export function useEventScope(onScopeChange: (name: string | null) => void): EventScope {
  const query = useQuery({ queryKey: ['events'], queryFn: listEvents })
  const [selectedId, selectEvent] = useState<string | null>(null)
  const events = query.data ?? []
  const selected = events.find(event => event.publicId === selectedId) ?? events[0] ?? null
  const status: EventScopeStatus = query.isPending ? 'loading' : query.isError ? 'error' : selected ? 'ready' : 'empty'

  useEffect(() => onScopeChange(selected?.title ?? null), [selected, onScopeChange])

  return { status, events, selected, eventId: selected?.publicId ?? '', selectEvent }
}
