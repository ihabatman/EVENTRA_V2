package my.edu.uniklmiit.eventra.reporting;

import java.time.Instant;
import java.util.List;

public record DepartmentReportView(String publicId, String eventId, String departmentId, String departmentName,
                                   String title, String summary, String outcomes, String challenges,
                                   String recommendations, String createdByName, Instant createdAt,
                                   List<TaskEvidenceView> taskEvidence) {
    static DepartmentReportView from(DepartmentReport report) {
        return new DepartmentReportView(report.getPublicId(), report.getEvent().getPublicId(),
            report.getDepartment().getPublicId(), report.getDepartment().getName(), report.getTitle(),
            report.getSummary(), report.getOutcomes(), report.getChallenges(), report.getRecommendations(),
            report.getCreatedBy().getDisplayName(), report.getCreatedAt(),
            report.getEvidence().stream().map(TaskEvidenceView::from).toList());
    }
}
