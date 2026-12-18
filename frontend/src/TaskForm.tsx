import { useEffect, useRef, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import type { Department } from './Roster'
import { TaskDetail } from './TaskDetail'
import './tasks.css'

type Summary = { id: number, title: string, deadline: string, priority: string }
export type Task = Summary & { version: number, description: string, pic: number, supporters: number[], checklist: string[],
  status: string, checked: number[], canUpdate: boolean, isPic: boolean }
type Props = { path: string, department: Department, onDenied: () => void }

export function TaskForm({ path, department, onDenied }: Props) {
  const [expanded, setExpanded] = useState(false)
  const [list, setList] = useState<Summary[]>()
  const [task, setTask] = useState<Task>()
  const [editing, setEditing] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const request = useRef<AbortController | null>(null)
  useEffect(() => () => request.current?.abort(), [])
  const leader = department.people.find(p => p.role === 'LEADER')
  const members = department.people.filter(p => p.role === 'MEMBER')
  const staleRoster = task && (task.pic !== leader?.id || task.supporters.some(id => !members.some(m => m.id === id)))
  const name = (id: number) => department.people.find(p => p.id === id)?.email ?? '#' + id

  async function load(id?: number, success = '') {
    const controller = new AbortController()
    request.current = controller
    const { signal } = controller
    setError('')
    setMessage(success)
    setTask(undefined)
    setEditing(false)
    setBusy(true)
    try {
      if (id) {
        const detail = await api<Task>(path + '/' + id, { signal })
        if (!signal.aborted) setTask(detail)
      } else {
        setList(undefined)
        const rows = await api<Summary[]>(path, { signal })
        if (!signal.aborted) setList(rows)
      }
    } catch (e) {
      if (signal.aborted) return
      if (e instanceof ApiError && e.status === 403) return onDenied()
      setError('Could not load tasks. Please try again.')
    } finally {
      if (!signal.aborted) setBusy(false)
    }
  }

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const values = new FormData(event.currentTarget)
    const body = {
      version: task?.version,
      title: task?.title ?? values.get('title'),
      description: task?.description ?? values.get('description'),
      deadline: values.get('deadline'), priority: values.get('priority'),
      pics: [task?.pic ?? Number(values.get('pic'))],
      supporters: values.getAll('supporter').map(Number),
      checklist: task?.checklist ?? String(values.get('items')).split('\n').map(line => line.trim()).filter(Boolean),
    }
    const controller = new AbortController()
    request.current = controller
    setBusy(true)
    setError('')
    try {
      await api(task ? path + '/' + task.id : path, {
        method: task ? 'PATCH' : 'POST', signal: controller.signal,
        headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
      })
      if (!controller.signal.aborted) await load(undefined, task ? 'Task updated.' : 'Task created.')
    } catch (e) {
      if (controller.signal.aborted) return
      setBusy(false)
      if (e instanceof ApiError && e.status === 403) return onDenied()
      if (e instanceof ApiError && e.status === 409)
        return setError('This task changed. Reload the page and review the latest assignments before editing again.')
      setError(e instanceof ApiError && e.status === 400
        ? 'Check the task details, appointments and checklist. Each item can have up to 255 characters.'
        : 'Could not confirm the save. Check the task list before retrying.')
    }
  }

  function edit() {
    setMessage('')
    setError('')
    setEditing(true)
  }

  return <fieldset className="tasks" disabled={busy}>
    <button className="appoint" aria-expanded={expanded} aria-label={(expanded ? 'Hide tasks for ' : 'Tasks for ') + department.name}
      onClick={() => { setExpanded(!expanded); if (!expanded) void load() }}>
      {expanded ? 'Hide tasks' : 'Tasks'}
    </button>
    {expanded && <>
      <div role="status">{busy ? editing ? 'Saving task...' : 'Loading tasks...' : message}</div>
      {!editing && !task && list && <>
        {!list.length && <p>No tasks to show.</p>}
        {list.map(row => <button key={row.id} className="task-row" onClick={() => void load(row.id)}>
          <b>{row.title}</b><span>{row.priority} priority</span><time dateTime={row.deadline}>Due {row.deadline}</time>
        </button>)}
        {department.canManage && <button onClick={edit}>New task</button>}
      </>}
      {task && !editing && <>
        <h4>{task.title}</h4>
        <p>{task.description}</p>
        <p>{task.priority} priority &middot; Due {task.deadline}</p>
        <p>Person in charge (PIC) &middot; {name(task.pic)}</p>
        <p>Supporters &middot; {task.supporters.map(name).join(', ') || 'None'}</p>
        <TaskDetail task={task} setTask={setTask} path={path + '/' + task.id} onDenied={onDenied} />
        <div className="roster-row">
          {department.canManage && (staleRoster
            ? <p role="alert">The roster has changed. Refresh the page before editing this task.</p>
            : <button onClick={edit}>Edit task</button>)}
          <button className="appoint" onClick={() => void load()}>Back to tasks</button>
        </div>
      </>}
      {editing && <form onSubmit={save}>
        <h4>{task ? 'Edit ' + task.title : 'New task'}</h4>
        {!task && <>
          <label>Task title<input name="title" required maxLength={160} /></label>
          <label>Description<textarea name="description" required maxLength={10000} /></label>
          <label>Person in charge (PIC)
            <select name="pic" required defaultValue="">
              <option value="">Choose a leader</option>
              {leader && <option value={leader.id}>{leader.email}</option>}
            </select>
          </label>
        </>}
        <div className="event-dates">
          <label>Deadline<input type="date" name="deadline" required min="1000-01-01" max="9999-12-31" defaultValue={task?.deadline} /></label>
          <label>Priority<select name="priority" defaultValue={task?.priority ?? 'Medium'}>
            {['Low', 'Medium', 'High'].map(p => <option key={p}>{p}</option>)}
          </select></label>
        </div>
        {members.length > 0 && <fieldset>
          <legend>Supporters (optional)</legend>
          {members.map(person => <label className="supporter" key={person.id}>
            <input name="supporter" type="checkbox" value={person.id} defaultChecked={task?.supporters.includes(person.id)} />
            {person.email}
          </label>)}
        </fieldset>}
        {!task && <label>Checklist (optional, one item per line)<textarea name="items" rows={3} /></label>}
        <div className="roster-row">
          <button>{task ? 'Save task' : 'Create task'}</button>
          <button className="appoint" type="button" onClick={() => { setEditing(false); setError('') }}>Cancel</button>
        </div>
      </form>}
      {error && <p role="alert">{error}</p>}
      {error && !editing && <button onClick={() => void load()}>Reload tasks</button>}
    </>}
  </fieldset>
}
