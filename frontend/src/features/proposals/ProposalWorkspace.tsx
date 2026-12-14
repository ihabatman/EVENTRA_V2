import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { EventSwitcher } from '../events/EventSwitcher'
import { useEventScope } from '../events/useEventScope'
import { ProposalEditor } from './ProposalEditor'
import { RevisionTimeline } from './RevisionTimeline'
import * as proposalApi from './proposalApi'

export function ProposalWorkspace({ onScopeChange }: { onScopeChange: (name: string | null) => void }) {
  const queryClient = useQueryClient()
  const eventScope = useEventScope(onScopeChange)
  const { selected, eventId } = eventScope
  const draft = useQuery({ queryKey: ['proposal', eventId], queryFn: () => proposalApi.getDraft(eventId), enabled: Boolean(eventId) })
  const revisions = useQuery({ queryKey: ['proposal-revisions', eventId], queryFn: () => proposalApi.listRevisions(eventId), enabled: Boolean(eventId) })
  const save = useMutation({ mutationFn: (input: proposalApi.ProposalInput) => proposalApi.saveDraft(eventId, input) })
  const submit = useMutation({ mutationFn: () => proposalApi.submitRevision(eventId) })

  if (eventScope.status === 'loading') return <p role="status">Loading assigned events…</p>
  if (eventScope.status === 'error') return <div role="alert" className="form-alert">Events could not be loaded.</div>
  if (!selected) return <section className="panel"><h1>Proposals</h1><p>An assigned event is required before a proposal can be recorded.</p></section>

  return (
    <>
      <div className="page-heading"><div><span className="eyebrow">Proposal record</span><h1>Proposal and revisions</h1></div></div>
      <p className="page-intro">Maintain the working draft and preserve each formal submission as an immutable revision.</p>
      <div className="panel scope-panel"><EventSwitcher events={eventScope.events} selectedId={selected.publicId} onSelect={eventScope.selectEvent} /></div>
      {draft.isPending || revisions.isPending ? <p role="status">Loading proposal record…</p> : draft.isError || revisions.isError
        ? <div role="alert" className="form-alert">The proposal record could not be loaded.</div>
        : <div className="proposal-layout">
            <ProposalEditor draft={draft.data ?? null} onSave={async (input) => {
              await save.mutateAsync(input)
              await queryClient.invalidateQueries({ queryKey: ['proposal', eventId] })
            }} onSubmit={async () => {
              await submit.mutateAsync()
              await queryClient.invalidateQueries({ queryKey: ['proposal-revisions', eventId] })
            }} />
            <RevisionTimeline revisions={revisions.data ?? []} />
          </div>}
    </>
  )
}
