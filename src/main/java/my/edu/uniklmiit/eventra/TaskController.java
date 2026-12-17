package my.edu.uniklmiit.eventra;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.TaskService.*;

@RestController
@RequestMapping("/api/events/{event}/departments/{department}/tasks")
class TaskController {
    private final TaskService service;

    TaskController(TaskService service) { this.service = service; }

    @GetMapping
    List<TaskSummary> list(Principal user, @PathVariable long event, @PathVariable long department) {
        return service.list(Long.parseLong(user.getName()),event,department);
    }

    @GetMapping("/{task}")
    TaskView get(Principal user, @PathVariable long event, @PathVariable long department, @PathVariable long task) {
        return service.get(Long.parseLong(user.getName()),event,department,task);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    long create(Principal user, @PathVariable long event, @PathVariable long department, @RequestBody TaskInput body) {
        return service.create(Long.parseLong(user.getName()),event,department,body);
    }

    @PatchMapping("/{task}")
    @ResponseStatus(NO_CONTENT)
    void change(Principal user, @PathVariable long event, @PathVariable long department,
                @PathVariable long task, @RequestBody TaskInput body) {
        service.change(Long.parseLong(user.getName()),event,department,task,body);
    }
}
