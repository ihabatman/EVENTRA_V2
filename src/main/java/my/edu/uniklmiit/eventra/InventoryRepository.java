package my.edu.uniklmiit.eventra;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import my.edu.uniklmiit.eventra.InventoryService.*;

@Repository
class InventoryRepository {
    private final JdbcClient db;
    InventoryRepository(JdbcClient db) { this.db = db; }

    record Access(boolean manager, boolean assigned) {}

    Access access(long actor) {
        return db.sql("""
            select u.is_src as manager, exists(
                select 1 from appointments a join events e on e.id=a.event_id
                where a.account_id=u.id and not e.archived and a.department_id is not null
                and a.role in ('LEADER','MEMBER')
            ) as assigned from accounts u where u.id=? and u.active
            """).param(actor).query(Access.class).optional().orElse(new Access(false,false));
    }

    boolean lockActiveSrc(long actor) {
        return db.sql("select id from accounts where id=? and active and is_src for share")
            .param(actor).query(Long.class).optional().isPresent();
    }

    List<Item> items() {
        return db.sql("""
            select id,name,category,description,location,total,damaged,total-damaged as usable,code,version
            from equipment_types order by name,id
            """).query(Item.class).list();
    }

    Photo photo(long id) {
        return db.sql("select image,media_type from equipment_types where id=?").param(id)
            .query(Photo.class).optional().orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    int usable(long id) {
        return db.sql("select total-damaged from equipment_types where id=? for update").param(id)
            .query(Integer.class).optional().orElseThrow(() -> new ResponseStatusException(BAD_REQUEST));
    }

    void create(Input input, Photo photo) {
        db.sql("""
            insert into equipment_types(name,category,description,location,total,damaged,image,media_type,code)
            values(?,?,?,?,?,?,?,?,?)
            """).params(input.name(), input.category(), input.description(), input.location(), input.total(),
                input.damaged(), photo.image(), photo.mediaType(), UUID.randomUUID().toString()).update();
    }

    void edit(long id, Input input, Photo photo) {
        int count = db.sql("""
            update equipment_types set name=?,category=?,description=?,location=?,total=?,damaged=?,
              image=coalesce(?,image),media_type=coalesce(?,media_type),version=version+1 where id=? and version=?
            """).params(input.name(), input.category(), input.description(), input.location(), input.total(),
                input.damaged(), photo == null ? null : photo.image(), photo == null ? null : photo.mediaType(),
                id, input.version()).update();
        if (count == 0) {
            boolean exists = db.sql("select id from equipment_types where id=?").param(id)
                .query(Long.class).optional().isPresent();
            throw new ResponseStatusException(exists ? CONFLICT : NOT_FOUND);
        }
    }
}
