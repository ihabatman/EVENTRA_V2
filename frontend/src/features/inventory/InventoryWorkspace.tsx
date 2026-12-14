import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../auth/authContextValue'
import { listDepartments } from '../committee/committeeApi'
import { EventSwitcher } from '../events/EventSwitcher'
import { useEventScope } from '../events/useEventScope'
import { BorrowRequestPage } from './BorrowRequestPage'
import { InventoryCatalogue } from './InventoryCatalogue'
import { InventoryItemForm } from './InventoryItemForm'
import * as api from './inventoryApi'

export function InventoryWorkspace({ onScopeChange }: { onScopeChange: (name: string | null) => void }) {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const eventScope = useEventScope(onScopeChange)
  const { selected, eventId } = eventScope
  const items = useQuery({ queryKey: ['inventory', eventId], queryFn: () => api.listItems(eventId), enabled: Boolean(eventId) })
  const departments = useQuery({ queryKey: ['departments', eventId], queryFn: () => listDepartments(eventId), enabled: Boolean(eventId) })
  const requests = useQuery({ queryKey: ['borrow-requests', eventId], queryFn: () => api.listRequests(eventId), enabled: Boolean(eventId) })
  const submit = useMutation({ mutationFn: (input: api.BorrowRequestInput) => api.submitRequest(eventId, input) })
  const decision = useMutation({ mutationFn: ({ id, value, reason }: { id: string; value: 'APPROVED' | 'REJECTED'; reason: string }) => api.decide(eventId, id, value, reason) })
  const add = useMutation({ mutationFn: api.createItem })

  if (eventScope.status === 'loading') return <p role="status">Loading assigned events…</p>
  if (eventScope.status === 'error') return <div role="alert" className="form-alert">Events could not be loaded.</div>
  if (!selected) return <section className="panel"><h1>Inventory</h1><p>An assigned event is required.</p></section>

  const reloadRequests = () => queryClient.invalidateQueries({ queryKey: ['borrow-requests', eventId] })

  return <>
    <div className="page-heading"><div><span className="eyebrow">Department Leader decision</span><h1>Inventory requests</h1></div></div>
    <div className="panel scope-panel"><EventSwitcher events={eventScope.events} selectedId={selected.publicId} onSelect={eventScope.selectEvent} /></div>
    {items.isPending || departments.isPending || requests.isPending ? <p role="status">Loading inventory…</p>
      : items.isError || departments.isError || requests.isError ? <div role="alert" className="form-alert">Inventory data could not be loaded.</div>
        : <div className="stack">
          {user?.roles.some(role => role === 'PROGRAM_DIRECTOR' || role === 'SYSTEM_ADMIN') && <InventoryItemForm onAdd={async input => {
            await add.mutateAsync(input)
            await queryClient.invalidateQueries({ queryKey: ['inventory', eventId] })
          }} />}
          <InventoryCatalogue items={items.data ?? []} />
          <BorrowRequestPage departments={departments.data ?? []} items={items.data ?? []} onSubmit={async input => {
            await submit.mutateAsync(input)
            await reloadRequests()
          }} />
          <section>
            <h2>Borrowing requests</h2>
            <div className="card-grid">{(requests.data ?? []).map(request => <article className="panel" key={request.publicId}>
              <span className="eyebrow">{request.status}</span>
              <h3>{request.itemName} × {request.quantity}</h3>
              <p>{request.purpose}</p>
              <p className="muted">{request.departmentName} · requested by {request.requesterName}</p>
              {request.status === 'PENDING' && <div className="form-actions">
                <button className="secondary-button" onClick={() => {
                  const reason = window.prompt('Approval reason')
                  if (reason) void decision.mutateAsync({ id: request.publicId, value: 'APPROVED', reason }).then(reloadRequests)
                }}>Approve</button>
                <button className="text-button" onClick={() => {
                  const reason = window.prompt('Rejection reason')
                  if (reason) void decision.mutateAsync({ id: request.publicId, value: 'REJECTED', reason }).then(reloadRequests)
                }}>Reject</button>
              </div>}
            </article>)}</div>
          </section>
        </div>}
  </>
}
