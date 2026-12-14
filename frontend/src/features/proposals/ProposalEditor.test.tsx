import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { ProposalEditor } from './ProposalEditor'

describe('ProposalEditor', () => {
  it('validates the proposal before saving', async () => {
    const save = vi.fn()
    render(<ProposalEditor draft={null} onSave={save} onSubmit={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: 'Save draft' }))
    expect(await screen.findByText('Enter a proposal title.')).toBeInTheDocument()
    expect(screen.getByText('Describe the objectives.')).toBeInTheDocument()
    expect(save).not.toHaveBeenCalled()
  })

  it('confirms a successful draft save without claiming approval', async () => {
    const save = vi.fn().mockResolvedValue(undefined)
    render(<ProposalEditor draft={{
      publicId: 'proposal-1', title: 'Dean List Proposal', objectives: 'Celebrate academic achievement',
      startDate: '2027-03-01', endDate: '2027-03-01', venue: 'Hall', attendanceEstimate: 100,
      scheduleSummary: 'Registration and ceremony', committeeArrangement: 'Academic committee',
      budgetSummary: 'RM 2,500', attachmentName: '', attachmentReference: '',
    }} onSave={save} onSubmit={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: 'Save draft' }))
    expect(await screen.findByRole('status')).toHaveTextContent('Draft saved')
    expect(screen.queryByText(/approved/i)).not.toBeInTheDocument()
  })

})
