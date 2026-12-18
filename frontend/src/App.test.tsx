import { afterEach, expect, it, vi } from 'vitest'
import { act, cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { App } from './App'

afterEach(() => {
  cleanup()
  history.replaceState(null, '', '/')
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

it('offers eligible users their first event after a forbidden deep link', async () => {
  history.replaceState(null, '', '/events/42')
  vi.stubGlobal('fetch', async (path: string) => {
    if (path === '/api/events') return Response.json([])
    if (path === '/api/events/eligibility') return Response.json({ canCreate: true })
    return new Response(null, { status: 403 })
  })
  render(<App />)
  await screen.findByRole('alert')
  expect(location.pathname).toBe('/')
  expect(screen.getByRole('button', { name: 'Create event' })).toBeTruthy()
  expect(screen.queryByRole('button', { name: 'Reports' })).toBeNull()
})

it('opens the selected assigned event', async () => {
  const event = { id: 1, name: 'Design fair', venue: 'Hall 1', startDate: '2027-02-01', role: 'MEMBER' }
  vi.stubGlobal('fetch', async (path: string) =>
    Response.json(path.endsWith('/departments') ? { departments: [] } : path === '/api/events/1' ? event : [event]))
  render(<App />)
  await userEvent.click(await screen.findByRole('button', { name: /Design fair/ }))
  expect(await screen.findByRole('heading', { name: 'Design fair' })).toBeTruthy()
  expect(screen.queryByRole('button', { name: 'Reports' })).toBeNull()
})

it('clears the previous list when history restoration fails', async () => {
  vi.stubGlobal('fetch', vi.fn()
    .mockResolvedValueOnce(Response.json([{ id: 1, name: 'Private fair' }]))
    .mockRejectedValueOnce(new Error('Offline')))
  render(<App />)
  await screen.findByText('Private fair')
  await act(async () => { window.dispatchEvent(new PageTransitionEvent('pageshow', { persisted: true })) })
  expect(await screen.findByRole('alert')).toBeTruthy()
  expect(screen.queryByText('Private fair')).toBeNull()
})

it.each(['logout', 'expiry'])('ignores delayed event responses after %s', async reason => {
  let resolve!: (value: Response) => void
  const delayed = new Promise<Response>(done => { resolve = done })
  let requests = 0
  vi.stubGlobal('fetch', async (path: string) => {
    if (path === '/api/csrf') return Response.json({ token: 'test' })
    if (path === '/api/logout') return new Response(null, { status: 204 })
    if (path === '/api/events/eligibility') return Response.json({ canCreate: false })
    if (++requests === 2) return delayed
    return Response.json([])
  })
  render(<App />)
  await screen.findByText('No events assigned')
  await act(async () => { window.dispatchEvent(new PopStateEvent('popstate')) })
  if (reason === 'logout') {
    await act(async () => { window.dispatchEvent(new PopStateEvent('popstate')) })
    await userEvent.click(await screen.findByRole('button', { name: 'Sign out' }))
  } else {
    await act(async () => { window.dispatchEvent(new Event('session-ended')) })
  }
  await act(async () => { resolve(Response.json([{ id: 1, name: 'Private fair' }])) })
  expect(screen.queryByText('Private fair')).toBeNull()
  expect(await screen.findByLabelText('UniKL email')).toBeTruthy()
})
