package my.edu.uniklmiit.eventra;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import my.edu.uniklmiit.eventra.ReportService.*;

@Repository
class ReportRepository {
    private final JdbcClient db;
    private final ObjectMapper json;

    ReportRepository(JdbcClient db, ObjectMapper json) { this.db = db; this.json = json; }

    boolean lock(long event) {
        return db.sql("select id from events where id=? for update").param(event).query(Long.class).optional().isPresent();
    }

    record Scope(long id, String name) {}

    List<Scope> writable(long actor, long event) {
        return db.sql("""
            select a.scope_id as id, coalesce(d.name,'Overall') as name
            from appointments a left join departments d on d.id=a.department_id
            where a.event_id=? and a.account_id=? and a.role in ('DIRECTOR','LEADER')
            order by a.scope_id
            """).params(event,actor).query(Scope.class).list();
    }

    List<Scope> missing(long event) {
        return db.sql("""
            select s.id,s.name from (select 0 as id,'Overall' as name
              union all select id,name from departments where event_id=?) s
            left join reports r on r.event_id=? and r.scope_id=s.id
            where r.id is null order by s.id
            """).params(event,event).query(Scope.class).list();
    }

    Evidence evidence(long event, long scope) {
        var tasks = db.sql("""
            select concat(d.name,' - ',t.title,' (',u.email,')') from tasks t
            join departments d on d.id=t.department_id join accounts u on u.id=t.pic
            where d.event_id=? and (?=0 or d.id=?) and t.status='Completed' order by d.id,t.id
            """).params(event,scope,scope).query(String.class).list();
        var committee = db.sql("""
            select concat_ws(' - ',d.name,a.role,u.email) from appointments a
            join accounts u on u.id=a.account_id left join departments d on d.id=a.department_id
            where a.event_id=? and (?=0 or a.department_id=?) order by a.scope_id,a.role,u.id
            """).params(event,scope,scope).query(String.class).list();
        return new Evidence(tasks,committee);
    }

    List<Report> list(long actor, long event, boolean archived) {
        return db.sql("""
            select r.id,r.scope_id,coalesce(d.name,'Overall') as name,u.email,r.version,
              r.duties,r.achievements,r.challenges,r.recommendations,r.evidence,
              r.attachment is not null as attached,
              (r.author_id=? and exists(select 1 from appointments a
                where a.event_id=r.event_id and a.account_id=r.author_id and a.scope_id=r.scope_id
                and a.role in ('DIRECTOR','LEADER'))) as editable
            from reports r join accounts u on u.id=r.author_id left join departments d on d.id=r.department_id
            where r.event_id=? order by r.id
            """).params(actor,event).query((rs,row) -> new Report(rs.getLong("id"),rs.getLong("scope_id"),
                rs.getString("name"),rs.getString("email"),rs.getLong("version"),rs.getString("duties"),
                rs.getString("achievements"),rs.getString("challenges"),rs.getString("recommendations"),
                json.readValue(rs.getString("evidence"),Evidence.class),rs.getBoolean("attached"),
                !archived && rs.getBoolean("editable"))).list();
    }

    Optional<byte[]> attachment(long event, long id) {
        return db.sql("select attachment from reports where event_id=? and id=? and attachment is not null")
            .params(event,id).query((rs,row) -> rs.getBytes(1)).optional();
    }

    void insert(long actor, long event, Input body, Evidence evidence, byte[] attachment) {
        db.sql("""
            insert into reports(event_id,department_id,author_id,duties,achievements,challenges,recommendations,
                                evidence,attachment) values(?,nullif(?,0),?,?,?,?,?,?,?)
            """).params(event,body.scope(),actor,body.duties(),body.achievements(),body.challenges(),
                body.recommendations(),json.writeValueAsString(evidence),attachment).update();
    }

    boolean update(long actor, long event, long id, Input body, byte[] attachment) {
        return db.sql("""
            update reports set duties=?,achievements=?,challenges=?,recommendations=?,
              attachment=coalesce(?,attachment),version=version+1
            where event_id=? and id=? and scope_id=? and author_id=? and version=?
            """).params(body.duties(),body.achievements(),body.challenges(),body.recommendations(),
                attachment,event,id,body.scope(),actor,body.version()).update() == 1;
    }
}
