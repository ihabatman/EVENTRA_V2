package my.edu.uniklmiit.eventra;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.BorrowingService.*;

@Repository
class BorrowingRepository {
    private final JdbcClient db;
    BorrowingRepository(JdbcClient db) { this.db = db; }

    List<Department> led(long actor, long event) {
        return db.sql("""
            select d.id,d.name from departments d join events e on e.id=d.event_id
            join appointments a on a.department_id=d.id join accounts u on u.id=a.account_id
            where e.id=? and not e.archived and a.role='LEADER' and u.active and u.id=? order by d.name
            """).params(event,actor).query(Department.class).list();
    }

    List<Header> visible(long actor, Long event, Long id) {
        return db.sql("""
            select r.id,e.name as event_name,d.name as department,r.purpose,r.remarks,r.start_date,r.end_date,
                r.status,r.explanation,r.over_capacity,
                (u.is_src and r.requester<>u.id and not e.archived and r.status='PENDING') as can_decide
            from borrowing_requests r join events e on e.id=r.event_id join departments d on d.id=r.department_id
            join accounts u on u.id=:actor and u.active
            where (:event is null or e.id=:event) and (:id is null or r.id=:id)
            and (u.is_src or exists (
                select 1 from appointments a where a.account_id=u.id and a.event_id=e.id and
                (a.role in ('DIRECTOR','HICOM') or
                 (a.role='LEADER' and a.department_id=d.id and r.requester=u.id))))
            order by r.id desc
            """).param("actor",actor).param("event",event).param("id",id).query(Header.class).list();
    }

    List<Item> lines(long id) {
        return db.sql("""
            select l.type_id,t.name,l.quantity from borrowing_lines l join equipment_types t on t.id=l.type_id
            where l.request_id=? order by l.type_id
            """).param(id).query(Item.class).list();
    }

    long eventOf(long id) {
        return db.sql("select event_id from borrowing_requests where id=?").param(id).query(Long.class)
            .optional().orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
    }

    boolean lockEvent(long event) {
        return db.sql("select archived from events where id=? for update").param(event).query(Boolean.class)
            .optional().orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
    }

    boolean lockActiveSrc(long actor) {
        return db.sql("select id from accounts where id=? and active and is_src for share")
            .param(actor).query(Long.class).optional().isPresent();
    }

    void insert(long actor, long event, long department, Input input) {
        var key = new GeneratedKeyHolder();
        db.sql("""
            insert into borrowing_requests(event_id,department_id,requester,purpose,remarks,start_date,end_date)
            values(?,?,?,?,?,?,?)
            """).params(event,department,actor,input.purpose().strip(),input.remarks(),input.startDate(),input.endDate())
            .update(key);
        long id = key.getKey().longValue();
        for (var line : input.lines())
            db.sql("insert into borrowing_lines(request_id,type_id,quantity) values(?,?,?)")
                .params(id,line.typeId(),line.quantity()).update();
    }

    record Pending(long requester, String status, LocalDate startDate, LocalDate endDate) {}
    Pending lockRequest(long id) {
        return db.sql("select requester,status,start_date,end_date from borrowing_requests where id=? for update")
            .param(id).query(Pending.class).single();
    }

    record Usage(LocalDate startDate, LocalDate endDate, long quantity) {}
    List<Usage> overlaps(long type, Pending request) {
        return db.sql("""
            select r.start_date,r.end_date,l.quantity from borrowing_lines l join borrowing_requests r on r.id=l.request_id
            where l.type_id=? and r.status='APPROVED' and r.start_date<=? and r.end_date>=?
            """).params(type,request.endDate(),request.startDate()).query(Usage.class).list();
    }

    void finish(long actor, long id, Decision decision, boolean over) {
        db.sql("update borrowing_requests set status=?,decided_by=?,explanation=?,over_capacity=? where id=?")
            .params(decision.outcome(),actor,decision.explanation(),over,id).update();
    }
}
