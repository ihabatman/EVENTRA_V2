import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { EventSwitcher } from '../events/EventSwitcher'
import { useEventScope } from '../events/useEventScope'
import { VisitorQrPage } from './VisitorQrPage'
import * as api from './attendanceApi'

export function AttendanceWorkspace({ onScopeChange }: { onScopeChange: (name: string | null) => void }) {
  const queryClient = useQueryClient()
  const eventScope = useEventScope(onScopeChange)
  const { selected, eventId } = eventScope
  const qrs = useQuery({ queryKey: ['visitor-qrs', eventId], queryFn: () => api.listVisitorQrs(eventId), enabled: Boolean(eventId) })
  const create = useMutation({ mutationFn: ({ opens, closes }: { opens: string; closes: string }) => api.createVisitorQr(eventId, opens, closes) })

  if (eventScope.status === 'loading') return <p role="status">Loading assigned events…</p>
  if (eventScope.status === 'error') return <div role="alert" className="form-alert">Events could not be loaded.</div>
  if (!selected) return <section className="panel"><h1>Attendance</h1><p>An assigned event is required.</p></section>

  return <>
    <div className="page-heading"><div><span className="eyebrow">Anonymous attendance signal</span><h1>Visitor QR check-in</h1></div></div>
    <div className="panel scope-panel"><EventSwitcher events={eventScope.events} selectedId={selected.publicId} onSelect={eventScope.selectEvent} /></div>
    {qrs.isPending ? <p role="status">Loading visitor QR records…</p>
      : qrs.isError ? <div role="alert" className="form-alert">Visitor QR records could not be loaded.</div>
        : <VisitorQrPage records={qrs.data ?? []} onCreate={async (opens, closes) => {
          const result = await create.mutateAsync({ opens, closes })
          await queryClient.invalidateQueries({ queryKey: ['visitor-qrs', eventId] })
          return result
        }} />}
  </>
}
