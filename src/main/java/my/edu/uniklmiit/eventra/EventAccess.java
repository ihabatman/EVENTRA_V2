package my.edu.uniklmiit.eventra;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventAccess {
    private final JdbcClient db;

    EventAccess(JdbcClient db) { this.db = db; }

    record AssignedEvent(long id, String name, LocalDate startDate, LocalDate endDate, String venue,
                         String description, boolean archived, String role, boolean canCreate, boolean canInventory) {}

    private static final String SCOPE = """
        from appointments a join accounts u on u.id=a.account_id
        where u.active and u.id=:user and a.event_id=:event
        """;

    // Acquire before department/task locks and before the first consistent read.
    void lock(long event) {
        db.sql("select id from events where id=? for update").param(event)
            .query(Long.class).optional().orElseThrow(EventAccess::forbidden);
    }

    public void requireAssigned(long userId, long eventId) {
        if (!db.sql("select exists(select 1 " + SCOPE + ")").param("user", userId)
            .param("event", eventId).query(Boolean.class).single()) throw forbidden();
    }

    public boolean isDirector(long userId, long eventId) {
        return db.sql("select exists(select 1 " + SCOPE + " and a.role='DIRECTOR')")
            .param("user", userId).param("event", eventId).query(Boolean.class).single();
    }

    List<AssignedEvent> assigned(long userId, Long eventId) {
        return db.sql("""
            select e.*, elt(min(a.role+0),'DIRECTOR','HICOM','LEADER','MEMBER') as role, u.can_create,
              (u.is_src or (not e.archived and max(a.department_id is not null and a.role in ('LEADER','MEMBER'))))
                as can_inventory
            from accounts u join appointments a on u.id=a.account_id join events e on e.id=a.event_id
            where u.active and u.id=:user and (:event is null or e.id=:event)
            group by e.id,u.can_create,u.is_src order by e.archived,e.start_date,e.id
            """).param("user", userId).param("event", eventId).query(AssignedEvent.class).list();
    }

    AssignedEvent open(long userId, long eventId) {
        return assigned(userId, eventId).stream().findFirst().orElseThrow(EventAccess::forbidden);
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
