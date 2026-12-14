package my.edu.uniklmiit.eventra.task;
import java.time.LocalDate; import java.util.*; import jakarta.persistence.*; import my.edu.uniklmiit.eventra.committee.Department; import my.edu.uniklmiit.eventra.event.Event; import my.edu.uniklmiit.eventra.identity.Account;
@Entity @Table(name="event_tasks")
public class EventTask{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="public_id",nullable=false,unique=true,length=36) private String publicId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="event_id") private Event event;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="department_id") private Department department;
 @Column(nullable=false,length=180) private String title; @Column(nullable=false,columnDefinition="text") private String description;
 @Column(name="due_date",nullable=false) private LocalDate dueDate; @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private TaskPriority priority;
 @Enumerated(EnumType.STRING) @Column(name="task_status",nullable=false,length=30) private TaskStatus status;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="accountable_account_id") private Account accountable;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="created_by") private Account createdBy;
 @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="task_collaborators",joinColumns=@JoinColumn(name="task_id")) @Column(name="account_public_id") private Set<String> collaboratorIds=new LinkedHashSet<>();
 protected EventTask(){}
 public EventTask(Event e,Department d,CreateTaskCommand c,Account accountable,Account actor){publicId=UUID.randomUUID().toString();event=e;department=d;title=c.title().trim();description=c.description().trim();dueDate=c.dueDate();priority=c.priority();status=TaskStatus.NOT_STARTED;this.accountable=accountable;createdBy=actor;collaboratorIds.addAll(c.collaboratorIds()==null?List.of():c.collaboratorIds());}
 public Long getId(){return id;} public String getPublicId(){return publicId;} public Department getDepartment(){return department;} public String getTitle(){return title;} public String getDescription(){return description;} public LocalDate getDueDate(){return dueDate;} public TaskPriority getPriority(){return priority;} public TaskStatus getStatus(){return status;} public Account getAccountable(){return accountable;} public Set<String> getCollaboratorIds(){return Set.copyOf(collaboratorIds);} public void changeStatus(TaskStatus s){status=s;}
}
