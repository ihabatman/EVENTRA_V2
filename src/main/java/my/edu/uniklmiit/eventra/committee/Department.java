package my.edu.uniklmiit.eventra.committee;

import java.util.UUID;
import jakarta.persistence.*;
import my.edu.uniklmiit.eventra.event.Event;

@Entity @Table(name = "event_departments")
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="public_id", nullable=false, unique=true, length=36) private String publicId;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="event_id") private Event event;
    @Column(nullable=false, length=120) private String name;
    @Column(name="template_key", nullable=false, length=80) private String templateKey;
    protected Department() {}
    public Department(Event event, String name, String key) { this.publicId=UUID.randomUUID().toString(); this.event=event; this.name=name; this.templateKey=key; }
    public Long getId(){return id;} public String getPublicId(){return publicId;} public Event getEvent(){return event;} public String getName(){return name;}
}
