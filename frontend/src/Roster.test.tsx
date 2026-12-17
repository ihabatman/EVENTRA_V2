import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Roster } from './Roster'

afterEach(() => { cleanup(); vi.unstubAllGlobals() })

it('adds Logistics, appoints its leader and adds and removes a member', async () => {
  const user = userEvent.setup()
  const path = '/api/events/1/departments'
  const people: { id: number, email: string, role: string }[] = []
  const departments: { id: number, name: string, canManage: boolean, people: typeof people }[] = []
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (url === path && !init.method) return Response.json({ canCreate: true, canAppoint: true, departments })
    const body = JSON.parse(String(init.body || '{}'))
    if (url === path) departments.push({ id: 7, name: body.name, canManage: true, people })
    else if (url === path + '/7/leader') people.push({ id: 8, email: body.email, role: 'LEADER' })
    else if (url === path + '/7/members') people.push({ id: 2, email: body.email, role: 'MEMBER' })
    else if (url === path + '/7/members/2' && init.method === 'DELETE') {
      people.pop()
      return new Response(null, { status: 204 })
    } else return new Response(null, { status: 400 })
    return new Response(null, { status: 201 })
  })
  render(<Roster eventId={1} onDenied={vi.fn()} />)
  await user.type(await screen.findByLabelText('Department name'), 'Logistics')
  await user.click(screen.getByText('Add department'))
  await screen.findByRole('heading', { name: 'Logistics' })
  await user.type(screen.getByLabelText('UniKL email'), 'leader@s.unikl.edu.my')
  await user.click(screen.getByText('Appoint leader'))
  await screen.findByText('leader@s.unikl.edu.my')
  await user.type(screen.getByLabelText('UniKL email'), 'student@s.unikl.edu.my')
  expect((screen.getByLabelText('UniKL email') as HTMLInputElement).value).toBe('student@s.unikl.edu.my')
  await user.click(screen.getByText('Add member'))
  await user.click(await screen.findByRole('button', { name: /Remove student/ }))
  await user.click(screen.getByText('Confirm removal'))
  await screen.findByText('Member removed.')
  expect(screen.queryByText('student@s.unikl.edu.my')).toBeNull()
  expect(screen.getByText('leader@s.unikl.edu.my')).toBeTruthy()
})

it('shows no mutation controls for read-only rosters', async () => {
  vi.stubGlobal('fetch', async () => Response.json({
    canCreate: false, canAppoint: false,
    departments: [{ id: 7, name: 'Media', canManage: false, people: [] }],
  }))
  render(<Roster eventId={1} onDenied={vi.fn()} />)
  await screen.findByText('Media')
  expect(screen.queryByRole('button')).toBeNull()
})

it('keeps a task draft when another department is added', async () => {
  const user = userEvent.setup()
  const departments = [{ id: 1, name: 'Media', canManage: true,
    people: [{ role: 'LEADER', id: 8, email: 'lead@example.org' }] }]
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url.endsWith('/csrf')) return Response.json({ token: 'test' })
    if (url.endsWith('/tasks')) return Response.json([])
    if (init.method === 'POST') {
      departments.push({ id: 2, name: 'Logistics', canManage: true, people: [] })
      return new Response(null, { status: 201 })
    }
    return Response.json({ canCreate: true, canAppoint: true, departments })
  })
  render(<Roster eventId={1} onDenied={vi.fn()} />)
  await user.click(await screen.findByText('Tasks'))
  await user.click(await screen.findByText('New task'))
  await user.type(screen.getByLabelText('Task title'), 'Print badges')
  await user.type(screen.getByLabelText('Department name'), 'Logistics')
  await user.click(screen.getByText('Add department'))
  await screen.findByText('Logistics')
  expect(screen.getByDisplayValue('Print badges')).toBeTruthy()
})
