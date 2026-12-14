import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../auth/authContextValue'
import { EventSwitcher } from '../events/EventSwitcher'
import { useEventScope } from '../events/useEventScope'
import { TaskBoard } from '../tasks/TaskBoard'
import { TaskCreationPanel } from '../tasks/TaskCreationPanel'
import * as taskApi from '../tasks/taskApi'
import { CommitteePage } from './CommitteePage'
import * as api from './committeeApi'

export function CommitteeTaskWorkspace({ onScopeChange }: { onScopeChange: (name: string | null) => void }) {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const eventScope = useEventScope(onScopeChange)
  const { selected, eventId } = eventScope
  const departments = useQuery({ queryKey: ['departments', eventId], queryFn: () => api.listDepartments(eventId), enabled: !!eventId })
  const tasks = useQuery({ queryKey: ['tasks', eventId], queryFn: () => taskApi.listTasks(eventId), enabled: !!eventId })
  const template = useMutation({ mutationFn: () => api.applyTemplate(eventId) })
  const status = useMutation({ mutationFn: ({ id, value }: { id: string; value: taskApi.TaskStatus }) => taskApi.changeStatus(eventId, id, value) })
  const leader = useMutation({ mutationFn: ({ departmentId, accountId }: { departmentId: string; accountId: string }) => api.appointLeader(eventId, departmentId, accountId) })
  const member = useMutation({ mutationFn: ({ departmentId, accountId }: { departmentId: string; accountId: string }) => api.assignMember(eventId, departmentId, accountId) })
  const createTask = useMutation({ mutationFn: ({ departmentId, input }: { departmentId: string; input: taskApi.CreateTask }) => taskApi.createTask(eventId, departmentId, input) })
  const addDepartment = useMutation({ mutationFn: (name: string) => api.createDepartment(eventId, name) })
  const removeDepartment = useMutation({ mutationFn: (departmentId: string) => api.removeDepartment(eventId, departmentId) })

  if (eventScope.status === 'loading') return <p role="status">Loading assigned events…</p>
  if (eventScope.status === 'error') return <div role="alert" className="form-alert">Events could not be loaded.</div>
  if (!selected) return <section className="panel"><h1>Committee and tasks</h1><p>An assigned event is required.</p></section>

  const departmentError = addDepartment.error ?? removeDepartment.error
  const reloadDepartments = () => queryClient.invalidateQueries({ queryKey: ['departments', eventId] })

  return <>
    <div className="page-heading"><div><span className="eyebrow">Structure and delivery</span><h1>Committee and tasks</h1></div></div>
    <div className="panel scope-panel"><EventSwitcher events={eventScope.events} selectedId={selected.publicId} onSelect={eventScope.selectEvent} /></div>
    {departments.isPending || tasks.isPending ? <p role="status">Loading committee workspace…</p>
      : departments.isError || tasks.isError ? <div role="alert" className="form-alert">Committee data could not be loaded.</div>
        : <div className="stack">
          {departmentError && <div role="alert" className="form-alert">{departmentError.message}</div>}
          <CommitteePage
            departments={departments.data ?? []}
            onApplyTemplate={async () => { await template.mutateAsync(); await reloadDepartments() }}
            canManageDepartments={user?.roles.includes('PROGRAM_DIRECTOR')}
            onCreateDepartment={async name => { await addDepartment.mutateAsync(name); await reloadDepartments() }}
            onRemoveDepartment={async departmentId => { await removeDepartment.mutateAsync(departmentId); await reloadDepartments() }}
            onAppointLeader={(departmentId, accountId) => leader.mutateAsync({ departmentId, accountId })}
            onAssignMember={(departmentId, accountId) => member.mutateAsync({ departmentId, accountId })}
          />
          {(departments.data ?? []).length > 0 && <TaskCreationPanel departments={departments.data ?? []} onCreate={async (departmentId, input) => { await createTask.mutateAsync({ departmentId, input }); await queryClient.invalidateQueries({ queryKey: ['tasks', eventId] }) }} />}
          <TaskBoard tasks={tasks.data ?? []} onStatusChange={(id, value) => void status.mutateAsync({ id, value }).then(() => queryClient.invalidateQueries({ queryKey: ['tasks', eventId] }))} />
        </div>}
  </>
}
