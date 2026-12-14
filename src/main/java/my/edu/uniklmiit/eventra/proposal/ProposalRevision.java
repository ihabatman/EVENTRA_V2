package my.edu.uniklmiit.eventra.proposal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import my.edu.uniklmiit.eventra.identity.Account;

@Entity
@Table(name = "proposal_revisions")
public class ProposalRevision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36) private String publicId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "proposal_id") private Proposal proposal;
    @Column(name = "revision_number", nullable = false) private int revisionNumber;
    @Column(nullable = false, length = 180) private String title;
    @Column(nullable = false, columnDefinition = "text") private String objectives;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
    @Column(nullable = false, length = 180) private String venue;
    @Column(name = "attendance_estimate", nullable = false) private int attendanceEstimate;
    @Column(name = "schedule_summary", nullable = false, columnDefinition = "text") private String scheduleSummary;
    @Column(name = "committee_arrangement", nullable = false, columnDefinition = "text") private String committeeArrangement;
    @Column(name = "budget_summary", nullable = false, columnDefinition = "text") private String budgetSummary;
    @Column(name = "attachment_name", length = 255) private String attachmentName;
    @Column(name = "attachment_reference", length = 500) private String attachmentReference;
    @Column(name = "content_hash", nullable = false, length = 64) private String contentHash;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "submitted_by") private Account submittedBy;
    @Column(name = "submitted_at", insertable = false, updatable = false) private Instant submittedAt;

    protected ProposalRevision() {}
    public ProposalRevision(Proposal proposal, int number, String hash, Account actor) {
        this.publicId = UUID.randomUUID().toString(); this.proposal = proposal; this.revisionNumber = number;
        this.title = proposal.getTitle(); this.objectives = proposal.getObjectives();
        this.startDate = proposal.getStartDate(); this.endDate = proposal.getEndDate(); this.venue = proposal.getVenue();
        this.attendanceEstimate = proposal.getAttendanceEstimate(); this.scheduleSummary = proposal.getScheduleSummary();
        this.committeeArrangement = proposal.getCommitteeArrangement(); this.budgetSummary = proposal.getBudgetSummary();
        this.attachmentName = proposal.getAttachmentName(); this.attachmentReference = proposal.getAttachmentReference();
        this.contentHash = hash; this.submittedBy = actor;
    }
    public String getPublicId() { return publicId; }
    public int getRevisionNumber() { return revisionNumber; }
    public String getTitle() { return title; }
    public String getObjectives() { return objectives; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getVenue() { return venue; }
    public int getAttendanceEstimate() { return attendanceEstimate; }
    public String getScheduleSummary() { return scheduleSummary; }
    public String getCommitteeArrangement() { return committeeArrangement; }
    public String getBudgetSummary() { return budgetSummary; }
    public String getAttachmentName() { return attachmentName; }
    public String getAttachmentReference() { return attachmentReference; }
    public String getContentHash() { return contentHash; }
    public Instant getSubmittedAt() { return submittedAt; }
}
