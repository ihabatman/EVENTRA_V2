import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { RevisionTimeline } from './RevisionTimeline'

describe('RevisionTimeline', () => {
  it('renders submitted revisions as read-only historical records', () => {
    render(<RevisionTimeline revisions={[{
      publicId: 'revision-1', revisionNumber: 1, title: 'Dean List Proposal', objectives: 'Celebrate achievement',
      startDate: '2027-03-01', endDate: '2027-03-01', venue: 'Hall', attendanceEstimate: 100,
      scheduleSummary: 'Ceremony', committeeArrangement: 'Academic committee', budgetSummary: 'RM 2,500',
      attachmentName: null, attachmentReference: null, submittedAt: '2026-12-12T02:00:00Z',
    }]} />)
    expect(screen.getByRole('heading', { name: 'Revision 1' })).toBeInTheDocument()
    expect(screen.getByText('Dean List Proposal')).toBeInTheDocument()
    expect(screen.queryByRole('textbox')).not.toBeInTheDocument()
  })
})
