import { ApiError } from '../../app/api/client'
import { apiRequest } from '../../app/api/sessionClient'

export type ProposalDraft = {
  publicId: string
  title: string
  objectives: string
  startDate: string
  endDate: string
  venue: string
  attendanceEstimate: number
  scheduleSummary: string
  committeeArrangement: string
  budgetSummary: string
  attachmentName: string | null
  attachmentReference: string | null
}

export type ProposalInput = Omit<ProposalDraft, 'publicId'>
export type ProposalRevision = ProposalDraft & { revisionNumber: number; submittedAt: string }

export async function getDraft(eventId: string): Promise<ProposalDraft | null> {
  try { return await apiRequest<ProposalDraft>(`/events/${eventId}/proposal`) }
  catch (error) {
    if (error instanceof ApiError && error.status === 404) return null
    throw error
  }
}
export const saveDraft = (eventId: string, input: ProposalInput) => apiRequest<ProposalDraft>(`/events/${eventId}/proposal`, {
  method: 'PUT', body: JSON.stringify(input),
})
export const submitRevision = (eventId: string) => apiRequest<ProposalRevision>(`/events/${eventId}/proposal/submissions`, { method: 'POST' })
export const listRevisions = (eventId: string) => apiRequest<ProposalRevision[]>(`/events/${eventId}/proposal/revisions`)
