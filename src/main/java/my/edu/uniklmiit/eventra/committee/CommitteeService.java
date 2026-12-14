package my.edu.uniklmiit.eventra.committee;

import java.util.List;
import java.util.UUID;
import my.edu.uniklmiit.eventra.event.*;
import my.edu.uniklmiit.eventra.identity.*;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import my.edu.uniklmiit.eventra.task.EventTaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommitteeService {
 private final DepartmentRepository departments; private final CommitteeMembershipRepository memberships;
 private final EventRepository events; private final EventAssignmentRepository assignments; private final AccountRepository accounts;
 private final EventTaskRepository tasks;
 public CommitteeService(DepartmentRepository d,CommitteeMembershipRepository m,EventRepository e,EventAssignmentRepository a,AccountRepository ac,EventTaskRepository t){departments=d;memberships=m;events=e;assignments=a;accounts=ac;tasks=t;}

 @Transactional public List<DepartmentView> applyDefaultTemplate(String eventId,CurrentUser user){
  requireDirector(user); var event=requireEvent(eventId,user);
  if(!departments.existsByEventPublicId(eventId)){
   departments.saveAll(List.of(new Department(event,"Programme Management","programme-management"),new Department(event,"Logistics","logistics"),new Department(event,"Protocol","protocol")));
  }
  return departments(eventId,user);
 }
 @Transactional(readOnly=true) public List<DepartmentView> departments(String eventId,CurrentUser user){requireEvent(eventId,user);return departments.findByEventPublicIdOrderByName(eventId).stream().map(DepartmentView::from).toList();}
 @Transactional public DepartmentView createDepartment(String eventId,String requestedName,CurrentUser user){
  requireDirector(user);var event=requireEvent(eventId,user);var name=requestedName==null?"":requestedName.trim();
  if(name.isBlank()||name.length()>120)throw new ApiProblemException(HttpStatus.BAD_REQUEST,"validation_failed","Department name must contain between 1 and 120 characters.");
  if(departments.existsByEventPublicIdAndNameIgnoreCase(eventId,name))throw new ApiProblemException(HttpStatus.CONFLICT,"duplicate_department","A department with this name already exists.");
  return DepartmentView.from(departments.save(new Department(event,name,"custom-"+UUID.randomUUID())));
 }
 @Transactional public void removeDepartment(String eventId,String departmentId,CurrentUser user){
  requireDirector(user);requireEvent(eventId,user);var department=requireDepartment(eventId,departmentId);
  if(memberships.existsByDepartmentId(department.getId())||tasks.existsByDepartmentId(department.getId()))throw new ApiProblemException(HttpStatus.CONFLICT,"department_in_use","Remove the department's members or tasks before removing the department.");
  departments.delete(department);
 }
 @Transactional public CommitteeMemberView appointDepartmentLeader(String eventId,String departmentId,String accountId,CurrentUser user){
  requireDirector(user); var event=requireEvent(eventId,user); var department=requireDepartment(eventId,departmentId); var target=requireAccount(accountId,AccountRole.DEPARTMENT_LEADER); var actor=requireActor(user);
  var member=memberships.findByDepartmentPublicIdAndActiveTrue(departmentId).stream().filter(m->m.getAccount().getPublicId().equals(accountId)&&m.getRole()==AccountRole.DEPARTMENT_LEADER).findFirst().orElseGet(()->memberships.save(new CommitteeMembership(department,target,AccountRole.DEPARTMENT_LEADER,actor)));
  if(!assignments.existsActiveAssignment(eventId,accountId))assignments.save(new EventAssignment(event,target,AccountRole.DEPARTMENT_LEADER));
  return CommitteeMemberView.from(member);
 }
 @Transactional public CommitteeMemberView assignCommitteeMember(String eventId,String departmentId,String accountId,CurrentUser user){
  var event=requireEvent(eventId,user); var department=requireDepartment(eventId,departmentId);
  if(!user.roles().contains(AccountRole.PROGRAM_DIRECTOR)&&!memberships.existsByDepartmentPublicIdAndAccountPublicIdAndRoleAndActiveTrue(departmentId,user.publicId(),AccountRole.DEPARTMENT_LEADER))throw denied("You can assign members only within your own department.");
  var target=requireAccount(accountId,AccountRole.COMMITTEE_MEMBER); var actor=requireActor(user);
  var member=memberships.findByDepartmentPublicIdAndActiveTrue(departmentId).stream().filter(m->m.getAccount().getPublicId().equals(accountId)&&m.getRole()==AccountRole.COMMITTEE_MEMBER).findFirst().orElseGet(()->memberships.save(new CommitteeMembership(department,target,AccountRole.COMMITTEE_MEMBER,actor)));
  if(!assignments.existsActiveAssignment(eventId,accountId))assignments.save(new EventAssignment(event,target,AccountRole.COMMITTEE_MEMBER));
  return CommitteeMemberView.from(member);
 }
 @Transactional(readOnly=true) public List<CommitteeMemberView> members(String eventId,String departmentId,CurrentUser user){requireEvent(eventId,user);requireDepartment(eventId,departmentId);return memberships.findByDepartmentPublicIdAndActiveTrue(departmentId).stream().map(CommitteeMemberView::from).toList();}
 private my.edu.uniklmiit.eventra.event.Event requireEvent(String id,CurrentUser u){return events.findAssignedByPublicId(id,u.publicId()).orElseThrow(()->new ApiProblemException(HttpStatus.NOT_FOUND,"not_found","Event not found or unavailable."));}
 private Department requireDepartment(String e,String d){return departments.findByPublicIdAndEventPublicId(d,e).orElseThrow(()->new ApiProblemException(HttpStatus.NOT_FOUND,"not_found","Department not found or unavailable."));}
 private Account requireActor(CurrentUser u){return accounts.findByPublicId(u.publicId()).orElseThrow();}
 private Account requireAccount(String id,AccountRole role){var a=accounts.findByPublicId(id).orElseThrow(()->new ApiProblemException(HttpStatus.NOT_FOUND,"not_found","Account not found or unavailable."));if(!a.getRoles().contains(role))throw denied("The selected account does not have the required role.");return a;}
 private void requireDirector(CurrentUser u){if(!u.roles().contains(AccountRole.PROGRAM_DIRECTOR))throw denied("Only the Program Director can perform this action.");}
 private ApiProblemException denied(String m){return new ApiProblemException(HttpStatus.FORBIDDEN,"request_rejected",m);}
}
