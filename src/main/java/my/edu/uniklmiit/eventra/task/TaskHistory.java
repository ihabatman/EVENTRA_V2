package my.edu.uniklmiit.eventra.task;
import java.time.Instant; import java.util.UUID; import jakarta.persistence.*; import my.edu.uniklmiit.eventra.identity.Account;
@Entity @Table(name="task_history") public class TaskHistory{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="public_id",nullable=false,unique=true,length=36) private String publicId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="task_id") private EventTask task; @Column(name="action_type",nullable=false,length=40) private String actionType;
 @Enumerated(EnumType.STRING) @Column(name="from_status",length=30) private TaskStatus fromStatus; @Enumerated(EnumType.STRING) @Column(name="to_status",nullable=false,length=30) private TaskStatus toStatus;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_account_id") private Account actor; @Column(name="occurred_at",insertable=false,updatable=false) private Instant occurredAt;
 protected TaskHistory(){} public TaskHistory(EventTask t,String action,TaskStatus from,TaskStatus to,Account a){publicId=UUID.randomUUID().toString();task=t;actionType=action;fromStatus=from;toStatus=to;actor=a;}
 public String getPublicId(){return publicId;} public String getActionType(){return actionType;} public TaskStatus getFromStatus(){return fromStatus;} public TaskStatus getToStatus(){return toStatus;} public Instant getOccurredAt(){return occurredAt;}
}
