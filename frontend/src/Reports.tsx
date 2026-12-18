import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import './reports.css'

const fields = ['duties','achievements','challenges','recommendations'] as const
type Draft = {scope:number, name:string, evidence:{tasks:string[], committee:string[]}}
type Report = Draft & Record<typeof fields[number],string> & {
  id:number, author:string, version:number, attached:boolean, editable:boolean
}
type Page = {drafts:Draft[], reports:Report[]}

function title({scope,name}: Draft) {
  return scope === 0 ? 'Overall event report' : 'Department report for ' + name
}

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
  const [editing,setEditing] = useState<Report>()
  const [busy,setBusy] = useState(false)
  const [error,setError] = useState('')
  const [message,setMessage] = useState('')

  function reload() {
    setError('')
    setBusy(true)
    setRevision(n => n+1)
  }

  useEffect(() => {
    if (!open) return
    const controller = new AbortController()
    api<Page>(path,{signal:controller.signal}).then(data => {
      if (!controller.signal.aborted) setPage(data)
    }).catch(() => {
      if (!controller.signal.aborted) setError('Could not load reports.')
    }).finally(() => {
      if (!controller.signal.aborted) setBusy(false)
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
      if (report) setEditing(undefined)
      setMessage(report ? 'Changes saved.' : 'Report submitted.')
      reload()
    } catch (err) {
      const status = err instanceof ApiError ? err.status : 0
      setError(status === 409 || status === 403 ? 'The report or your access changed. Cancel any open edit and refresh reports.' :
        status === 400 || status === 413 ? 'Check the report fields and use a PDF up to 5 MiB.' :
          'Could not save the report. Try again.')
      setBusy(false)
    }
  }

  function editor(draft:Draft, report?:Report) {
    return <form aria-label={title(draft)} onSubmit={e => save(e,draft,report)}>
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
      setPage(undefined)
      setEditing(undefined)
      setError('')
      setMessage('')
      setOpen(!open)
    }}>Reports</button></h2>
    {open && <>
      <p role="status">{busy ? 'Updating reports...' : message}</p>
      {error && <p role="alert">{error}</p>}
      {!page ? error ? <button onClick={reload}>Retry</button> : <p role="status">Loading reports...</p> :
        <fieldset disabled={busy}>
          <button className="refresh" onClick={reload}>Refresh reports</button>
          {!page.reports.length && <p>No reports submitted yet.</p>}
          {page.reports.map(report => <article key={report.id}>
            <h3>{title(report)}</h3>
            <p>By {report.author}</p>
            <Evidence {...report}/>
            {report.attached && <div className="event-actions">
              <a download href={'/api'+path+'/'+report.id+'/file'}>Download attachment (PDF)</a>
            </div>}
            {editing?.id === report.id && report.editable ? editor(editing,editing) : <>
              {fields.map(field => <div key={field}>
                <h4>{field[0].toUpperCase()+field.slice(1)}</h4>
                <p>{report[field]}</p>
              </div>)}
              {report.editable && <button disabled={!!editing} onClick={() => setEditing(report)}>Edit report</button>}
            </>}
          </article>)}
          {page.drafts.map(draft => <article key={'draft-'+draft.scope}>
            <h3>{title(draft)}</h3>
            <p>Submitting saves the current completed tasks and committee with this report.</p>
            <Evidence {...draft}/>
            {editor(draft)}
          </article>)}
        </fieldset>}
    </>}
  </section>
}
