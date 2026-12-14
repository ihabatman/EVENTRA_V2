import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import type { ProposalDraft, ProposalInput } from './proposalApi'

type Props = {
  draft: ProposalDraft | null
  onSave: (input: ProposalInput) => Promise<unknown>
  onSubmit: () => Promise<unknown>
}

const empty: ProposalInput = {
  title: '', objectives: '', startDate: '', endDate: '', venue: '', attendanceEstimate: 0,
  scheduleSummary: '', committeeArrangement: '', budgetSummary: '', attachmentName: '', attachmentReference: '',
}

export function ProposalEditor({ draft, onSave, onSubmit }: Props) {
  const [message, setMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const { register, handleSubmit, reset, getValues, formState: { errors, isSubmitting } } = useForm<ProposalInput>({ defaultValues: draft ?? empty })

  useEffect(() => { reset(draft ?? empty) }, [draft, reset])

  const save = handleSubmit(async (values) => {
    setError(null); setMessage(null)
    if (values.endDate < values.startDate) { setError('The end date must not be before the start date.'); return }
    try { await onSave(values); setMessage('Draft saved. This does not indicate review or approval.') }
    catch (caught) { setError(caught instanceof Error ? caught.message : 'The draft could not be saved.') }
  })

  const submitRevision = async () => {
    setError(null); setMessage(null)
    if (!draft) { setError('Save the draft before submitting a revision.'); return }
    if (!window.confirm('Submit an immutable proposal revision? You can still edit the draft for a later revision.')) return
    try { await onSubmit(); setMessage('Proposal revision submitted and preserved in the timeline.') }
    catch (caught) { setError(caught instanceof Error ? caught.message : 'The revision could not be submitted.') }
  }

  const field = (name: keyof ProposalInput, label: string, multiline = false) => (
    <div className="full-field">
      <label htmlFor={`proposal-${name}`}>{label}</label>
      {multiline
        ? <textarea id={`proposal-${name}`} rows={4} {...register(name, { required: `${label} is required.`, maxLength: 5000 })} />
        : <input id={`proposal-${name}`} {...register(name, { required: `${label} is required.` })} />}
      {errors[name] && <p className="field-error">{String(errors[name]?.message)}</p>}
    </div>
  )

  return (
    <section className="panel form-panel" aria-labelledby="proposal-editor-heading">
      <div className="section-heading"><div><span className="eyebrow">Editable working copy</span><h2 id="proposal-editor-heading">Proposal draft</h2></div></div>
      <p className="muted">Submitted revisions are preserved. Review decisions remain disabled until the authority is confirmed.</p>
      {error && <div className="form-alert" role="alert">{error}</div>}
      {message && <p className="success-note" role="status">{message}</p>}
      <form className="form-grid" onSubmit={save} noValidate>
        <div className="full-field">
          <label htmlFor="proposal-title">Proposal title</label>
          <input id="proposal-title" {...register('title', { required: 'Enter a proposal title.', maxLength: 180 })} />
          {errors.title && <p className="field-error">{errors.title.message}</p>}
        </div>
        <div className="full-field">
          <label htmlFor="proposal-objectives">Objectives</label>
          <textarea id="proposal-objectives" rows={4} {...register('objectives', { required: 'Describe the objectives.', maxLength: 5000 })} />
          {errors.objectives && <p className="field-error">{errors.objectives.message}</p>}
        </div>
        <div><label htmlFor="proposal-start">Start date</label><input id="proposal-start" type="date" {...register('startDate', { required: 'Choose a start date.' })} />{errors.startDate && <p className="field-error">{errors.startDate.message}</p>}</div>
        <div><label htmlFor="proposal-end">End date</label><input id="proposal-end" type="date" {...register('endDate', { required: 'Choose an end date.' })} />{errors.endDate && <p className="field-error">{errors.endDate.message}</p>}</div>
        <div><label htmlFor="proposal-venue">Venue</label><input id="proposal-venue" {...register('venue', { required: 'Enter a venue.', maxLength: 180 })} />{errors.venue && <p className="field-error">{errors.venue.message}</p>}</div>
        <div><label htmlFor="proposal-attendance">Attendance estimate</label><input id="proposal-attendance" type="number" min="1" {...register('attendanceEstimate', { valueAsNumber: true, min: { value: 1, message: 'Enter at least 1.' } })} />{errors.attendanceEstimate && <p className="field-error">{errors.attendanceEstimate.message}</p>}</div>
        {field('scheduleSummary', 'Schedule summary', true)}
        {field('committeeArrangement', 'Committee arrangement', true)}
        {field('budgetSummary', 'Budget summary', true)}
        <div><label htmlFor="attachment-name">Attachment name (metadata only)</label><input id="attachment-name" {...register('attachmentName', { maxLength: 255 })} /></div>
        <div><label htmlFor="attachment-reference">Controlled reference</label><input id="attachment-reference" {...register('attachmentReference', { maxLength: 500 })} /></div>
        <div className="form-actions full-field">
          <button className="primary-button fit-button" type="submit" disabled={isSubmitting}>Save draft</button>
          <button className="secondary-button" type="button" onClick={() => void submitRevision()} disabled={!draft || !getValues('title')}>Submit revision</button>
        </div>
      </form>
    </section>
  )
}
