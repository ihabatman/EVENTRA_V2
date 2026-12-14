package my.edu.uniklmiit.eventra.reporting;

import java.util.List;
import my.edu.uniklmiit.eventra.committee.*;
import my.edu.uniklmiit.eventra.event.*;
import my.edu.uniklmiit.eventra.identity.*;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import my.edu.uniklmiit.eventra.task.EventTaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentReportService {
    private final DepartmentReportRepository reports;
    private final EventRepository events;
    private final DepartmentRepository departments;
    private final CommitteeMembershipRepository memberships;
    private final EventTaskRepository tasks;
    private final AccountRepository accounts;

    public DepartmentReportService(DepartmentReportRepository reports, EventRepository events,
            DepartmentRepository departments, CommitteeMembershipRepository memberships,
            EventTaskRepository tasks, AccountRepository accounts) {
        this.reports = reports; this.events = events; this.departments = departments;
        this.memberships = memberships; this.tasks = tasks; this.accounts = accounts;
    }

    @Transactional
    public DepartmentReportView create(String eventId, String departmentId, CreateReportCommand command, CurrentUser user) {
        var event = requireEvent(eventId, user);
        var department = departments.findByPublicIdAndEventPublicId(departmentId, eventId).orElseThrow(this::notFound);
        requireLeader(departmentId, user);
        validate(command);
        var report = new DepartmentReport(event, department, command, actor(user));
        for (String taskId : command.taskIds()) {
            var task = tasks.findByPublicIdAndEventPublicId(taskId, eventId).orElseThrow(this::notFound);
            if (!task.getDepartment().getPublicId().equals(departmentId)) throw denied("Report evidence must come from the same department.");
            report.addEvidence(task.getPublicId(), task.getTitle(), task.getStatus().name());
        }
        return DepartmentReportView.from(reports.save(report));
    }

    @Transactional(readOnly = true)
    public List<DepartmentReportView> list(String eventId, CurrentUser user) {
        requireEvent(eventId, user);
        return reports.findByEventPublicIdOrderByIdDesc(eventId).stream()
            .filter(r -> user.roles().contains(AccountRole.PROGRAM_DIRECTOR) ||
                memberships.existsByDepartmentPublicIdAndAccountPublicIdAndActiveTrue(r.getDepartment().getPublicId(), user.publicId()))
            .map(DepartmentReportView::from).toList();
    }

    public DepartmentReport requireOwnedReport(String eventId, String reportId, CurrentUser user) {
        requireEvent(eventId, user);
        var report = reports.findByPublicIdAndEventPublicId(reportId, eventId).orElseThrow(this::notFound);
        requireLeader(report.getDepartment().getPublicId(), user);
        return report;
    }

    private void validate(CreateReportCommand c) {
        if (c == null || blank(c.title()) || blank(c.summary()) || blank(c.outcomes()) || blank(c.challenges()) ||
                blank(c.recommendations()) || c.title().length() > 180 || c.taskIds() == null || c.taskIds().isEmpty())
            throw new IllegalArgumentException("A complete report with at least one task evidence item is required.");
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
    private Event requireEvent(String id, CurrentUser u) { return events.findAssignedByPublicId(id, u.publicId()).orElseThrow(this::notFound); }
    private void requireLeader(String departmentId, CurrentUser user) {
        if (!memberships.existsByDepartmentPublicIdAndAccountPublicIdAndRoleAndActiveTrue(
                departmentId, user.publicId(), AccountRole.DEPARTMENT_LEADER)) throw denied("Only the assigned Department Leader can submit this report.");
    }
    private Account actor(CurrentUser u) { return accounts.findByPublicId(u.publicId()).orElseThrow(this::notFound); }
    private ApiProblemException denied(String message) { return new ApiProblemException(HttpStatus.FORBIDDEN, "request_rejected", message); }
    private ApiProblemException notFound() { return new ApiProblemException(HttpStatus.NOT_FOUND, "not_found", "Resource not found or unavailable."); }
}
