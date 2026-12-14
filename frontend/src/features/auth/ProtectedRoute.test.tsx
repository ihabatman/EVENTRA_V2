import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import { ProtectedRoute } from './ProtectedRoute'

describe('ProtectedRoute', () => {
  it('shows an accessible loading state while the session is checked', () => {
    render(<ProtectedRoute state="loading"><p>Private</p></ProtectedRoute>)
    expect(screen.getByRole('status')).toHaveTextContent('Checking your session')
    expect(screen.queryByText('Private')).not.toBeInTheDocument()
  })

  it('offers recovery when the session has expired', () => {
    render(
      <MemoryRouter>
        <ProtectedRoute state="signed-out"><p>Private</p></ProtectedRoute>
      </MemoryRouter>,
    )
    expect(screen.getByRole('heading', { name: 'Your session has ended' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Return to sign in' })).toHaveAttribute('href', '/login')
  })

  it('renders protected content for an authenticated session', () => {
    render(<ProtectedRoute state="authenticated"><p>Private</p></ProtectedRoute>)
    expect(screen.getByText('Private')).toBeInTheDocument()
  })
})
