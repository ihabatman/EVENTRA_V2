import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { App } from './App'

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
  history.replaceState(null, '', '/')
})

const event = { id: 1, role: 'DIRECTOR', name: 'Fair', startDate: '2027-02-15', endDate: '2027-02-16',
  venue: 'Hall 1', description: 'Exhibition', canCreate: true }

it('saves Hall 2 and reopens the original proposal link', async () => {
  let current = event
  vi.stubGlobal('fetch', async (path: string, init: RequestInit) => {
    if (path.endsWith('/departments')) return Response.json({ departments: [] })
    if (path === '/api/csrf') return Response.json({ token: 'test' })
    if (init.method === 'PATCH') {
      current = { ...current, ...JSON.parse(String(init.body)) }
      return new Response(null, { status: 204 })
    }
    return Response.json(path === '/api/events' ? [current] : current)
  })
  const user = userEvent.setup()
  render(<App />)
  const open = async () => user.click(await screen.findByRole('button', { name: /Fair/ }))
  await open()
  await user.click(await screen.findByRole('button', { name: 'Edit details' }))
  const venue = screen.getByLabelText('Venue')
  await user.clear(venue)
  await user.type(venue, 'Hall 2')
  await user.click(screen.getByRole('button', { name: 'Save changes' }))
  await screen.findByText(/Hall 2/)
  await user.click(screen.getByRole('button', { name: /My events/ }))
  await open()
  expect(await screen.findByText(/Hall 2/)).toBeTruthy()
  expect(screen.getByRole('link', { name: /proposal/i }).getAttribute('href')).toBe('/api/events/1/proposal')
})

it.each(['unchanged', 'changed'])('retains the key after timeout with %s details', async retry => {
  const uploads: FormDataEntryValue[] = []
  const keys: FormDataEntryValue[] = []
  vi.stubGlobal('fetch', async (path: string, init: RequestInit) => {
    if (path.endsWith('/departments')) return Response.json({ departments: [] })
    if (path === '/api/csrf') return Response.json({ token: 'test' })
    if (path === '/api/events/eligibility') return Response.json({ canCreate: true })
    if (init.method === 'POST') {
      uploads.push((init.body as FormData).get('proposal')!)
      keys.push((init.body as FormData).get('key')!)
      if (keys.length === 1) throw new Error('timeout')
      if ((init.body as FormData).get('venue') !== event.venue) return new Response(null, { status: 409 })
      return Response.json({ id: 1 })
    }
    if (path === '/api/events') return Response.json(keys.length ? [event] : [])
    return Response.json(event)
  })
  const user = userEvent.setup()
  render(<App />)
  await user.click(await screen.findByRole('button', { name: 'Create event' }))
  await user.type(screen.getByLabelText('Event name'), 'Fair')
  await user.type(screen.getByLabelText('Venue'), 'Hall 1')
  await user.type(screen.getByLabelText('Start date'), event.startDate)
  await user.type(screen.getByLabelText('End date'), event.endDate)
  await user.upload(screen.getByLabelText(/Approved proposal/), new File(['test'], 'fair.pdf', { type: 'application/pdf' }))
  // jsdom does not update native required-file validity after user.upload.
  const save = screen.getByRole('button', { name: 'Create event' })
  fireEvent.submit(save.closest("form")!)
  await screen.findByRole('alert')
  if (retry === 'changed') await user.type(screen.getByLabelText('Venue'), 'A')
  fireEvent.submit(save.closest("form")!)
  if (retry === 'changed') {
    await screen.findByText(/earlier submission was saved/)
    await user.click(screen.getByRole('button', { name: 'Cancel' }))
    await user.click(await screen.findByRole('button', { name: /Fair/ }))
    await screen.findByText(/Hall 1$/)
  }
  expect(await screen.findByRole('heading', { name: 'Fair' })).toBeTruthy()
  expect(uploads.map(file => (file as File).name)).toEqual(['fair.pdf', 'fair.pdf'])
  expect(keys[0]).toBeTruthy()
  expect(keys[1]).toBe(keys[0])
})
