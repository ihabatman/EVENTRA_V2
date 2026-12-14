import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { DepartmentReportPage } from './DepartmentReportPage'

describe('DepartmentReportPage', () => {
  it('requires task-backed evidence before submitting a report', async () => {
    const submit = vi.fn()
    render(<DepartmentReportPage departments={[{ publicId: 'd1', name: 'Logistics' }]}
      tasks={[{ publicId: 't1', departmentId: 'd1', title: 'Venue setup', status: 'COMPLETED' }]}
      onSubmit={submit} />)
    await userEvent.type(screen.getByLabelText('Report title'), 'Logistics report')
    for (const label of ['Summary', 'Outcomes', 'Challenges', 'Recommendations']) {
      await userEvent.type(screen.getByLabelText(label), `${label} details`)
    }
    await userEvent.click(screen.getByRole('button', { name: 'Submit department report' }))
    expect(await screen.findByText(/select at least one task as evidence/i)).toBeInTheDocument()
    expect(submit).not.toHaveBeenCalled()
    await userEvent.click(screen.getByRole('checkbox', { name: /venue setup/i }))
    await userEvent.click(screen.getByRole('button', { name: 'Submit department report' }))
    expect(submit).toHaveBeenCalledWith(expect.objectContaining({ departmentId: 'd1', taskIds: ['t1'] }))
  })
})
