package my.edu.uniklmiit.eventra;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import my.edu.uniklmiit.eventra.EventService.EventInput;

@Repository
class EventRepository {
    private final JdbcClient db;

    EventRepository(JdbcClient db) { this.db = db; }

    boolean eligible(long actor, boolean lock) {
        return db.sql("select can_create from accounts where id=? and active" + (lock ? " for update" : ""))
            .param(actor).query(Boolean.class).optional().orElse(false);
    }

    record Receipt(long eventId, byte[] digest) {}

    Optional<Receipt> receipt(long actor, UUID key) {
        return db.sql("select event_id,digest from proposals where director_id=? and request_key=?")
            .params(actor, key.toString()).query(Receipt.class).optional();
    }

    long insert(long actor, UUID key, EventInput input, byte[] digest, byte[] content) {
        var keys = new GeneratedKeyHolder();
        db.sql("insert into events(name,start_date,end_date,venue,description) values(?,?,?,?,?)")
            .params(input.name(), input.startDate(), input.endDate(), input.venue(), input.description())
            .update(keys);
        long id = keys.getKey().longValue();
        db.sql("insert into appointments(event_id,account_id,role) values(?,?,'DIRECTOR')")
            .params(id, actor).update();
        db.sql("insert into proposals(event_id,director_id,request_key,digest,content) values(?,?,?,?,?)")
            .params(id, actor, key.toString(), digest, content).update();
        return id;
    }

    byte[] proposal(long id) {
        return db.sql("select content from proposals where event_id=?").param(id).query(byte[].class).single();
    }

    boolean archivedForUpdate(long id) {
        return db.sql("select archived from events where id=? for update").param(id).query(Boolean.class).single();
    }

    void edit(long id, EventInput input) {
        db.sql("update events set name=?,start_date=?,end_date=?,venue=?,description=? where id=?")
            .params(input.name(), input.startDate(), input.endDate(), input.venue(), input.description(), id).update();
    }
}
