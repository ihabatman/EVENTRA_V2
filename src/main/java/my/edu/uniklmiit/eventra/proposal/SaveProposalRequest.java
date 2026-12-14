package my.edu.uniklmiit.eventra.proposal;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveProposalRequest(
    @NotBlank @Size(max = 180) String title,
    @NotBlank @Size(max = 5000) String objectives,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate,
    @NotBlank @Size(max = 180) String venue,
    @Min(1) int attendanceEstimate,
    @NotBlank @Size(max = 5000) String scheduleSummary,
    @NotBlank @Size(max = 5000) String committeeArrangement,
    @NotBlank @Size(max = 5000) String budgetSummary,
    @Size(max = 255) String attachmentName,
    @Size(max = 500) String attachmentReference
) {
    SaveProposalCommand toCommand() {
        return new SaveProposalCommand(title, objectives, startDate, endDate, venue, attendanceEstimate,
            scheduleSummary, committeeArrangement, budgetSummary, attachmentName, attachmentReference);
    }
}
