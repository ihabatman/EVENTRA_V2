import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { VisitorPanel } from './VisitorPanel'
import { VisitorPage } from './VisitorPage'

afterEach(() => { cleanup(); vi.unstubAllGlobals() })

it('creates a window and shares the same fragment link on reload', async () => {
  const user = userEvent.setup()
  let saved: object | null = null
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (url === '/api/events/1/visitor-totals') return Response.json({ total: 0, daily: [], window: saved })
    if (url === '/api/events/1/visitor-window') {
      const { start, end } = JSON.parse(String(init.body))
      if (start === '2027-02-15T23:30' && end === '2027-02-16T00:30')
        return Response.json(saved = { start, end, code: 'sample' }, { status: 201 })
    }
    return new Response(null, { status: 400 })
  })
  const panel = <VisitorPanel eventId={1} role="DIRECTOR" archived={false} />
  const view = render(panel)
  await user.click(screen.getByText('Visitors'))
  fireEvent.change(await screen.findByLabelText(/Opens/), { target: { value: '2027-02-15T23:30' } })
  fireEvent.change(screen.getByLabelText(/Closes/), { target: { value: '2027-02-16T00:30' } })
  await user.click(screen.getByRole('button', { name: 'Create visitor QR' }))
  expect(await screen.findByRole('img')).toBeTruthy()
  view.unmount()
  render(panel)
  await user.click(screen.getByText('Visitors'))
  expect(await screen.findByDisplayValue(location.origin + '/visitor#sample')).toBeTruthy()
})

it('requires explicit confirmation and never puts the code in a request URL', async () => {
  const user = userEvent.setup()
  let count = 0
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (JSON.parse(String(init.body)).code === 'sample' && init.method === 'POST') {
      if (url === '/api/visitor/lookup') return Response.json({ name: 'Fair' })
      if (url === '/api/visitor/confirm') {
        count++
        return new Response(null, { status: 204 })
      }
    }
    return new Response(null, { status: 404 })
  })
  for (let i = 0; i < 6; i++) {
    const view = render(<VisitorPage code="sample" />)
    await screen.findByText('Fair')
    expect(count).toBe(i)
    await user.click(screen.getByRole('button', { name: 'Check In' }))
    await screen.findByText(/Check-in recorded/)
    expect(count).toBe(i + 1)
    view.unmount()
  }
})

it('hides unavailable check-in and member controls', async () => {
  vi.stubGlobal('fetch', async () => new Response(null, { status: 404 }))
  render(<><VisitorPage code="invalid" /><VisitorPanel eventId={1} role="MEMBER" archived={false} /></>)
  await screen.findByRole('alert')
  expect(screen.queryByText('Visitors')).toBeNull()
  expect(screen.queryByText('Check In')).toBeNull()
})
