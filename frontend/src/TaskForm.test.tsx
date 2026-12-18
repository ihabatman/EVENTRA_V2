import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { TaskForm } from './TaskForm'
import type { Department } from './Roster'

afterEach(() => { cleanup(); vi.unstubAllGlobals() })

it('creates and reopens a High priority task with two supporters', async () => {
  const user = userEvent.setup()
  const department: Department = { id: 1, name: 'Media', canManage: true, people: [
    { role: 'LEADER', id: 8, email: 'lead@example.org' },
    { role: 'MEMBER', id: 2, email: 'first@example.org' },
    { role: 'MEMBER', id: 9, email: 'second@example.org' },
  ] }
  const path = '/events/1/departments/1/tasks'
  let saved: Record<string, unknown> | undefined
  const fetch = vi.fn(async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (init.method === 'POST') {
      saved = JSON.parse(String(init.body))
      return Response.json(4, { status: 201 })
    }
    const task = { ...saved, id: 4, pic: 8 }
    return Response.json(url.endsWith('/4') ? task : saved ? [task] : [])
  })
  vi.stubGlobal('fetch', fetch)
  render(<TaskForm path={path} department={department} onDenied={vi.fn()} />)
  await user.click(screen.getByRole('button', { name: /Tasks/ }))
  await user.click(await screen.findByText('New task'))
  await user.type(screen.getByLabelText('Task title'), 'Badges')
  await user.type(screen.getByLabelText('Description'), 'Print badges')
  await user.type(screen.getByLabelText('Deadline'), '2027-02-14')
  await user.selectOptions(screen.getByLabelText('Priority'), 'High')
  await user.selectOptions(screen.getByLabelText(/Person in charge/), '8')
  await user.click(screen.getByLabelText('first@example.org'))
  await user.click(screen.getByLabelText('second@example.org'))
  await user.type(screen.getByLabelText(/Checklist/), 'Print{Enter}Sort')
  await user.click(screen.getByText('Create task'))
  await user.click(await screen.findByText('Badges'))
  await screen.findByText('Print badges')
  expect(fetch).toHaveBeenCalledWith('/api' + path + '/4', expect.anything())
  expect(saved).toMatchObject({ pics: [8], supporters: [2, 9], priority: 'High', checklist: ['Print', 'Sort'] })
  expect(screen.getByText('Sort')).toBeTruthy()
  expect(screen.getByText(/second@example.org/)).toBeTruthy()
})

it('blocks editing when reopening a task with a newly assigned supporter missing from the roster', async () => {
  const user = userEvent.setup()
  const department: Department = { id: 1, name: 'Media', canManage: true, people: [
    { role: 'LEADER', id: 8, email: 'lead@example.org' },
    { role: 'MEMBER', id: 2, email: 'first@example.org' },
  ] }
  const task = { id: 4, title: 'Badges', description: 'Print badges', deadline: '2027-02-14',
    priority: 'High', pic: 8, supporters: [2], checklist: [] }
  const fetch = vi.fn<(url: string, init: RequestInit) => Promise<Response>>(async url =>
    Response.json(url.endsWith('/4') ? task : [task]))
  vi.stubGlobal('fetch', fetch)
  render(<TaskForm path="/events/1/departments/1/tasks" department={department} onDenied={vi.fn()} />)
  await user.click(screen.getByText('Tasks'))
  await user.click(await screen.findByText('Badges'))
  await screen.findByText('Edit task')
  await user.click(screen.getByText('Back to tasks'))
  task.supporters.push(9)
  await user.click(await screen.findByText('Badges'))
  await screen.findByText('Print badges')
  expect(screen.queryByText('Edit task')).toBeNull()
  expect(screen.getByRole('alert').textContent).toMatch(/refresh/i)
  expect(fetch.mock.calls.some(([, init]) => init.method === 'PATCH')).toBe(false)
})

it('submits the refreshed task version and prompts reload on conflict', async () => {
  const user = userEvent.setup()
  const task = { version: 7, id: 4, title: 'Badges', description: 'Print badges', deadline: '2027-02-14',
    priority: 'High', pic: 8, supporters: [], checklist: [], status: 'Open' }
  const department: Department = { id: 1, name: 'Media', canManage: true, people: [
    { role: 'LEADER', id: 8, email: 'leader@example.org' } ] }
  let edit
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (init.method === 'PATCH') {
      edit = JSON.parse(String(init.body))
      return new Response(null, { status: 409 })
    }
    return Response.json(url.endsWith('/4') ? task : [task])
  })
  render(<TaskForm path="/events/1/departments/1/tasks" department={department} onDenied={vi.fn()} />)
  await user.click(screen.getByText('Tasks'))
  await user.click(await screen.findByText('Badges'))
  await screen.findByText('Open')
  task.version++
  task.status = 'In progress'
  await user.click(screen.getByText('Refresh progress'))
  await screen.findByText('In progress')
  await user.click(screen.getByText('Edit task'))
  await user.selectOptions(screen.getByLabelText('Priority'), 'Low')
  await user.click(screen.getByText('Save task'))
  expect(edit).toMatchObject({ version: 8, priority: 'Low' })
  expect((await screen.findByRole('alert')).textContent).toMatch(/reload/i)
})

it('retains refreshed checklist state when a PIC cancels editing', async () => {
  const user = userEvent.setup()
  const task = { id: 4, title: 'Badges', description: 'Print badges', deadline: '2027-02-14',
    priority: 'High', pic: 8, supporters: [], checklist: ['Print'], checked: [] as number[],
    isPic: true, canUpdate: true, status: 'Open' }
  const department: Department = { id: 1, name: 'Media', canManage: true, people: [
    { role: 'LEADER', id: 8, email: 'leader@example.org' } ] }
  vi.stubGlobal('fetch', async (url: string) => Response.json(url.endsWith('/4') ? task : [task]))
  render(<TaskForm path="/events/1/departments/1/tasks" department={department} onDenied={vi.fn()} />)
  await user.click(screen.getByText('Tasks'))
  await user.click(await screen.findByText('Badges'))
  await screen.findByText(/0 of 1 checked/)
  task.checked.push(1)
  await user.click(screen.getByText('Refresh progress'))
  await screen.findByText(/1 of 1 checked/)
  await user.click(screen.getByText('Edit task'))
  await user.click(screen.getByText('Cancel'))
  expect((screen.getByLabelText('Print') as HTMLInputElement).checked).toBe(true)
})
