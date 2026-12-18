package my.edu.uniklmiit.eventra;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import my.edu.uniklmiit.eventra.BorrowingService.*;

@RestController
@RequestMapping("/api")
class BorrowingController {
    private final BorrowingService borrowing;
    BorrowingController(BorrowingService borrowing) { this.borrowing = borrowing; }

    @GetMapping("/requests")
    Page list(Principal user, @RequestParam(required=false) Long eventId) {
        return borrowing.list(Long.parseLong(user.getName()),eventId);
    }

    @GetMapping("/requests/{id}")
    View detail(Principal user, @PathVariable long id) {
        return borrowing.detail(Long.parseLong(user.getName()),id);
    }

    @PostMapping("/events/{event}/departments/{department}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    void create(Principal user, @PathVariable long event, @PathVariable long department, @RequestBody Input input) {
        borrowing.create(Long.parseLong(user.getName()),event,department,input);
    }

    @PostMapping("/requests/{id}/decision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void decide(Principal user, @PathVariable long id, @RequestBody Decision input) {
        borrowing.decide(Long.parseLong(user.getName()),id,input);
    }
}
