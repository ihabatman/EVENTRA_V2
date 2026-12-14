import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it } from 'vitest'
import { useEventScope } from './useEventScope'

const assignedEvents = [
  { publicId: 'event-1', title: 'Dean List', venue: 'Hall A', proposedDate: '2027-01-15', status: 'DRAFT' as const },
  { publicId: 'event-2', title: 'Riang Raya', venue: 'Hall B', proposedDate: '2027-02-20', status: 'DRAFT' as const },
]

function EventScopeHarness() {
  const [shellScope, setShellScope] = useState<string | null>(null)
  const scope = useEventScope(setShellScope)
  return <>
    <p>State: {scope.status}</p>
    <p>Selected: {scope.selected?.title ?? 'None'}</p>
    <p>Event ID: {scope.eventId || 'None'}</p>
    <p>Shell scope: {shellScope ?? 'None'}</p>
    <button type="button" onClick={() => scope.selectEvent('event-2')}>Select Riang Raya</button>
  </>
}

describe('useEventScope', () => {
  it('owns fallback selection and synchronizes the selected event with the shell', async () => {
    const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false, staleTime: Infinity } } })
    queryClient.setQueryData(['events'], assignedEvents)

    render(<QueryClientProvider client={queryClient}><EventScopeHarness /></QueryClientProvider>)

    expect(screen.getByText('State: ready')).toBeInTheDocument()
    expect(screen.getByText('Selected: Dean List')).toBeInTheDocument()
    expect(await screen.findByText('Shell scope: Dean List')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Select Riang Raya' }))

    expect(screen.getByText('Selected: Riang Raya')).toBeInTheDocument()
    expect(screen.getByText('Event ID: event-2')).toBeInTheDocument()
    expect(await screen.findByText('Shell scope: Riang Raya')).toBeInTheDocument()
  })
})
