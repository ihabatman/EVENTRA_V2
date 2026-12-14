import type { ProposalRevision } from './proposalApi'

export function RevisionTimeline({ revisions }: { revisions: ProposalRevision[] }) {
  return (
    <section className="timeline" aria-labelledby="revision-heading">
      <div className="section-heading"><div><span className="eyebrow">Immutable history</span><h2 id="revision-heading">Submitted revisions</h2></div></div>
      {revisions.length === 0 ? <p className="muted">No revisions have been submitted.</p> : revisions.map((revision) => (
        <article className="panel revision-card" key={revision.publicId}>
          <div><h3>Revision {revision.revisionNumber}</h3><time dateTime={revision.submittedAt}>{new Date(revision.submittedAt).toLocaleString()}</time></div>
          <strong>{revision.title}</strong>
          <p>{revision.objectives}</p>
          <dl><div><dt>Dates</dt><dd>{revision.startDate} to {revision.endDate}</dd></div><div><dt>Venue</dt><dd>{revision.venue}</dd></div><div><dt>Estimate</dt><dd>{revision.attendanceEstimate}</dd></div></dl>
        </article>
      ))}
    </section>
  )
}
