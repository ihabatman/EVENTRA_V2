import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import type { Equipment } from './Inventory'
import './borrowing.css'

const labels = { PENDING: 'Pending', APPROVED: 'Approved', REJECTED: 'Rejected' }
type Loan = {
  id: number, eventName: string, department: string, purpose: string, remarks?: string,
  startDate: string, endDate: string, status: keyof typeof labels, explanation?: string,
  overCapacity: boolean, canDecide: boolean, lines: {typeId:number, name:string, quantity:number}[]
}
type Page = { departments: {id:number, name:string}[], items: Equipment[], requests: Loan[] }

export function Borrowing({eventId}: {eventId?:number}) {
  const [open, setOpen] = useState(false)
  const [page, setPage] = useState<Page>()
  const [revision, setRevision] = useState(0)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [warning, setWarning] = useState<number>()

  useEffect(() => {
    if (!open) return
    const controller = new AbortController()
    const {signal} = controller
    api<Page>(eventId ? '/requests?eventId=' + eventId : '/requests', {signal})
      .then(data => { if (!signal.aborted) setPage(data) })
      .catch(() => { if (!signal.aborted) setError('Could not load requests.') })
      .finally(() => { if (!signal.aborted) setBusy(false) })
    return () => controller.abort()
  }, [open, revision, eventId])

  function reload(text: string) {
    setMessage(text)
    setError('')
    setWarning(undefined)
    setBusy(true)
    setRevision(value => value + 1)
  }

  async function save(path: string, body: object, id?: number, submitted?: HTMLFormElement) {
    setBusy(true)
    setMessage('')
    setError('')
    try {
      await api(path, { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(body) })
      submitted?.reset()
      reload(id ? 'Decision saved.' : 'Request sent.')
    } catch (e) {
      const status = e instanceof ApiError ? e.status : 0
      if (status === 422) setWarning(id)
      else if (status === 409) reload('The request or event has changed. Check its current status.')
      else if (status === 403) {
        setPage(undefined)
        setError('You no longer have permission for this action.')
      } else setError(status === 400 ? 'Check the dates, quantities and required fields.'
        : 'Could not confirm the change. Refresh requests before trying again.')
      if (status !== 409) setBusy(false)
    }
  }

  function create(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const lines = page!.items.filter(item => form.get(String(item.id)))
      .map(item => ({ typeId: item.id, quantity: Number(form.get(String(item.id))) }))
    if (!lines.length) return setError('Enter at least one quantity.')
    if (String(form.get('endDate')) < String(form.get('startDate'))) return setError('Check the end date.')
    void save('/events/' + eventId + '/departments/' + form.get('department') + '/requests', {
      purpose: form.get('purpose'), remarks: form.get('remarks'),
      startDate: form.get('startDate'), endDate: form.get('endDate'), lines,
    }, undefined, event.currentTarget)
  }

  function decide(event: FormEvent<HTMLFormElement>, id: number) {
    event.preventDefault()
    const outcome = (event.nativeEvent as SubmitEvent).submitter?.getAttribute('value')
    if (!outcome) return
    const explanation = String(new FormData(event.currentTarget).get('explanation')).trim()
    const override = warning === id && outcome === 'APPROVED'
    if (!explanation && (outcome === 'REJECTED' || override))
      return setError('Explain the rejection or capacity override.')
    void save('/requests/' + id + '/decision', {outcome, explanation, override}, id)
  }

  return <section className="borrowing" aria-label="Equipment borrowing">
    <h2><button aria-label="Borrowing requests" aria-expanded={open} disabled={busy} onClick={() => {
      setPage(undefined)
      setError('')
      setMessage('')
      setWarning(undefined)
      setOpen(!open)
    }}>Borrowing requests</button></h2>
    {open && <>
      <p role="status">{busy ? 'Updating requests…' : message}</p>
      {error && <p role="alert">{error}</p>}
      {!page ? error ? <button onClick={() => reload('')}>Retry</button> : <p role="status">Loading requests…</p> :
        <fieldset disabled={busy}>
          <button className="refresh" onClick={() => reload('')}>Refresh requests</button>
          {eventId && page.departments.length > 0 && (page.items.some(item => item.usable > 0) ?
            <form onSubmit={create}>
              <h3>Request equipment</h3>
              <label>Department<select name="department">{page.departments.map(d =>
                <option key={d.id} value={d.id}>{d.name}</option>)}</select></label>
              <label>Purpose<input name="purpose" required maxLength={2000}/></label>
              <div className="event-dates">
                <label>Start date<input name="startDate" type="date" required/></label>
                <label>End date<input name="endDate" type="date" required/></label>
              </div>
              <p>Enter quantities for the items you need. Both dates count.</p>
              <div className="event-dates">{page.items.map(item =>
                <label key={item.id}>{item.name} · {item.location} ({item.usable} usable)
                  <input type="number" name={String(item.id)} min={1} max={item.usable} disabled={!item.usable}/>
                </label>)}</div>
              <label>Remarks (optional)<textarea name="remarks" maxLength={2000}/></label>
              <button>Send request</button>
            </form> : <p>No usable equipment available.</p>)}
          {!page.requests.length && <p>No requests yet.</p>}
          {page.requests.map(r => <article key={r.id}>
            <h3>{r.eventName} · {r.department} · #{r.id}</h3>
            <strong>{labels[r.status]}</strong>
            <p>{r.startDate} – {r.endDate} · {r.purpose}</p>
            {r.remarks && <p>{r.remarks}</p>}
            <ul>{r.lines.map(line => <li key={line.typeId}>{line.quantity} × {line.name}</li>)}</ul>
            {r.overCapacity && <p>Approved over capacity</p>}
            {r.explanation && <p>SRC explanation: {r.explanation}</p>}
            {!eventId && r.canDecide && <form onSubmit={event => decide(event,r.id)}>
              {warning === r.id && <p role="alert">This approval would exceed usable capacity.
                Explain how you will cover the shortage or reject the request.</p>}
              <label>Explanation (required for rejection or override)
                <textarea name="explanation" maxLength={2000}/></label>
              <div className="event-actions">
                <button value="APPROVED">{warning === r.id ? 'Approve over capacity' : 'Approve'}</button>
                <button value="REJECTED" className="secondary">Reject</button>
              </div>
            </form>}
          </article>)}
        </fieldset>}
    </>}
  </section>
}
