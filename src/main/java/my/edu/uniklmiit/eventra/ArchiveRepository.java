package my.edu.uniklmiit.eventra;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ArchiveRepository {
    private final JdbcClient db;

    ArchiveRepository(JdbcClient db) { this.db = db; }

    boolean markArchived(long id) {
        return db.sql("update events set archived=true where id=? and not archived")
            .param(id).update() == 1;
    }
}
