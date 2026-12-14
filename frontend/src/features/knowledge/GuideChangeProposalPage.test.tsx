import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { GuideChangeProposalPage } from './GuideChangeProposalPage'

describe('GuideChangeProposalPage', () => {
  it('explains that submission does not publish a guide change', async () => {
    const submit = vi.fn()
    render(<GuideChangeProposalPage reportId="r1" onSubmit={submit} />)
    expect(screen.getByText(/does not publish or version the guide/i)).toBeInTheDocument()
    await userEvent.type(screen.getByLabelText('Proposed guide content'), 'Confirm suppliers seven days earlier.')
    await userEvent.type(screen.getByLabelText('Evidence-based reason'), 'The delivery was late.')
    await userEvent.click(screen.getByRole('checkbox', { name: /understand this is only a proposal/i }))
    await userEvent.click(screen.getByRole('button', { name: 'Submit guide change proposal' }))
    expect(submit).toHaveBeenCalledWith({ sourceReportId: 'r1', proposedContent: 'Confirm suppliers seven days earlier.', reason: 'The delivery was late.' })
  })
})
