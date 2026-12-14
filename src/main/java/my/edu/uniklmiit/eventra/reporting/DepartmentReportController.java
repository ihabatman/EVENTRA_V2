package my.edu.uniklmiit.eventra.reporting;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import my.edu.uniklmiit.eventra.security.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events/{eventId}/reports")
public class DepartmentReportController {
    private final DepartmentReportService reports;
    private final CurrentUserService users;
    public DepartmentReportController(DepartmentReportService reports, CurrentUserService users) { this.reports = reports; this.users = users; }
    @PostMapping DepartmentReportView create(@PathVariable String eventId, @Valid @RequestBody ReportRequest request, Authentication auth) {
        return reports.create(eventId, request.departmentId(), request.toCommand(), users.require(auth));
    }
    @GetMapping List<DepartmentReportView> list(@PathVariable String eventId, Authentication auth) { return reports.list(eventId, users.require(auth)); }
    public record ReportRequest(@NotBlank String departmentId, @NotBlank @Size(max=180) String title,
        @NotBlank String summary, @NotBlank String outcomes, @NotBlank String challenges,
        @NotBlank String recommendations, @NotEmpty List<@NotBlank String> taskIds) {
        CreateReportCommand toCommand() { return new CreateReportCommand(title, summary, outcomes, challenges, recommendations, taskIds); }
    }
}
