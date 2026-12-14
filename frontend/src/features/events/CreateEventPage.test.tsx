import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { CreateEventPage } from './CreateEventPage'

describe('CreateEventPage', () => {
  it('validates required fields before creating a draft', async () => {
    const create = vi.fn()
    render(<CreateEventPage onCreate={create} onCancel={vi.fn()} />)
    await userEvent.click(screen.getByRole('button', { name: 'Create draft event' }))
    expect(await screen.findByText('Enter an event title.')).toBeInTheDocument()
    expect(screen.getByText('Enter a venue.')).toBeInTheDocument()
    expect(screen.getByText('Choose a proposed date.')).toBeInTheDocument()
    expect(create).not.toHaveBeenCalled()
  })

  it('creates a draft with trimmed values', async () => {
    const create = vi.fn().mockResolvedValue(undefined)
    render(<CreateEventPage onCreate={create} onCancel={vi.fn()} />)
    await userEvent.type(screen.getByLabelText('Event title'), ' Dean List Ceremony ')
    await userEvent.type(screen.getByLabelText('Venue'), ' Multipurpose Hall ')
    await userEvent.type(screen.getByLabelText('Proposed date'), '2027-03-01')
    await userEvent.click(screen.getByRole('button', { name: 'Create draft event' }))
    expect(create).toHaveBeenCalledWith({
      title: 'Dean List Ceremony', venue: 'Multipurpose Hall', proposedDate: '2027-03-01',
    })
  })
})
