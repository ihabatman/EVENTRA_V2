import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { EventSwitcher } from './EventSwitcher'

describe('EventSwitcher', () => {
  it('explains the empty assignment state', () => {
    render(<EventSwitcher events={[]} selectedId={null} onSelect={vi.fn()} />)
    expect(screen.getByText('No assigned events')).toBeInTheDocument()
  })

  it('changes the selected event by public identifier', async () => {
    const onSelect = vi.fn()
    render(<EventSwitcher events={[
      { publicId: 'event-1', title: 'Dean List', venue: 'Hall', proposedDate: '2027-02-10', status: 'DRAFT' },
      { publicId: 'event-2', title: 'Riang Raya', venue: 'Grand Hall', proposedDate: '2027-03-20', status: 'DRAFT' },
    ]} selectedId="event-1" onSelect={onSelect} />)

    await userEvent.selectOptions(screen.getByLabelText('Current event'), 'event-2')
    expect(onSelect).toHaveBeenCalledWith('event-2')
  })
})
