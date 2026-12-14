package my.edu.uniklmiit.eventra.committee;
import java.util.List; import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size; import my.edu.uniklmiit.eventra.security.CurrentUserService; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/events/{eventId}/departments")
public class CommitteeController{
 private final CommitteeService committees;private final CurrentUserService users;public CommitteeController(CommitteeService c,CurrentUserService u){committees=c;users=u;}
 @GetMapping List<DepartmentView> departments(@PathVariable String eventId,Authentication a){return committees.departments(eventId,users.require(a));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) DepartmentView create(@PathVariable String eventId,@Valid @RequestBody DepartmentRequest r,Authentication a){return committees.createDepartment(eventId,r.name(),users.require(a));}
 @DeleteMapping("/{departmentId}") @ResponseStatus(HttpStatus.NO_CONTENT) void remove(@PathVariable String eventId,@PathVariable String departmentId,Authentication a){committees.removeDepartment(eventId,departmentId,users.require(a));}
 @PostMapping("/default-template") List<DepartmentView> template(@PathVariable String eventId,Authentication a){return committees.applyDefaultTemplate(eventId,users.require(a));}
 @GetMapping("/{departmentId}/members") List<CommitteeMemberView> members(@PathVariable String eventId,@PathVariable String departmentId,Authentication a){return committees.members(eventId,departmentId,users.require(a));}
 @PostMapping("/{departmentId}/leaders") CommitteeMemberView leader(@PathVariable String eventId,@PathVariable String departmentId,@Valid @RequestBody AccountRequest r,Authentication a){return committees.appointDepartmentLeader(eventId,departmentId,r.accountId(),users.require(a));}
 @PostMapping("/{departmentId}/members") CommitteeMemberView member(@PathVariable String eventId,@PathVariable String departmentId,@Valid @RequestBody AccountRequest r,Authentication a){return committees.assignCommitteeMember(eventId,departmentId,r.accountId(),users.require(a));}
 public record AccountRequest(@NotBlank String accountId){}
 public record DepartmentRequest(@NotBlank @Size(max=120) String name){}
}
