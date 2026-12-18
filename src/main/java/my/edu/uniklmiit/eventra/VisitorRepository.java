package my.edu.uniklmiit.eventra;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.VisitorService.*;

@Repository
class VisitorRepository {
    private final JdbcClient db;
    VisitorRepository(JdbcClient db) { this.db = db; }

    boolean lock(long id) {
        return db.sql("select archived from events where id=? for update").param(id)
            .query(Boolean.class).optional().orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
    }

    void create(long id, Window window) {
        db.sql("insert into visitor_windows(event_id,code,opens_at,closes_at) values(?,?,?,?)")
            .params(id,window.code(),window.start(),window.end()).update();
    }

    Window window(long id) {
        return db.sql("select opens_at,closes_at,code from visitor_windows where event_id=?")
            .param(id).query((r,i) -> new Window(r.getObject(1,LocalDateTime.class),
                r.getObject(2,LocalDateTime.class),r.getString(3))).optional().orElse(null);
    }

    record Target(long id, String name, LocalDateTime opensAt, LocalDateTime closesAt) {}

    Target target(String code, boolean confirm) {
        if (confirm) {
            // Match archive's lock order, then recheck the code with a current read.
            long id = db.sql("select event_id from visitor_windows where code=?").param(code)
                .query(Long.class).optional().orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
            lock(id);
        }
        return db.sql("""
            select e.id,e.name,w.opens_at,w.closes_at from events e
            join visitor_windows w on e.id=w.event_id where w.code=? and not e.archived
            """ + (confirm ? " for update" : "")).param(code).query(Target.class)
            .optional().orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    void recordSubmission(long id, LocalDate day) {
        db.sql("insert into visitor_submissions(event_id,submitted_on) values(?,?)").params(id,day).update();
    }

    List<Daily> daily(long id) {
        return db.sql("""
            select submitted_on as day,count(*) as submissions from visitor_submissions
            where event_id=? group by submitted_on
            union all select submitted_on,submissions from visitor_daily where event_id=? order by day
            """).params(id,id).query(Daily.class).list();
    }

    void compact(long id) {
        db.sql("update visitor_windows set code=null where event_id=?").param(id).update();
        db.sql("""
            insert into visitor_daily(event_id,submitted_on,submissions)
            select event_id,submitted_on,count(*) from visitor_submissions
            where event_id=? group by event_id,submitted_on
            """).param(id).update();
        db.sql("delete from visitor_submissions where event_id=?").param(id).update();
    }
}
