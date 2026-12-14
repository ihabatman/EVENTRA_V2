package my.edu.uniklmiit.eventra.proposal;

import java.time.Instant;
import java.time.LocalDate;

public record ProposalRevisionView(String publicId, int revisionNumber, String title, String objectives,
    LocalDate startDate, LocalDate endDate, String venue, int attendanceEstimate, String scheduleSummary,
    String committeeArrangement, String budgetSummary, String attachmentName, String attachmentReference,
    Instant submittedAt) {
    static ProposalRevisionView from(ProposalRevision revision) {
        return new ProposalRevisionView(revision.getPublicId(), revision.getRevisionNumber(), revision.getTitle(),
            revision.getObjectives(), revision.getStartDate(), revision.getEndDate(), revision.getVenue(),
            revision.getAttendanceEstimate(), revision.getScheduleSummary(), revision.getCommitteeArrangement(),
            revision.getBudgetSummary(), revision.getAttachmentName(), revision.getAttachmentReference(),
            revision.getSubmittedAt());
    }
}
