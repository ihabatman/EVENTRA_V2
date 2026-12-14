package my.edu.uniklmiit.eventra.event;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.identity.AccountRole;

@Entity
@Table(name = "event_assignments")
public class EventAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "event_id")
    private Event event;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "account_id")
    private Account account;
    @Column(name = "assignment_role", nullable = false, length = 40)
    private String assignmentRole;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "assigned_at", insertable = false, updatable = false)
    private Instant assignedAt;

    protected EventAssignment() {}

    public EventAssignment(Event event, Account account, AccountRole role) {
        this.publicId = UUID.randomUUID().toString();
        this.event = event;
        this.account = account;
        this.assignmentRole = role.name();
        this.active = true;
    }
}
