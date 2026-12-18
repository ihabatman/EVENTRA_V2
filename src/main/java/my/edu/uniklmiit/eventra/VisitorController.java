package my.edu.uniklmiit.eventra;

import java.security.Principal;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.VisitorService.*;

@RestController
@RequestMapping("/api")
class VisitorController {
    private final VisitorService visitors;

    VisitorController(VisitorService visitors) { this.visitors = visitors; }

    @PostMapping("/events/{event}/visitor-window")
    @ResponseStatus(CREATED)
    Window create(Principal user, @PathVariable long event, @RequestBody Input input) {
        return visitors.create(Long.parseLong(user.getName()),event,input);
    }

    @GetMapping("/events/{event}/visitor-totals")
    Totals totals(Principal user, @PathVariable long event) {
        return visitors.totals(Long.parseLong(user.getName()),event);
    }

    record Link(String code) {}

    @PostMapping("/visitor/lookup")
    EventName lookup(@RequestBody Link link) { return visitors.visit(link.code(),false); }

    @PostMapping("/visitor/confirm")
    @ResponseStatus(NO_CONTENT)
    void confirm(@RequestBody Link link) { visitors.visit(link.code(),true); }
}
