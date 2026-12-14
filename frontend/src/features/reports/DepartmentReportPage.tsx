import { FormEvent, useMemo, useState } from 'react'
import type { CreateDepartmentReport } from './reportsApi'

type Department = { publicId: string; name: string }
type EvidenceTask = { publicId: string; departmentId: string; title: string; status: string }

export function DepartmentReportPage({ departments, tasks, onSubmit }: {
  departments: Department[]; tasks: EvidenceTask[]; onSubmit: (input: CreateDepartmentReport) => Promise<unknown> | unknown
}) {
  const [departmentId, setDepartmentId] = useState(departments[0]?.publicId ?? '')
  const [selected, setSelected] = useState<string[]>([])
  const [error, setError] = useState('')
  const [sent, setSent] = useState(false)
  const availableTasks = useMemo(() => tasks.filter(task => task.departmentId === departmentId), [tasks, departmentId])
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); const formElement = event.currentTarget; const form = new FormData(formElement)
    if (selected.length === 0) { setError('Select at least one task as evidence.'); return }
    const input: CreateDepartmentReport = { departmentId, taskIds: selected,
      title: String(form.get('title')), summary: String(form.get('summary')), outcomes: String(form.get('outcomes')),
      challenges: String(form.get('challenges')), recommendations: String(form.get('recommendations')) }
    await onSubmit(input); setError(''); setSent(true); formElement.reset(); setSelected([])
  }
  return <section className="panel form-panel"><span className="eyebrow">Task-backed record</span><h2>Submit department report</h2>
    <p className="muted">Task evidence is saved as a snapshot, so the report remains historically accurate if a task later changes.</p>
    <form className="form-grid" onSubmit={submit}>
      <div><label htmlFor="report-department">Department</label><select id="report-department" value={departmentId} onChange={e => { setDepartmentId(e.target.value); setSelected([]) }}>{departments.map(d => <option key={d.publicId} value={d.publicId}>{d.name}</option>)}</select></div>
      <div><label htmlFor="report-title">Report title</label><input id="report-title" name="title" required maxLength={180}/></div>
      {['Summary', 'Outcomes', 'Challenges', 'Recommendations'].map(label => <div className="full-field" key={label}><label htmlFor={`report-${label.toLowerCase()}`}>{label}</label><textarea id={`report-${label.toLowerCase()}`} name={label.toLowerCase()} required rows={3}/></div>)}
      <fieldset className="full-field evidence-list"><legend>Task evidence</legend>{availableTasks.length === 0 ? <p className="muted">No tasks are available for this department.</p> : availableTasks.map(task => <label key={task.publicId}><input type="checkbox" checked={selected.includes(task.publicId)} onChange={e => setSelected(ids => e.target.checked ? [...ids, task.publicId] : ids.filter(id => id !== task.publicId))}/><span>{task.title} <small>({task.status.replaceAll('_', ' ')})</small></span></label>)}</fieldset>
      {error && <div role="alert" className="form-alert full-field">{error}</div>}{sent && <div role="status" className="success-note full-field">Department report submitted.</div>}
      <button className="primary-button fit-button" type="submit">Submit department report</button>
    </form></section>
}
