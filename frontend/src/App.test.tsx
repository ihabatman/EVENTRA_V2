import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { App } from './App'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

it('signs in with an empty assignment list and returns to sign-in after logout', async () => {
  let authenticated = false
  vi.stubGlobal('fetch', async (path: string, init: RequestInit) => {
    if (path === '/api/csrf') return Response.json({ token: 'test' })
    if (path === '/api/login' || path === '/api/logout') {
      if (!new Headers(init.headers).has('X-CSRF-TOKEN')) return new Response(null, { status: 403 })
      authenticated = path.endsWith('login')
      return new Response(null, { status: 204 })
    }
    return authenticated ? Response.json([]) : new Response(null, { status: 401 })
  })
  const user = userEvent.setup()
  render(<App />)
  await user.type(await screen.findByLabelText('UniKL email'), 'student@s.unikl.edu.my')
  await user.type(screen.getByLabelText('Password'), crypto.randomUUID())
  await user.click(screen.getByRole('button', { name: 'Sign in' }))
  expect(await screen.findByText('No events assigned')).toBeTruthy()
  await user.click(screen.getByRole('button', { name: 'Sign out' }))
  expect(await screen.findByLabelText('UniKL email')).toBeTruthy()
})

it('opens the selected assigned event', async () => {
  const event = { id: 1, name: 'Design fair', venue: 'Hall 1', startDate: '2027-02-01' }
  vi.stubGlobal('fetch', async (path: string) =>
    Response.json(path === '/api/events/1' ? event : [event]))
  render(<App />)
  await userEvent.click(await screen.findByRole('button', { name: /Design fair/ }))
  expect(await screen.findByRole('heading', { name: 'Design fair' })).toBeTruthy()
})
