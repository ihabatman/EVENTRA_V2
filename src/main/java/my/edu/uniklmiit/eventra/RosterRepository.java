package my.edu.uniklmiit.eventra;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import my.edu.uniklmiit.eventra.RosterService.Person;

@Repository
class RosterRepository {
    private final JdbcClient db;

    private final EventAccess access;

    RosterRepository(JdbcClient db, EventAccess access) {
        this.db = db;
        this.access = access;
    }

    record Department(long id, String name, boolean localLeader) {}

    List<Department> visible(long actor, long event, boolean committee) {
        return db.sql("""
            select d.id,d.name,coalesce(a.role='LEADER',false) as local_leader
            from departments d left join appointments a on a.department_id=d.id and a.account_id=?
            where d.event_id=? and (? or a.account_id is not null) order by d.name
            """).params(actor, event, committee).query(Department.class).list();
    }

    List<Person> people(long department) {
        return db.sql("""
            select u.id,u.email,a.role from appointments a join accounts u on u.id=a.account_id
            where a.department_id=? order by a.role, u.email
            """).param(department).query(Person.class).list();
    }

    boolean lock(long event, long department) {
        access.lock(event);
        return db.sql("select id from departments where event_id=? and id=? for update")
            .params(event, department).query(Long.class).optional().isPresent();
    }

    boolean leads(long event, long department, long account) {
        return db.sql("""
            select a.account_id from appointments a join accounts u on a.account_id=u.id
            where a.event_id=? and a.department_id=? and a.account_id=? and a.role='LEADER' and u.active
            for share
            """).params(event, department, account).query(Long.class).optional().isPresent();
    }

    Optional<Long> active(Long id, String email) {
        return db.sql("select id from accounts where active and (id=:id or email=:email) for share")
            .param("id", id).param("email", email).query(Long.class).optional();
    }

    void create(long event, String name) {
        db.sql("insert into departments(event_id,name) values(?,?)").params(event,name).update();
    }

    void delete(long event, long department) {
        db.sql("delete from departments where event_id=? and id=?").params(event,department).update();
    }

    void appoint(long event, long department, long account, String role) {
        db.sql("insert into appointments(event_id,department_id,account_id,role) values(?,?,?,?)")
            .params(event, department, account, role).update();
    }

    boolean remove(long event, long department, long account) {
        return db.sql("""
            delete from appointments where event_id=? and department_id=? and account_id=? and role='MEMBER'
            """).params(event, department, account).update() == 1;
    }
}
