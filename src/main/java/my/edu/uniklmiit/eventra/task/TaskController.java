package my.edu.uniklmiit.eventra.task;
import java.util.List;import jakarta.validation.Valid;import jakarta.validation.constraints.NotNull;import my.edu.uniklmiit.eventra.security.CurrentUserService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/events/{eventId}/tasks") public class TaskController{
 private final TaskService tasks;private final CurrentUserService users;public TaskController(TaskService t,CurrentUserService u){tasks=t;users=u;}
 @GetMapping List<TaskView> list(@PathVariable String eventId,Authentication a){return tasks.list(eventId,users.require(a));}
 @PostMapping("/departments/{departmentId}") TaskView create(@PathVariable String eventId,@PathVariable String departmentId,@Valid @RequestBody CreateTaskRequest r,Authentication a){return tasks.create(eventId,departmentId,r.toCommand(),users.require(a));}
 @PatchMapping("/{taskId}/status") TaskView status(@PathVariable String eventId,@PathVariable String taskId,@Valid @RequestBody StatusRequest r,Authentication a){return tasks.changeStatus(eventId,taskId,r.status(),users.require(a));}
 @GetMapping("/{taskId}/history") List<TaskHistoryView> history(@PathVariable String eventId,@PathVariable String taskId,Authentication a){return tasks.history(eventId,taskId,users.require(a));}
 public record StatusRequest(@NotNull TaskStatus status){}
}
