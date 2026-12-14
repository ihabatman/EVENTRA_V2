
package my.edu.uniklmiit.eventra.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import my.edu.uniklmiit.eventra.identity.Account;

@Entity
@Table(name = "events")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(nullable = false, length = 150)
    private String venue;
    @Column(name = "proposed_date", nullable = false)
    private LocalDate proposedDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private EventStatus status;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "created_by")
    private Account createdBy;
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    protected Event() {}

    public Event(String title, String venue, LocalDate proposedDate, Account createdBy) {
        this.publicId = UUID.randomUUID().toString();
        this.title = title;
        this.venue = venue;
        this.proposedDate = proposedDate;
        this.status = EventStatus.DRAFT;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public String getTitle() { return title; }
    public String getVenue() { return venue; }
    public LocalDate getProposedDate() { return proposedDate; }
    public EventStatus getStatus() { return status; }
}
