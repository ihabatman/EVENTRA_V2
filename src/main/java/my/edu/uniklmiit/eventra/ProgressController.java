package my.edu.uniklmiit.eventra;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import my.edu.uniklmiit.eventra.ProgressService.*;

@RestController
@RequestMapping("/api/events/{event}/departments/{department}/tasks/{task}")
class ProgressController {
    private final ProgressService service;

    ProgressController(ProgressService service) { this.service = service; }

    @PatchMapping("/progress")
    @ResponseStatus(NO_CONTENT)
    void update(Principal user, @PathVariable long event, @PathVariable long department,
                @PathVariable long task, @RequestBody ProgressInput body) {
        service.update(Long.parseLong(user.getName()),event,department,task,body);
    }

    @PostMapping("/complete")
    @ResponseStatus(NO_CONTENT)
    void complete(Principal user, @PathVariable long event, @PathVariable long department, @PathVariable long task) {
        service.complete(Long.parseLong(user.getName()),event,department,task);
    }

    @GetMapping("/history")
    List<ChangeView> history(Principal user, @PathVariable long event,
                             @PathVariable long department, @PathVariable long task) {
        return service.history(Long.parseLong(user.getName()),event,department,task);
    }
}
