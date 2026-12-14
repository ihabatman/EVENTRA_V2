package my.edu.uniklmiit.eventra.reporting;

import jakarta.persistence.*;

@Entity
@Table(name = "report_task_evidence")
public class ReportTaskEvidence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "report_id") private DepartmentReport report;
    @Column(name = "task_public_id", nullable = false, length = 36) private String taskPublicId;
    @Column(name = "task_title", nullable = false, length = 180) private String taskTitle;
    @Column(name = "task_status", nullable = false, length = 30) private String taskStatus;

    protected ReportTaskEvidence() {}
    ReportTaskEvidence(DepartmentReport report, String taskPublicId, String taskTitle, String taskStatus) {
        this.report = report;
        this.taskPublicId = taskPublicId;
        this.taskTitle = taskTitle;
        this.taskStatus = taskStatus;
    }
    public String getTaskPublicId() { return taskPublicId; }
    public String getTaskTitle() { return taskTitle; }
    public String getTaskStatus() { return taskStatus; }
}
