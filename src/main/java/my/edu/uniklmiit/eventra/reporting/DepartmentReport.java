package my.edu.uniklmiit.eventra.reporting;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import my.edu.uniklmiit.eventra.committee.Department;
import my.edu.uniklmiit.eventra.event.Event;
import my.edu.uniklmiit.eventra.identity.Account;

@Entity
@Table(name = "department_reports")
public class DepartmentReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36) private String publicId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "event_id") private Event event;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "department_id") private Department department;
    @Column(nullable = false, length = 180) private String title;
    @Column(nullable = false, columnDefinition = "text") private String summary;
    @Column(nullable = false, columnDefinition = "text") private String outcomes;
    @Column(nullable = false, columnDefinition = "text") private String challenges;
    @Column(nullable = false, columnDefinition = "text") private String recommendations;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by") private Account createdBy;
    @Column(name = "created_at", insertable = false, updatable = false) private Instant createdAt;
    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ReportTaskEvidence> evidence = new ArrayList<>();

    protected DepartmentReport() {}

    public DepartmentReport(Event event, Department department, CreateReportCommand command, Account creator) {
        publicId = UUID.randomUUID().toString();
        this.event = event;
        this.department = department;
        title = command.title().trim();
        summary = command.summary().trim();
        outcomes = command.outcomes().trim();
        challenges = command.challenges().trim();
        recommendations = command.recommendations().trim();
        createdBy = creator;
    }

    public void addEvidence(String taskId, String taskTitle, String taskStatus) {
        evidence.add(new ReportTaskEvidence(this, taskId, taskTitle, taskStatus));
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public Event getEvent() { return event; }
    public Department getDepartment() { return department; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getOutcomes() { return outcomes; }
    public String getChallenges() { return challenges; }
    public String getRecommendations() { return recommendations; }
    public Account getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public List<ReportTaskEvidence> getEvidence() { return List.copyOf(evidence); }
}
