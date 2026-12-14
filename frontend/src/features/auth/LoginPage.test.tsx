import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { LoginPage } from './LoginPage'

describe('LoginPage', () => {
  it('validates required fields without sending a request', async () => {
    const login = vi.fn()
    render(<LoginPage onLogin={login} />)

    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(await screen.findByText('Enter your email address.')).toBeInTheDocument()
    expect(screen.getByText('Enter your password.')).toBeInTheDocument()
    expect(login).not.toHaveBeenCalled()
  })

  it('submits credentials and preserves them when the server rejects the request', async () => {
    const login = vi.fn().mockRejectedValue(new Error('Email or password is incorrect.'))
    render(<LoginPage onLogin={login} />)

    await userEvent.type(screen.getByLabelText('Email address'), 'director@example.test')
    await userEvent.type(screen.getByLabelText('Password'), 'incorrect-password')
    await userEvent.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Email or password is incorrect.')
    expect(screen.getByLabelText('Email address')).toHaveValue('director@example.test')
    expect(screen.getByLabelText('Password')).toHaveValue('incorrect-password')
  })
})
