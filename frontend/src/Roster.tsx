import { useEffect, useEffectEvent, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import { TaskForm } from './TaskForm'
import './roster.css'

type Person = { id: number, email: string, role: 'LEADER' | 'MEMBER' }
export type Department = { id: number, name: string, canManage: boolean, people: Person[] }
type Data = { canCreate: boolean, canAppoint: boolean, departments: Department[] }
type Props = { eventId: number, onDenied: () => void }

export function Roster({ eventId, onDenied }: Props) {
  const path = '/events/' + eventId + '/departments'
  const [data, setData] = useState<Data>()
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [confirm, setConfirm] = useState('')
  const [revision, setRevision] = useState(0)

  const denied = useEffectEvent(onDenied)
  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    api<Data>(path, { signal }).then(result => {
      if (!signal.aborted) {
        setData(result)
        setBusy(false)
      }
    }).catch(e => {
      if (signal.aborted) return
      setBusy(false)
      setData(undefined)
      if (e instanceof ApiError && e.status === 403) denied()
      else setError('Could not load departments. Please try again.')
    })
    return () => controller.abort()
  }, [path, revision])

  async function change(suffix: string, success: string, conflict: string, body?: object, form?: HTMLFormElement) {
    setBusy(true)
    setError('')
    setMessage('')
    setConfirm('')
    try {
      await api(path + suffix, body ? {
        method: 'POST', body: JSON.stringify(body), headers: { 'Content-Type': 'application/json' },
      } : { method: 'DELETE' })
      const input = form?.querySelector('input')
      if (input) input.value = ''
      setMessage(success)
    } catch (e) {
      if (e instanceof ApiError && e.status === 403) return onDenied()
      setError(e instanceof ApiError && e.status === 409 ? conflict
        : e instanceof ApiError && e.status === 400 ? body && 'email' in body
          ? 'Check the email for an active UniKL account.' : 'Enter a department name.'
          : 'Could not confirm the change. Check the roster before trying again.')
    }
    setRevision(value => value + 1)
  }

  function add(e: FormEvent<HTMLFormElement>, id?: number) {
    e.preventDefault()
    const form = e.currentTarget
    const values = new FormData(form)
    if (!id) return void change('', 'Department added.', 'This department already exists.',
      { name: values.get('name') }, form)
    const leader = (e.nativeEvent as SubmitEvent).submitter?.getAttribute('value') === 'leader'
    void change('/' + id + (leader ? '/leader' : '/members'), leader ? 'Leader appointed.' : 'Member added.',
      'Check whether this account or leader is already assigned.', { email: values.get('email') }, form)
  }

  function removal(d: Department, member?: Person) {
    const suffix = '/' + d.id + (member ? '/members/' + member.id : '')
    const name = member?.email ?? d.name
    return confirm === suffix ? <div className="roster-row">
      <span>Remove {name}{member && ' from ' + d.name}?</span>
      <button type="button" className="remove" onClick={() => void change(suffix,
        member ? 'Member removed.' : 'Department removed.',
        member ? 'This membership has changed.' : 'Only departments without people or tasks can be removed.')}>
        Confirm removal
      </button>
      <button type="button" onClick={() => setConfirm('')}>Cancel</button>
    </div> : <button type="button" className="remove" aria-label={(member ? 'Remove ' : 'Remove department ') + name}
      onClick={() => setConfirm(suffix)}>Remove{!member && ' department'}</button>
  }

  return <section className="roster" aria-labelledby="departments">
    <h2 id="departments">Departments</h2>
    {error && <p role="alert">{error}</p>}
    <div role="status">{busy ? 'Updating roster…' : message}</div>
    {!data ? error ? <button onClick={() => { setError(''); setRevision(value => value + 1) }}>Retry</button>
      : <p>Loading departments…</p> :
      <fieldset disabled={busy}>
        {data.canCreate && <form className="roster-row" onSubmit={e => add(e)}>
          <label>Department name<input name="name" required maxLength={100} /></label>
          <button>Add department</button>
        </form>}
        {!data.departments.length && <p>No departments assigned yet.</p>}
        {data.departments.map(d => <article key={d.id} aria-labelledby={'department-' + d.id}>
          <div className="roster-row">
            <h3 id={'department-' + d.id}>{d.name}</h3>
            {data.canCreate && !d.people.length && removal(d)}
          </div>
          {!d.people.length && <p>No appointments yet.</p>}
          <ul>{d.people.map(person => <li className="roster-row" key={person.id}>
            <strong>{person.role === 'LEADER' ? 'Leader' : 'Member'}</strong>
            <span>{person.email}</span>
            {d.canManage && person.role === 'MEMBER' && removal(d, person)}
          </li>)}</ul>
          {d.canManage && <form className="roster-row" aria-label={'Appointments for ' + d.name} onSubmit={e => add(e, d.id)}>
            <label>UniKL email<input type="email" name="email" required maxLength={254} autoComplete="off" /></label>
            <button value="member">Add member</button>
            {data.canAppoint && !d.people.some(p => p.role === 'LEADER') &&
              <button className="appoint" value="leader">Appoint leader</button>}
          </form>}
          {d.people.some(person => person.role === 'LEADER') &&
            <TaskForm key={JSON.stringify([d.canManage, d.people])}
              path={path + '/' + d.id + '/tasks'} department={d} onDenied={onDenied} />}
        </article>)}
      </fieldset>}
  </section>
}
