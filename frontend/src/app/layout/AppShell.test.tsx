import { useState } from 'react'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import { AppShell } from './AppShell'

describe('AppShell', () => {
  it('provides landmarks, keyboard escape and visible event scope', () => {
    render(
      <MemoryRouter>
        <AppShell
          currentEventName={null}
          navigation={[{ label: 'Dashboard', to: '/' }, { label: 'Proposals', to: '/proposals' }]}
        >
          <h1>Dashboard</h1>
        </AppShell>
      </MemoryRouter>,
    )

    expect(screen.getByRole('link', { name: 'Skip to main content' })).toHaveAttribute('href', '#main-content')
    expect(screen.getByRole('navigation', { name: 'Primary navigation' })).toBeInTheDocument()
    expect(screen.getByText('No event selected')).toBeInTheDocument()
    expect(screen.getByRole('main')).toContainElement(screen.getByRole('heading', { name: 'Dashboard' }))
  })

  it('shows the active account and lets that user sign out', async () => {
    function Harness() {
      const [signedOut, setSignedOut] = useState(false)
      if (signedOut) return <p>Signed out safely</p>
      return (
        <MemoryRouter>
          <AppShell
            currentEventName="Riang Raya"
            navigation={[{ label: 'Dashboard', to: '/' }]}
            account={{ displayName: 'Welfare Director', email: 'welfare@example.test' }}
            onLogout={() => setSignedOut(true)}
          >
            <h1>Dashboard</h1>
          </AppShell>
        </MemoryRouter>
      )
    }

    render(<Harness />)
    expect(screen.getByText('welfare@example.test')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Sign out' }))
    expect(screen.getByText('Signed out safely')).toBeInTheDocument()
  })
})

