import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Reports } from './Reports'

afterEach(() => { cleanup(); vi.unstubAllGlobals() })
const draft = {scope:1, name:'Registration', evidence:{tasks:['Badges'], committee:['Student']}}

it('previews evidence and saves and edits a report', async () => {
  const user = userEvent.setup()
  let saved: Record<string,unknown> | undefined
  vi.stubGlobal('fetch', async (url:string, init:RequestInit) => {
    if (url === '/api/csrf') return Response.json({token:'test'})
    if (init.method === 'POST' || (url.endsWith('/7') && init.method === 'PATCH')) {
      saved = {...draft, id:7, editable:true, ...Object.fromEntries(init.body as FormData)}
      return new Response(null,{status:204})
    }
    return Response.json(saved ? {drafts:[], reports:[saved]} : {drafts:[draft], reports:[]})
  })
  render(<Reports eventId={1}/>)
  await user.click(screen.getByText('Reports'))
  expect(await screen.findByText('Badges')).toBeTruthy()
  for (const name of ['Duties','Achievements','Challenges','Recommendations'])
    await user.type(screen.getByLabelText(name),'Test ' + name)
  await user.click(screen.getByText('Submit report'))
  await user.click(await screen.findByText('Edit report'))
  await user.type(screen.getByLabelText('Duties'),' revised')
  await user.click(screen.getByText('Save changes'))
  expect(await screen.findByText('Test Duties revised')).toBeTruthy()
})

it('retries a failed load and shows other reports read only', async () => {
  const user = userEvent.setup()
  vi.stubGlobal('fetch',vi.fn().mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json({drafts:[],reports:[{...draft,id:3,attached:true}]})))
  render(<Reports eventId={2}/>)
  await user.click(screen.getByText('Reports'))
  await user.click(await screen.findByText('Retry'))
  expect((await screen.findByRole('link')).getAttribute('href')).toBe('/api/events/2/reports/3/file')
  expect(screen.queryByText('Edit report')).toBeNull()
})
