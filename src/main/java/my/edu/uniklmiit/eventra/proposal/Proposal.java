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
import my.edu.uniklmiit.eventra.event.Event;
import my.edu.uniklmiit.eventra.identity.Account;

@Entity
@Table(name = "proposals")
public class Proposal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "event_id", unique = true)
    private Event event;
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
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "updated_by") private Account updatedBy;
    @Column(name = "updated_at", insertable = false, updatable = false) private Instant updatedAt;

    protected Proposal() {}

    public Proposal(Event event, SaveProposalCommand command, Account actor) {
        this.publicId = UUID.randomUUID().toString();
        this.event = event;
        update(command, actor);
    }

    public void update(SaveProposalCommand command, Account actor) {
        this.title = command.title().trim();
        this.objectives = command.objectives().trim();
        this.startDate = command.startDate();
        this.endDate = command.endDate();
        this.venue = command.venue().trim();
        this.attendanceEstimate = command.attendanceEstimate();
        this.scheduleSummary = command.scheduleSummary().trim();
        this.committeeArrangement = command.committeeArrangement().trim();
        this.budgetSummary = command.budgetSummary().trim();
        this.attachmentName = trimToNull(command.attachmentName());
        this.attachmentReference = trimToNull(command.attachmentReference());
        this.updatedBy = actor;
    }

    private String trimToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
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
}
