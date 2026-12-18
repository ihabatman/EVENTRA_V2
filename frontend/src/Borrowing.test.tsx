import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Borrowing } from './Borrowing'

afterEach(() => { cleanup(); vi.unstubAllGlobals() })

const pending = { id: 6, department: 'Media', eventName: 'Expo', status: 'PENDING', canDecide: true,
  purpose: 'Reception', startDate: '2027-01-01', endDate: '2027-01-02', lines: [{name:'Chair',quantity:45}] }

it('sends selected quantities for the local leader and displays saved status', async () => {
  const user = userEvent.setup()
  let saved = false
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({token:'test'})
    if (url === '/api/events/1/departments/3/requests') {
      const data = JSON.parse(String(init.body))
      saved = data.lines.length === 1 && data.lines[0].quantity === 45 && data.lines[0].typeId === 9 &&
        data.purpose === pending.purpose && data.startDate === pending.startDate && data.endDate === pending.endDate
    }
    return Response.json({ departments:[{id:3,name:'Media'}], items:[{id:9,name:'Chair',usable:45}],
      requests: saved ? [{...pending,canDecide:false}] : [] })
  })
  render(<Borrowing eventId={1} />)
  await user.click(screen.getByText('Borrowing requests'))
  await user.type(await screen.findByLabelText('Purpose'),pending.purpose)
  fireEvent.change(screen.getByLabelText('Start date'), {target:{value:pending.startDate}})
  fireEvent.change(screen.getByLabelText('End date'), {target:{value:pending.endDate}})
  await user.type(screen.getByLabelText(/Chair/),'45')
  await user.click(screen.getByText('Send request'))
  expect(await screen.findByText('Pending')).toBeTruthy()
  expect(screen.queryByText('Approve')).toBeNull()
})

it('warns before an override and shows the saved explanation', async () => {
  const user = userEvent.setup()
  let saved = false
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    if (url === '/api/csrf') return Response.json({token:'test'})
    if (url === '/api/requests/6/decision') {
      const data = JSON.parse(String(init.body))
      if (!data.override) return Response.json(['Chair needs 75, only 50 usable'],{status:422})
      saved = data.explanation === 'External hire' && data.outcome === 'APPROVED'
    }
    return Response.json({departments:[],items:[],requests:[saved ?
      {...pending,status:'APPROVED',canDecide:false,explanation:'External hire'} : pending]})
  })
  render(<Borrowing />)
  await user.click(screen.getByText('Borrowing requests'))
  await user.click(await screen.findByText('Approve'))
  expect((await screen.findByRole('alert')).textContent).toMatch(/capacity/i)
  await user.type(screen.getByLabelText(/Explanation/),'External hire')
  await user.click(screen.getByText('Approve over capacity'))
  expect(await screen.findByText(/External hire/)).toBeTruthy()
  expect(screen.queryByText('Reject')).toBeNull()
})

it('keeps the other pending explanation when rejecting one request', async () => {
  const user = userEvent.setup()
  let saved = false
  vi.stubGlobal('fetch',async (url:string) => {
    if (url === '/api/csrf') return Response.json({token:'test'})
    if (url === '/api/requests/6/decision') saved = true
    return Response.json({departments:[],items:[],requests:[
      saved ? {...pending,status:'REJECTED',canDecide:false} : pending, {...pending,id:7}]})
  })
  render(<Borrowing />)
  await user.click(screen.getByText('Borrowing requests'))
  const inputs = await screen.findAllByLabelText(/Explanation/)
  await user.type(inputs[0],'Unavailable')
  await user.type(inputs[1],'Keep this')
  await user.click(screen.getAllByText('Reject')[0])
  await screen.findByText('Rejected')
  expect(screen.getByDisplayValue('Keep this')).toBeTruthy()
})
