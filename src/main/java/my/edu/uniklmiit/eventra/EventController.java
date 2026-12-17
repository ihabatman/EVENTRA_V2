package my.edu.uniklmiit.eventra;

import java.security.Principal;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import my.edu.uniklmiit.eventra.EventService.*;

@RestController
@RequestMapping("/api/events")
class EventController {
    private final EventService events;

    EventController(EventService events) { this.events = events; }

    @GetMapping("/eligibility")
    Eligibility eligibility(Principal actor) {
        return events.eligibility(Long.parseLong(actor.getName()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Created create(Principal actor, @RequestParam UUID key, @ModelAttribute EventInput input,
                   @RequestParam MultipartFile proposal) {
        return new Created(events.create(Long.parseLong(actor.getName()), key, input, proposal));
    }

    @PatchMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void edit(Principal actor, @PathVariable long eventId, @RequestBody EventInput input) {
        events.edit(Long.parseLong(actor.getName()), eventId, input);
    }

    @GetMapping("/{eventId}/proposal")
    ResponseEntity<byte[]> download(Principal actor, @PathVariable long eventId) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"proposal-" + eventId + ".pdf\"")
            .body(events.proposal(Long.parseLong(actor.getName()), eventId));
    }
}
