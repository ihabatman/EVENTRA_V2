package my.edu.uniklmiit.eventra.committee;
import java.util.UUID; import jakarta.persistence.*; import my.edu.uniklmiit.eventra.identity.*;
@Entity @Table(name="committee_memberships")
public class CommitteeMembership {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="public_id",nullable=false,unique=true,length=36) private String publicId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="department_id") private Department department;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="account_id") private Account account;
 @Enumerated(EnumType.STRING) @Column(name="membership_role",nullable=false,length=40) private AccountRole role;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="appointed_by") private Account appointedBy;
 @Column(nullable=false) private boolean active;
 protected CommitteeMembership(){}
 public CommitteeMembership(Department d,Account a,AccountRole r,Account actor){publicId=UUID.randomUUID().toString();department=d;account=a;role=r;appointedBy=actor;active=true;}
 public Account getAccount(){return account;} public AccountRole getRole(){return role;}
}
