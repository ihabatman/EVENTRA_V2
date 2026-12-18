import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { App } from './App'
import { Inventory } from './Inventory'

afterEach(() => { cleanup(); vi.unstubAllGlobals(); history.replaceState(null, '', '/') })

const chair = { id: 1, name: 'Chair', category: 'Furniture', description: 'Folding', location: 'Hall',
  total: 50, damaged: 5, usable: 45, code: 'sample' }

it('lets SRC without appointments add and edit equipment', async () => {
  const user = userEvent.setup()
  const items: typeof chair[] = []
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/events') return Response.json([])
    if (url === '/api/events/eligibility') return Response.json({ canInventory: true })
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (init.method === 'POST' && (init.body as FormData).get('name') === chair.name &&
      ((init.body as FormData).get('image') as File).name === 'a.png') items.push({...chair})
    if (init.method === 'PATCH' && url === '/api/inventory/1') items[0].location = String((init.body as FormData).get('location'))
    return Response.json({ canManage: true, items })
  })
  render(<App />)
  await user.click(await screen.findByText('Equipment'))
  await user.click(await screen.findByText('Add equipment'))
  for (const [label, value] of Object.entries({ Name: 'Chair', Category: 'Furniture', Description: 'Folding',
    Location: 'Hall', Total: '50', Damaged: '5' })) await user.type(screen.getByLabelText(label), value)
  await user.upload(screen.getByLabelText(/Image/), new File(['photo'], 'a.png', { type: 'image/png' }))
  // jsdom does not update native required-file validity after user.upload.
  fireEvent.submit(screen.getByText('Save equipment').closest('form')!)
  const qr = (await screen.findByRole('img', { name: 'Chair QR code' })).outerHTML
  await user.click(screen.getByText('Edit'))
  await user.clear(screen.getByLabelText('Location'))
  await user.type(screen.getByLabelText('Location'), 'Store')
  await user.type(screen.getByLabelText('Damaged'), '1')
  await user.click(screen.getByText('Save equipment'))
  expect(screen.getByRole('alert').textContent).toMatch(/cannot exceed/)
  await user.clear(screen.getByLabelText('Damaged'))
  await user.type(screen.getByLabelText('Damaged'), '5')
  await user.click(screen.getByText('Save equipment'))
  expect(await screen.findByText(/Store/)).toBeTruthy()
  expect(screen.getByRole('img', { name: 'Chair QR code' }).outerHTML).toBe(qr)
})

it('retries and shows zero usable without management controls', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(new Response(null, {status: 500}))
    .mockResolvedValueOnce(Response.json({canManage: false, items: [{...chair, damaged: 50, usable: 0}]})))
  render(<Inventory />)
  await userEvent.click(await screen.findByText('Retry'))
  expect(await screen.findByText('0 usable')).toBeTruthy()
  expect(screen.queryByText(/Add equipment|Edit/)).toBeNull()
})

it('sends the original version and offers reload on a stale edit', async () => {
  vi.stubGlobal('fetch',async (url:string,init:RequestInit) => {
    if (url === '/api/csrf') return Response.json({token:'test'})
    if (init.method === 'PATCH')
      return new Response(null,{status:(init.body as FormData).get('version') === '3' ? 409 : 400})
    return Response.json({canManage:true,items:[{...chair,version:3}]})
  })
  render(<Inventory />)
  await userEvent.click(await screen.findByText('Edit'))
  await userEvent.click(screen.getByText('Save equipment'))
  expect((await screen.findByRole('alert')).textContent).toMatch(/reload/i)
})
