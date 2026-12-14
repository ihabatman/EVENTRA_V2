package my.edu.uniklmiit.eventra;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MigrationSmokeTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesIdentityEventAndAuditTables() {
        assertThat(tableExists("accounts")).isTrue();
        assertThat(tableExists("events")).isTrue();
        assertThat(tableExists("event_assignments")).isTrue();
        assertThat(tableExists("audit_events")).isTrue();
    }

    private boolean tableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
            "select count(*) from information_schema.tables where lower(table_name) = ?",
            Integer.class,
            tableName
        );
        return count != null && count > 0;
    }
}
