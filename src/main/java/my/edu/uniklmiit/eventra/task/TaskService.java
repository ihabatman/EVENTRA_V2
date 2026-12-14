package my.edu.uniklmiit.eventra.task;
import java.util.*; import my.edu.uniklmiit.eventra.committee.*; import my.edu.uniklmiit.eventra.event.*; import my.edu.uniklmiit.eventra.identity.*; import my.edu.uniklmiit.eventra.security.CurrentUser; import my.edu.uniklmiit.eventra.shared.api.ApiProblemException; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service public class TaskService{
 private final EventTaskRepository tasks; private final TaskHistoryRepository history; private final EventRepository events; private final DepartmentRepository departments; private final CommitteeMembershipRepository memberships; private final AccountRepository accounts;
 public TaskService(EventTaskRepository t,TaskHistoryRepository h,EventRepository e,DepartmentRepository d,CommitteeMembershipRepository m,AccountRepository a){tasks=t;history=h;events=e;departments=d;memberships=m;accounts=a;}
 @Transactional public TaskView create(String eventId,String departmentId,CreateTaskCommand c,CurrentUser u){
  var event=requireEvent(eventId,u);var department=requireDepartment(eventId,departmentId);requireManager(departmentId,u);validate(c);
  var accountable=accounts.findByPublicId(c.accountableAssigneeId()).orElseThrow(()->notFound("Assignee not found or unavailable."));
  if(!memberships.existsByDepartmentPublicIdAndAccountPublicIdAndActiveTrue(departmentId,accountable.getPublicId()))throw denied("The accountable assignee must belong to this department.");
  for(String collaborator:c.collaboratorIds()==null?List.<String>of():c.collaboratorIds())if(!memberships.existsByDepartmentPublicIdAndAccountPublicIdAndActiveTrue(departmentId,collaborator))throw denied("Every collaborator must belong to this department.");
  var actor=accounts.findByPublicId(u.publicId()).orElseThrow();var task=tasks.save(new EventTask(event,department,c,accountable,actor));history.save(new TaskHistory(task,"CREATED",null,TaskStatus.NOT_STARTED,actor));return TaskView.from(task);
 }
 @Transactional public TaskView changeStatus(String eventId,String taskId,TaskStatus status,CurrentUser u){
  requireEvent(eventId,u);var task=tasks.findByPublicIdAndEventPublicId(taskId,eventId).orElseThrow(()->notFound("Task not found or unavailable."));
  boolean assignee=task.getAccountable().getPublicId().equals(u.publicId());boolean manager=isManager(task.getDepartment().getPublicId(),u);if(!assignee&&!manager)throw denied("Only the accountable assignee or department leader can update this task.");
  var before=task.getStatus();if(before!=status){task.changeStatus(status);history.save(new TaskHistory(task,"STATUS_CHANGED",before,status,accounts.findByPublicId(u.publicId()).orElseThrow()));}return TaskView.from(task);
 }
 @Transactional(readOnly=true) public List<TaskView> list(String eventId,CurrentUser u){requireEvent(eventId,u);return tasks.findByEventPublicIdOrderByDueDateAsc(eventId).stream().map(TaskView::from).toList();}
 @Transactional(readOnly=true) public List<TaskHistoryView> history(String eventId,String taskId,CurrentUser u){requireEvent(eventId,u);var task=tasks.findByPublicIdAndEventPublicId(taskId,eventId).orElseThrow(()->notFound("Task not found or unavailable."));if(!task.getAccountable().getPublicId().equals(u.publicId())&&!isManager(task.getDepartment().getPublicId(),u)&&!u.roles().contains(AccountRole.PROGRAM_DIRECTOR))throw denied("You do not have access to this task history.");return history.findByTaskIdOrderByOccurredAtAsc(task.getId()).stream().map(TaskHistoryView::from).toList();}
 private Event requireEvent(String id,CurrentUser u){return events.findAssignedByPublicId(id,u.publicId()).orElseThrow(()->notFound("Event not found or unavailable."));}
 private Department requireDepartment(String e,String d){return departments.findByPublicIdAndEventPublicId(d,e).orElseThrow(()->notFound("Department not found or unavailable."));}
 private void requireManager(String d,CurrentUser u){if(!isManager(d,u))throw denied("Only the Program Director or assigned Department Leader can manage tasks.");}
 private boolean isManager(String d,CurrentUser u){return u.roles().contains(AccountRole.PROGRAM_DIRECTOR)||memberships.existsByDepartmentPublicIdAndAccountPublicIdAndRoleAndActiveTrue(d,u.publicId(),AccountRole.DEPARTMENT_LEADER);}
 private void validate(CreateTaskCommand c){if(c==null||c.title()==null||c.title().isBlank()||c.title().length()>180||c.description()==null||c.description().isBlank()||c.dueDate()==null||c.priority()==null||c.accountableAssigneeId()==null)throw new IllegalArgumentException("Task content is invalid.");}
 private ApiProblemException denied(String m){return new ApiProblemException(HttpStatus.FORBIDDEN,"request_rejected",m);}private ApiProblemException notFound(String m){return new ApiProblemException(HttpStatus.NOT_FOUND,"not_found",m);}
}
