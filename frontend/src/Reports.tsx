import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import './reports.css'

const fields = ['duties','achievements','challenges','recommendations'] as const
type Draft = {scope:number, name:string, evidence:{tasks:string[], committee:string[]}}
type Report = Draft & Record<typeof fields[number],string> & {
  id:number, author:string, version:number, attached:boolean, editable:boolean
}
type Page = {drafts:Draft[], reports:Report[]}

function Evidence({evidence}: Draft) {
  return <>
    <h4>Completed tasks</h4>
    {evidence.tasks.length ? <ul>{evidence.tasks.map((task,i) => <li key={i}>{task}</li>)}</ul> :
      <p>No completed tasks.</p>}
    <h4>Committee</h4>
    <ul>{evidence.committee.map(person => <li key={person}>{person}</li>)}</ul>
  </>
}

export function Reports({eventId}: {eventId:number}) {
  const path = '/events/' + eventId + '/reports'
  const [open,setOpen] = useState(false)
  const [page,setPage] = useState<Page>()
  const [revision,setRevision] = useState(0)
  const [editing,setEditing] = useState<number>()
  const [busy,setBusy] = useState(false)
  const [error,setError] = useState('')
  const [message,setMessage] = useState('')

  function reload() {
    setError('')
    setPage(undefined)
    setEditing(undefined)
    setRevision(n => n+1)
  }

  useEffect(() => {
    if (!open) return
    const controller = new AbortController()
    api<Page>(path,{signal:controller.signal}).then(data => {
      if (!controller.signal.aborted) setPage(data)
    }).catch(() => {
      if (!controller.signal.aborted) setError('Could not load reports.')
    })
    return () => controller.abort()
  },[open,path,revision])

  async function save(event:FormEvent<HTMLFormElement>, draft:Draft, report?:Report) {
    event.preventDefault()
    const body = new FormData(event.currentTarget)
    if (fields.some(field => !String(body.get(field)).trim())) {
      setError('Complete all four report fields.')
      return
    }
    body.set('scope',String(draft.scope))
    if (report) body.set('version',String(report.version))
    if (!(body.get('attachment') as File).name) body.delete('attachment')
    setBusy(true)
    setMessage('')
    setError('')
    try {
      await api(path + (report ? '/' + report.id : ''),{method:report ? 'PATCH' : 'POST',body})
      setMessage(report ? 'Changes saved.' : 'Report submitted.')
      reload()
    } catch (err) {
      const status = err instanceof ApiError ? err.status : 0
      setError(status === 409 || status === 403 ? 'The report or your access changed. Refresh reports.' :
        status === 400 || status === 413 ? 'Check the report fields and use a PDF up to 5 MiB.' :
          'Could not save the report. Try again.')
    } finally { setBusy(false) }
  }

  function editor(draft:Draft, report?:Report) {
    return <form aria-label={draft.name + ' report'} onSubmit={e => save(e,draft,report)}>
      {fields.map(field => <label key={field}>{field[0].toUpperCase()+field.slice(1)}
        <textarea required name={field} maxLength={4000} rows={3} defaultValue={report?.[field]}/>
      </label>)}
      <label>{report?.attached ? 'Replace attachment' : 'Attachment'} (optional PDF, up to 5 MiB)
        <input type="file" name="attachment" accept="application/pdf,.pdf"/>
      </label>
      <div className="event-actions">
        <button>{report ? 'Save changes' : 'Submit report'}</button>
        {report && <button className="secondary" type="button" onClick={() => setEditing(undefined)}>Cancel</button>}
      </div>
    </form>
  }

  return <section className="reports" aria-label="Event reports">
    <h2><button aria-label="Reports" aria-expanded={open} disabled={busy} onClick={() => {
      reload()
      setMessage('')
      setOpen(!open)
    }}>Reports</button></h2>
    {open && <>
      <p role="status">{busy ? 'Saving report...' : message}</p>
      {error && <p role="alert">{error}</p>}
      {!page ? error ? <button onClick={reload}>Retry</button> : <p role="status">Loading reports...</p> :
        <fieldset disabled={busy}>
          <button className="refresh" onClick={reload}>Refresh reports</button>
          {!page.reports.length && <p>No reports submitted yet.</p>}
          {page.reports.map(report => <article key={report.id}>
            <h3>{report.name} report</h3>
            <p>By {report.author}</p>
            <Evidence {...report}/>
            {report.attached && <div className="event-actions">
              <a download href={'/api'+path+'/'+report.id+'/file'}>Download attachment (PDF)</a>
            </div>}
            {editing === report.id ? editor(report,report) : <>
              {fields.map(field => <div key={field}>
                <h4>{field[0].toUpperCase()+field.slice(1)}</h4>
                <p>{report[field]}</p>
              </div>)}
              {report.editable && <button onClick={() => setEditing(report.id)}>Edit report</button>}
            </>}
          </article>)}
          {page.drafts.map(draft => <article key={'draft-'+draft.scope}>
            <h3>{draft.name} report</h3>
            <p>Submitting saves the current completed tasks and committee with this report.</p>
            <Evidence {...draft}/>
            {editor(draft)}
          </article>)}
        </fieldset>}
    </>}
  </section>
}
