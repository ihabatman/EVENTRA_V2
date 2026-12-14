import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { TaskBoard } from './TaskBoard'

describe('TaskBoard', () => {
  const tasks = [
    { publicId: 't1', departmentId: 'd1', departmentName: 'Logistics', title: 'Prepare venue', description: 'Layout', dueDate: '2027-02-01', priority: 'HIGH' as const, status: 'IN_PROGRESS' as const, accountableAssigneeId: 'a1', accountableAssigneeName: 'Amin', collaboratorIds: [] },
    { publicId: 't2', departmentId: 'd2', departmentName: 'Protocol', title: 'Prepare script', description: 'Opening', dueDate: '2027-02-02', priority: 'MEDIUM' as const, status: 'NOT_STARTED' as const, accountableAssigneeId: 'a2', accountableAssigneeName: 'Sara', collaboratorIds: [] },
  ]
  it('filters tasks by status without hiding the filter label', async () => {
    render(<TaskBoard tasks={tasks} onStatusChange={vi.fn()} />)
    await userEvent.selectOptions(screen.getByLabelText('Filter by status'), 'IN_PROGRESS')
    expect(screen.getByText('Prepare venue')).toBeInTheDocument()
    expect(screen.queryByText('Prepare script')).not.toBeInTheDocument()
  })
})
