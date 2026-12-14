package my.edu.uniklmiit.eventra.reporting;

public record TaskEvidenceView(String taskId, String taskTitle, String taskStatus) {
    static TaskEvidenceView from(ReportTaskEvidence evidence) {
        return new TaskEvidenceView(evidence.getTaskPublicId(), evidence.getTaskTitle(), evidence.getTaskStatus());
    }
}
