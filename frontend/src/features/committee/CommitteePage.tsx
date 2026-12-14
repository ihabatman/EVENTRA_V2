import { FormEvent } from 'react'
import type { Department } from './committeeApi'

const commonDepartments = [
  { label: 'Logistic', name: 'Logistics' },
  { label: 'Taskforce', name: 'Taskforce' },
  { label: 'Protocol', name: 'Protocol' },
  { label: 'Welfare', name: 'Welfare' },
  { label: 'Technical', name: 'Technical' },
]

type Props = {
  departments: Department[]
  onApplyTemplate: () => Promise<unknown>
  onAppointLeader?: (departmentId: string, accountId: string) => Promise<unknown> | unknown
  onAssignMember?: (departmentId: string, accountId: string) => Promise<unknown> | unknown
  canManageDepartments?: boolean
  onCreateDepartment?: (name: string) => Promise<unknown> | unknown
  onRemoveDepartment?: (departmentId: string) => Promise<unknown> | unknown
}

export function CommitteePage({ departments, onApplyTemplate, onAppointLeader, onAssignMember, canManageDepartments = false, onCreateDepartment, onRemoveDepartment }: Props) {
  function submitAccount(event: FormEvent<HTMLFormElement>, departmentId: string, handler: ((departmentId: string, accountId: string) => Promise<unknown> | unknown) | undefined) {
    event.preventDefault()
    const form = event.currentTarget
    const accountId = String(new FormData(form).get('accountId'))
    if (handler) void Promise.resolve(handler(departmentId, accountId)).then(() => form.reset())
  }

  function submitDepartment(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const name = String(new FormData(form).get('departmentName')).trim()
    if (name && onCreateDepartment) void Promise.resolve(onCreateDepartment(name)).then(() => form.reset())
  }

  function removeDepartment(department: Department) {
    const confirmed = window.confirm(`Remove ${department.name}? This is allowed only when it has no members or tasks.`)
    if (confirmed && onRemoveDepartment) void onRemoveDepartment(department.publicId)
  }

  return <div className="stack">
    {canManageDepartments && onCreateDepartment && <section className="panel">
      <span className="eyebrow">Program Director controls</span>
      <h2>Manage departments</h2>
      <p className="muted">Add a commonly used department or create one for this event.</p>
      <div className="form-actions">
        {commonDepartments.map(item => {
          const exists = departments.some(department => department.name.toLocaleLowerCase() === item.name.toLocaleLowerCase())
          return <button className="secondary-button" type="button" disabled={exists} key={item.name} onClick={() => void onCreateDepartment(item.name)}>{exists ? `${item.label} added` : `Add ${item.label}`}</button>
        })}
      </div>
      <form className="inline-form" onSubmit={submitDepartment}>
        <label htmlFor="new-department-name">New department name</label>
        <input id="new-department-name" name="departmentName" maxLength={120} required />
        <button className="primary-button fit-button" type="submit">Create department</button>
      </form>
    </section>}

    {!departments.length ? <section className="panel empty-state">
      <h2>No committee structure yet</h2>
      <p>Apply the development default to create an independent structure for this event.</p>
      <button className="primary-button fit-button" onClick={() => void onApplyTemplate()}>Apply default template</button>
    </section> : <div className="card-grid">{departments.map(department => <article className="panel" key={department.publicId}>
      <span className="eyebrow">Department</span>
      <h2>{department.name}</h2>
      <p className="muted">Appointments and accountable tasks remain scoped to this department.</p>
      {canManageDepartments && onRemoveDepartment && <button className="text-button" type="button" onClick={() => removeDepartment(department)}>Remove {department.name}</button>}
      {onAppointLeader && <form className="inline-form" onSubmit={event => submitAccount(event, department.publicId, onAppointLeader)}>
        <label htmlFor={`leader-${department.publicId}`}>Leader account ID for {department.name}</label>
        <input id={`leader-${department.publicId}`} name="accountId" required />
        <button className="secondary-button" type="submit">Appoint {department.name} leader</button>
      </form>}
      {onAssignMember && <form className="inline-form" onSubmit={event => submitAccount(event, department.publicId, onAssignMember)}>
        <label htmlFor={`member-${department.publicId}`}>Member account ID for {department.name}</label>
        <input id={`member-${department.publicId}`} name="accountId" required />
        <button className="secondary-button" type="submit">Assign {department.name} member</button>
      </form>}
    </article>)}</div>}
  </div>
}
