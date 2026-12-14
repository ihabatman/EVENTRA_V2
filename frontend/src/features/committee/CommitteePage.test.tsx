import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { CommitteePage } from './CommitteePage'

describe('CommitteePage', () => {
  it('offers the default template when an event has no departments', async () => {
    const apply = vi.fn().mockResolvedValue(undefined)
    render(<CommitteePage departments={[]} onApplyTemplate={apply} />)
    expect(screen.getByText('No committee structure yet')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Apply default template' }))
    expect(apply).toHaveBeenCalled()
  })
  it('submits explicit leader and member account identifiers within a department',async()=>{const leader=vi.fn(),member=vi.fn();render(<CommitteePage departments={[{publicId:'d1',name:'Logistics'}]} onApplyTemplate={vi.fn()} onAppointLeader={leader} onAssignMember={member}/>);await userEvent.type(screen.getByLabelText('Leader account ID for Logistics'),'leader-1');await userEvent.click(screen.getByRole('button',{name:'Appoint Logistics leader'}));expect(leader).toHaveBeenCalledWith('d1','leader-1');await userEvent.type(screen.getByLabelText('Member account ID for Logistics'),'member-1');await userEvent.click(screen.getByRole('button',{name:'Assign Logistics member'}));expect(member).toHaveBeenCalledWith('d1','member-1')})

  it('lets the Program Director add common and custom departments',async()=>{
    const create=vi.fn().mockResolvedValue(undefined)
    render(<CommitteePage departments={[{publicId:'d1',name:'Logistics'}]} onApplyTemplate={vi.fn()} canManageDepartments onCreateDepartment={create}/>)
    await userEvent.click(screen.getByRole('button',{name:'Add Taskforce'}))
    expect(create).toHaveBeenCalledWith('Taskforce')
    await userEvent.type(screen.getByLabelText('New department name'),'Media')
    await userEvent.click(screen.getByRole('button',{name:'Create department'}))
    expect(create).toHaveBeenCalledWith('Media')
  })

  it('confirms before asking to remove a department',async()=>{
    const remove=vi.fn().mockResolvedValue(undefined)
    const confirmation=vi.spyOn(window,'confirm').mockReturnValue(true)
    render(<CommitteePage departments={[{publicId:'d1',name:'Technical'}]} onApplyTemplate={vi.fn()} canManageDepartments onRemoveDepartment={remove}/>)
    await userEvent.click(screen.getByRole('button',{name:'Remove Technical'}))
    expect(confirmation).toHaveBeenCalledWith('Remove Technical? This is allowed only when it has no members or tasks.')
    expect(remove).toHaveBeenCalledWith('d1')
    confirmation.mockRestore()
  })
})
