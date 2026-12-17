package my.edu.uniklmiit.eventra;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import my.edu.uniklmiit.eventra.ProgressService.ChangeView;

@Repository
class ProgressRepository {
    private final JdbcClient db;

    ProgressRepository(JdbcClient db) { this.db = db; }

    boolean lock(long department, long task) {
        return db.sql("select id from tasks where department_id=? and id=? for update")
            .params(department,task).query(Long.class).optional().isPresent();
    }

    void status(long task, String status) {
        db.sql("update tasks set status=? where id=?").params(status,task).update();
    }

    void tick(long task, int item, boolean checked) {
        db.sql("update task_items set checked=? where task_id=? and item_order=?")
            .params(checked,task,item).update();
    }

    List<ChangeView> history(long task) {
        return db.sql("""
            select a.email,c.changed_at,c.details from task_changes c
            join accounts a on a.id=c.actor_id where c.task_id=? order by c.sequence_id
            """).param(task).query((rs,i) -> new ChangeView(rs.getString(1),
                rs.getTimestamp(2).toInstant(),rs.getString(3))).list();
    }
}
