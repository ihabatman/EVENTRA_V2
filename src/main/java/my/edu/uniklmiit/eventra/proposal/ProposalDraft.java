package my.edu.uniklmiit.eventra.proposal;

import java.time.LocalDate;

public record ProposalDraft(String publicId, String title, String objectives, LocalDate startDate,
    LocalDate endDate, String venue, int attendanceEstimate, String scheduleSummary,
    String committeeArrangement, String budgetSummary, String attachmentName, String attachmentReference) {
    static ProposalDraft from(Proposal proposal) {
        return new ProposalDraft(proposal.getPublicId(), proposal.getTitle(), proposal.getObjectives(),
            proposal.getStartDate(), proposal.getEndDate(), proposal.getVenue(), proposal.getAttendanceEstimate(),
            proposal.getScheduleSummary(), proposal.getCommitteeArrangement(), proposal.getBudgetSummary(),
            proposal.getAttachmentName(), proposal.getAttachmentReference());
    }
}
