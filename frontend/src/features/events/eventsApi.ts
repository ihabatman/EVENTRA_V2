import { apiRequest } from '../../app/api/sessionClient'

export type EventSummary = {
  publicId: string
  title: string
  venue: string
  proposedDate: string
  status: 'DRAFT'
}

export type CreateEventInput = Pick<EventSummary, 'title' | 'venue' | 'proposedDate'>

export const listEvents = () => apiRequest<EventSummary[]>('/events')
export const createEvent = (input: CreateEventInput) => apiRequest<EventSummary>('/events', {
  method: 'POST', body: JSON.stringify(input),
})
