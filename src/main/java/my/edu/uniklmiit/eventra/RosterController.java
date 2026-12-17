package my.edu.uniklmiit.eventra;

import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.RosterService.*;

@RestController
@RequestMapping("/api/events/{event}/departments")
class RosterController {
    private final RosterService service;

    RosterController(RosterService service) { this.service = service; }

    @GetMapping
    Roster list(Principal user, @PathVariable long event) {
        return service.list(Long.parseLong(user.getName()), event);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    void create(Principal user, @PathVariable long event, @RequestBody NewDepartment body) {
        service.create(Long.parseLong(user.getName()), event, body);
    }

    @DeleteMapping("/{department}")
    @ResponseStatus(NO_CONTENT)
    void delete(Principal user, @PathVariable long event, @PathVariable long department) {
        service.delete(Long.parseLong(user.getName()), event, department);
    }

    @PostMapping("/{department}/leader")
    @ResponseStatus(CREATED)
    void leader(Principal user, @PathVariable long event, @PathVariable long department, @RequestBody Candidate body) {
        service.appoint(Long.parseLong(user.getName()), event, department, body, true);
    }

    @PostMapping("/{department}/members")
    @ResponseStatus(CREATED)
    void member(Principal user, @PathVariable long event, @PathVariable long department, @RequestBody Candidate body) {
        service.appoint(Long.parseLong(user.getName()), event, department, body, false);
    }

    @DeleteMapping("/{department}/members/{account}")
    @ResponseStatus(NO_CONTENT)
    void remove(Principal user, @PathVariable long event, @PathVariable long department, @PathVariable long account) {
        service.remove(Long.parseLong(user.getName()), event, department, account);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(CONFLICT)
    void occupied() {}
}
