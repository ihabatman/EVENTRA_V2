package my.edu.uniklmiit.eventra;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile({"demo", "test"})
class DemoData implements ApplicationRunner {
    private final JdbcTemplate db;
    private final PasswordEncoder encoder;
    private final String password;

    DemoData(JdbcTemplate db, PasswordEncoder encoder, @Value("${EVENTRA_DEMO_PASSWORD}") String password) {
        this.db = db;
        this.encoder = encoder;
        this.password = password;
    }

    @Transactional
    public void run(ApplicationArguments args) {
        if (password.isBlank()) throw new IllegalArgumentException("A demo password is required");
        if (db.queryForObject("select count(*) from accounts", Long.class) != 0) return;
        String[] names = {"director", "student", "hicom", "other", "unassigned", "inactive",
                          "admin", "leader", "helper", "candidate"};
        for (int i = 0; i < names.length; i++) {
            db.update("insert into accounts(id,email,password_hash,active,can_create) values(?,?,?,?,?)",
                i + 1, names[i] + "@s.unikl.edu.my", encoder.encode(password),
                !names[i].equals("inactive"), i == 0 || i == 3);
        }
        db.update("""
            insert into events(id,name,start_date,end_date,venue,description,archived) values
            (1,'Campus Design Fair','2027-02-15','2027-02-16','Hall 1','Student design exhibition',false),
            (2,'Robotics Open Day','2027-03-12','2027-03-12','Hall 2','Robotics demonstrations',false),
            (3,'Graduate Showcase','2026-06-10','2026-06-10','Hall 3','Final year exhibition',true)
            """);
        db.update("insert into departments(id,event_id,name) values(1,1,'Registration'),(2,2,'Outreach')");
        db.update("""
            insert into appointments(event_id,account_id,department_id,role) values
            (1,1,null,'DIRECTOR'),(1,2,1,'MEMBER'),(1,3,null,'HICOM'),(1,8,1,'LEADER'),
            (2,4,null,'DIRECTOR'),(2,2,2,'MEMBER'),(3,1,null,'DIRECTOR')
            """);
    }
}
