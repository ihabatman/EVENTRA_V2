import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { TaskDetail } from './TaskDetail'

it('names duplicate checkboxes by their position in the checklist', () => {
  const task = { version: 7, id: 4, title: 'Badges', description: 'Print badges', deadline: '2027-02-14',
    priority: 'High', pic: 8, supporters: [2], checklist: ['Print (item 2)','Print','Print'], checked: [2],
    status: 'In progress', canUpdate: true, isPic: false }
  render(<TaskDetail path="/tasks/4" task={task} setTask={vi.fn()} onDenied={vi.fn()} />)
  expect(screen.getByRole('checkbox', { name: '1. Print (item 2)' })).toBeTruthy()
  expect(screen.getByRole('checkbox', { name: '2. Print', checked: true })).toBeTruthy()
  expect(screen.getByRole('checkbox', { name: '3. Print', checked: false })).toBeTruthy()
})

afterEach(() => { cleanup(); vi.unstubAllGlobals() })

it('keeps the final tick separate from PIC confirmation and shows ordered history', async () => {
  const user = userEvent.setup()
  const path = '/events/1/departments/1/tasks/4'
  const task = { version: 7, id: 4, title: 'Badges', description: 'Print badges', deadline: '2027-02-14',
    priority: 'High', pic: 8, supporters: [2], checklist: ['Print','Sort'], checked: [1],
    status: 'In progress', canUpdate: true, isPic: false }
  const fetch = vi.fn(async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({ token: 'test' })
    if (url.endsWith('/progress')) {
      expect(JSON.parse(String(init.body))).toEqual({ item: 2, checked: true })
      task.checked.push(2)
      return new Response(null, { status: 204 })
    }
    if (url.endsWith('/complete')) {
      task.status = 'Completed'
      return new Response(null, { status: 204 })
    }
    if (url.endsWith('/history')) return Response.json(['Created Badges','Checked Sort'].map(details =>
      ({ details, actor: 'student@example.org', timestamp: '2026-12-14T09:30:00Z' })))
    return Response.json(task)
  })
  vi.stubGlobal('fetch',fetch)
  function Detail({ isPic }: { isPic: boolean }) {
    const [current, setCurrent] = useState({ ...task, isPic })
    return <TaskDetail path={path} task={current} setTask={setCurrent} onDenied={vi.fn()} />
  }
  const supporter = render(<Detail isPic={false} />)
  screen.getByLabelText('Sort').focus()
  await user.keyboard(' ')
  await screen.findByText(/waiting for the PIC/i)
  expect(screen.queryByText('Confirm completion')).toBeNull()
  expect(fetch.mock.calls.some(([url]) => url.endsWith('/complete'))).toBe(false)
  supporter.unmount()
  render(<Detail isPic />)
  await user.click(screen.getByText('Confirm completion'))
  await screen.findByText('Completed')
  await user.click(screen.getByText('Task history'))
  await screen.findByText('Checked Sort')
  expect(screen.getAllByRole('listitem').map(row => row.textContent)).toEqual([
    expect.stringContaining('Created Badges'), expect.stringContaining('Checked Sort')])
})
