package my.edu.uniklmiit.eventra.event;

import java.util.List;

import jakarta.validation.Valid;
import my.edu.uniklmiit.eventra.security.CurrentUserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private final EventService events;
    private final CurrentUserService currentUsers;

    public EventController(EventService events, CurrentUserService currentUsers) {
        this.events = events;
        this.currentUsers = currentUsers;
    }

    @GetMapping
    List<EventSummary> assigned(Authentication authentication) {
        return events.findAssigned(currentUsers.require(authentication));
    }

    @GetMapping("/{eventId}")
    EventSummary assignedEvent(@PathVariable String eventId, Authentication authentication) {
        return events.getAssigned(eventId, currentUsers.require(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EventSummary create(@Valid @RequestBody CreateEventRequest request, Authentication authentication) {
        return events.createDraft(request.toCommand(), currentUsers.require(authentication));
    }
}
