import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { PublicCheckInCard } from './PublicCheckInPage'

describe('PublicCheckInCard', () => {
  it('shows a privacy notice and submits without visitor identity fields', async () => {
    const submit=vi.fn().mockResolvedValue(undefined)
    render(<PublicCheckInCard eventName="Riang Raya" onSubmit={submit} />)
    expect(screen.getByText(/does not ask for your name/i)).toBeInTheDocument()
    expect(screen.queryByRole('textbox')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button',{name:'Check in'}))
    expect(submit).toHaveBeenCalledWith()
    expect(await screen.findByRole('status')).toHaveTextContent('Check-in submitted')
  })
})
