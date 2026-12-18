package my.edu.uniklmiit.eventra;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import my.edu.uniklmiit.eventra.TaskService.*;

@Repository
class TaskRepository {
    private final JdbcClient db;

    TaskRepository(JdbcClient db) { this.db = db; }

    record Row(long id, String title, String description, LocalDate deadline, String priority, long pic, String status, boolean archived) {}

    List<Row> visible(long actor, long event, long department, Long task) {
        return db.sql("""
            select t.id,t.title,t.description,t.deadline,t.priority,t.pic,t.status,e.archived
            from tasks t join departments d on d.id=t.department_id
            join events e on e.id=d.event_id
            where d.event_id=:event and d.id=:department and (:task is null or t.id=:task)
            and exists (
                select 1 from appointments a join accounts u on u.id=a.account_id and u.active
                where a.account_id=:actor and a.event_id=d.event_id
                and (a.role in ('DIRECTOR','HICOM') or
                    (a.department_id=d.id and (a.role='LEADER' or exists (
                        select 1 from task_supporters s where s.task_id=t.id and s.account_id=a.account_id
                    ))))
            ) order by deadline,t.id
            """).param("actor",actor).param("event",event).param("department",department)
                .param("task",task).query(Row.class).list();
    }

    TaskView view(Row row, long actor) {
        var helpers = db.sql("select account_id from task_supporters where task_id=? order by account_id")
            .param(row.id()).query(Long.class).list();
        var items = db.sql("select label from task_items where task_id=? order by item_order")
            .param(row.id()).query(String.class).list();
        var checked = db.sql("select item_order from task_items where task_id=? and checked order by item_order")
            .param(row.id()).query(Integer.class).list();
        long version = db.sql("select max(sequence_id) from task_changes where task_id=?")
            .param(row.id()).query(Long.class).single();
        boolean editable = !row.archived() && (row.pic() == actor || helpers.contains(actor));
        return new TaskView(row.id(),row.title(),row.description(),row.deadline(),row.priority(),row.pic(),helpers,items,
            row.status(),checked,editable,row.pic() == actor,version);
    }

    boolean member(long department, long id) {
        return db.sql("""
            select a.account_id from appointments a join accounts u on u.id=a.account_id and u.active
            where a.department_id=? and a.account_id=? and a.role='MEMBER' for share
            """).params(department,id).query(Long.class).optional().isPresent();
    }

    long insert(long department, TaskInput input) {
        var key = new GeneratedKeyHolder();
        db.sql("insert into tasks(department_id,title,description,deadline,priority,pic) values(?,?,?,?,?,?)")
            .params(department,input.title().strip(),input.description().strip(),input.deadline(),input.priority(),
                input.pics().getFirst()).update(key);
        long id = key.getKey().longValue();
        int order = 0;
        for (String label : input.checklist()) {
            db.sql("insert into task_items(task_id,item_order,label) values(?,?,?)")
                .params(id,++order,label.strip()).update();
        }
        return id;
    }

    void edit(long id, TaskInput input) {
        db.sql("update tasks set deadline=?,priority=? where id=?")
            .params(input.deadline(),input.priority(),id).update();
    }

    void assign(long id, List<Long> supporters) {
        db.sql("delete from task_supporters where task_id=?").param(id).update();
        for (long account : supporters) {
            db.sql("insert into task_supporters(task_id,account_id) values(?,?)").params(id,account).update();
        }
    }

    void revoke(long actor, long department, long account) {
        var ids = db.sql("""
            select t.id from tasks t join task_supporters s on t.id=s.task_id
            where t.department_id=? and s.account_id=? for update
            """).params(department,account).query(Long.class).list();
        for (long id : ids) {
            db.sql("delete from task_supporters where task_id=? and account_id=?").params(id,account).update();
            append(id,actor,"Removed supporter #" + account + " from the department.");
        }
    }

    void append(long id, long actor, String details) {
        db.sql("insert into task_changes(task_id,actor_id,details) values(?,?,?)").params(id,actor,details).update();
    }
}
