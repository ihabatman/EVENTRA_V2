package my.edu.uniklmiit.eventra.proposal;

import java.time.LocalDate;

public record SaveProposalCommand(
    String title,
    String objectives,
    LocalDate startDate,
    LocalDate endDate,
    String venue,
    int attendanceEstimate,
    String scheduleSummary,
    String committeeArrangement,
    String budgetSummary,
    String attachmentName,
    String attachmentReference
) {}
