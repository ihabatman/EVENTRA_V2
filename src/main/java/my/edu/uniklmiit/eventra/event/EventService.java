package my.edu.uniklmiit.eventra.event;

import java.util.List;

import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
    private final EventRepository events;
    private final EventAssignmentRepository assignments;
    private final AccountRepository accounts;

    public EventService(EventRepository events, EventAssignmentRepository assignments, AccountRepository accounts) {
        this.events = events;
        this.assignments = assignments;
        this.accounts = accounts;
    }

    @Transactional
    public EventSummary createDraft(CreateEventCommand command, CurrentUser currentUser) {
        if (!currentUser.roles().contains(AccountRole.PROGRAM_DIRECTOR)) {
            throw new ApiProblemException(HttpStatus.FORBIDDEN, "request_rejected",
                "Only a Program Director can create an event.");
        }
        validate(command);
        var account = accounts.findByEmailIgnoreCase(currentUser.email()).orElseThrow();
        Event event = events.save(new Event(command.title().trim(), command.venue().trim(),
            command.proposedDate(), account));
        assignments.save(new EventAssignment(event, account, AccountRole.PROGRAM_DIRECTOR));
        return EventSummary.from(event);
    }

    @Transactional(readOnly = true)
    public List<EventSummary> findAssigned(CurrentUser currentUser) {
        return events.findAssignedTo(currentUser.publicId()).stream().map(EventSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public EventSummary getAssigned(String eventPublicId, CurrentUser currentUser) {
        return events.findAssignedByPublicId(eventPublicId, currentUser.publicId())
            .map(EventSummary::from)
            .orElseThrow(() -> new ApiProblemException(HttpStatus.NOT_FOUND, "not_found",
                "Event not found or unavailable."));
    }

    private void validate(CreateEventCommand command) {
        if (command == null || command.title() == null || command.title().isBlank()
            || command.title().length() > 150 || command.venue() == null || command.venue().isBlank()
            || command.venue().length() > 150 || command.proposedDate() == null) {
            throw new IllegalArgumentException("Valid title, venue and proposed date are required.");
        }
    }
}
