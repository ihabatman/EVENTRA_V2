import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Archive } from './Archive'
import { App } from './App'

afterEach(() => {
  cleanup()
  history.replaceState(null, '', '/')
  vi.unstubAllGlobals()
})

it('lets directors cancel and review the new list after a conflict', async () => {
  const user = userEvent.setup()
  const done = vi.fn()
  const posts: string[] = []
  vi.stubGlobal('fetch', async (path: string, init: RequestInit) => {
    if (path.endsWith('/csrf')) return Response.json({ token: 'test' })
    if (path.endsWith('/completion')) return Response.json(posts.length ? [] : [{ id: 0, name: 'Overall' }, { id: 7, name: 'Overall' }])
    posts.push(String(init.body))
    return new Response(null, { status: posts.length === 1 ? 409 : 204 })
  })
  render(<Archive eventId={1} onRefresh={done} />)
  await user.tab()
  await user.keyboard('{Enter}')
  await screen.findByText('Overall event report')
  await screen.findByText('Department report for Overall')
  await user.click(screen.getByText('Go back'))
  expect(posts).toHaveLength(0)
  await user.click(screen.getByText('Complete event'))
  await user.click(await screen.findByText('Proceed'))
  await screen.findByRole('alert')
  expect(done).not.toHaveBeenCalled()
  await user.click(screen.getByText('Try again'))
  expect(posts.map(body => JSON.parse(body).acknowledgedMissing)).toEqual([[0, 7], []])
  expect(done).toHaveBeenCalledOnce()
})

it('refreshes into read-only details after completion in another session', async () => {
  const user = userEvent.setup()
  const event = { id: 1, name: 'Fair', role: 'DIRECTOR', archived: false }
  history.replaceState(null, '', '/events/1')
  vi.stubGlobal('fetch', async (path: string) => {
    if (path === '/api/events') return Response.json([event])
    if (path === '/api/events/1') return Response.json(event)
    if (path.endsWith('/completion')) {
      event.archived = true
      return new Response(null, { status: 409 })
    }
    return Response.json({ departments: [] })
  })
  render(<App />)
  await user.click(await screen.findByText('Complete event'))
  await user.click(await screen.findByText('Refresh event'))
  await screen.findByText('Archived')
  expect(screen.queryByText('Complete event')).toBeNull()
  expect(screen.queryByText('Edit details')).toBeNull()
})

it('separates past assignments and preserves read-only proposal access', async () => {
  const user = userEvent.setup()
  const past = { id: 1, name: 'History', role: 'DIRECTOR', archived: true }
  vi.stubGlobal('fetch', async (path: string) => {
    if (path === '/api/events') return Response.json([past, { id: 2, name: 'Current', archived: false }])
    if (path === '/api/events/1') return Response.json(past)
    return Response.json({ departments: [] })
  })
  render(<App />)
  await screen.findByText('Current')
  expect(screen.queryByText('History')).toBeNull()
  await user.click(screen.getByText('Past events'))
  await user.click(await screen.findByText('History'))
  expect((await screen.findByText(/Download approved proposal/)).getAttribute('href')).toBe('/api/events/1/proposal')
  expect(screen.queryByText('Edit details')).toBeNull()
  expect(screen.queryByText('Complete event')).toBeNull()
})
