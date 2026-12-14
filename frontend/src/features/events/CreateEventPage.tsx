import { useState } from 'react'
import { useForm } from 'react-hook-form'
import type { CreateEventInput } from './eventsApi'

type Props = { onCreate: (input: CreateEventInput) => Promise<unknown>; onCancel: () => void }

export function CreateEventPage({ onCreate, onCancel }: Props) {
  const [serverError, setServerError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<CreateEventInput>()
  const submit = handleSubmit(async (values) => {
    setServerError(null)
    try {
      await onCreate({ title: values.title.trim(), venue: values.venue.trim(), proposedDate: values.proposedDate })
    } catch (error) {
      setServerError(error instanceof Error ? error.message : 'The draft event could not be created.')
    }
  })

  return (
    <section className="panel form-panel" aria-labelledby="create-event-heading">
      <div className="section-heading">
        <div><span className="eyebrow">Planning container</span><h2 id="create-event-heading">Create draft event</h2></div>
        <button className="text-button" type="button" onClick={onCancel}>Cancel</button>
      </div>
      <p className="muted">A draft supports operational planning. It does not indicate proposal approval or event readiness.</p>
      {serverError && <div role="alert" className="form-alert">{serverError}</div>}
      <form className="form-grid" onSubmit={submit} noValidate>
        <div className="full-field">
          <label htmlFor="event-title">Event title</label>
          <input id="event-title" {...register('title', { required: 'Enter an event title.', maxLength: { value: 150, message: 'Use 150 characters or fewer.' } })} />
          {errors.title && <p className="field-error">{errors.title.message}</p>}
        </div>
        <div>
          <label htmlFor="event-venue">Venue</label>
          <input id="event-venue" {...register('venue', { required: 'Enter a venue.', maxLength: { value: 150, message: 'Use 150 characters or fewer.' } })} />
          {errors.venue && <p className="field-error">{errors.venue.message}</p>}
        </div>
        <div>
          <label htmlFor="event-date">Proposed date</label>
          <input id="event-date" type="date" {...register('proposedDate', { required: 'Choose a proposed date.' })} />
          {errors.proposedDate && <p className="field-error">{errors.proposedDate.message}</p>}
        </div>
        <button className="primary-button fit-button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Creating…' : 'Create draft event'}
        </button>
      </form>
    </section>
  )
}
