package my.edu.uniklmiit.eventra;

import java.security.Principal;
import java.util.List;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class SessionController {
    private final EventAccess access;

    SessionController(EventAccess access) { this.access = access; }

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) { return token; }

    @GetMapping("/events")
    List<EventAccess.AssignedEvent> events(Principal actor) {
        return access.assigned(Long.parseLong(actor.getName()), null);
    }

    @GetMapping("/events/{eventId}")
    EventAccess.AssignedEvent open(Principal actor, @PathVariable long eventId) {
        return access.open(Long.parseLong(actor.getName()), eventId);
    }
}
