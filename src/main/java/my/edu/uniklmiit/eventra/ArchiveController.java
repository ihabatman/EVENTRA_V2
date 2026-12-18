package my.edu.uniklmiit.eventra;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events/{eventId}")
class ArchiveController {
    private final ArchiveService archive;

    ArchiveController(ArchiveService archive) { this.archive = archive; }

    record Confirmation(List<Long> acknowledgedMissing) {}

    @GetMapping("/completion")
    List<ReportRepository.Scope> completion(Principal actor, @PathVariable long eventId) {
        return archive.preview(Long.parseLong(actor.getName()), eventId);
    }

    @PostMapping("/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void complete(Principal actor, @PathVariable long eventId, @RequestBody Confirmation body) {
        archive.complete(Long.parseLong(actor.getName()), eventId, body.acknowledgedMissing());
    }
}
