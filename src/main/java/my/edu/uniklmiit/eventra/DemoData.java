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
        if (db.queryForObject("select count(*) from accounts", Long.class) == 0) seed();
        String src = "src@s.unikl.edu.my";
        if (!db.queryForObject("select exists(select 1 from accounts where email=?)", Boolean.class, src)) {
            db.update("insert into accounts(email,password_hash,is_src) values(?,?,true)", src, encoder.encode(password));
        }
        byte[] pdf = """
            %PDF-1.4
            1 0 obj
            << /Type /Catalog /Pages 2 0 R >>
            endobj
            2 0 obj
            << /Type /Pages /Kids [3 0 R] /Count 1 >>
            endobj
            3 0 obj
            << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>
            endobj
            4 0 obj
            << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>
            endobj
            5 0 obj
            << /Length 74 >>
            stream
            BT /F1 16 Tf 50 700 Td (Approved proposal - synthetic demonstration) Tj ET
            endstream
            endobj
            xref
            0 6
            0000000000 65535 f\s
            0000000009 00000 n\s
            0000000058 00000 n\s
            0000000115 00000 n\s
            0000000241 00000 n\s
            0000000311 00000 n\s
            trailer
            << /Size 6 /Root 1 0 R >>
            startxref
            435
            %%EOF
            """.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        db.update("""
            insert into proposals(event_id,director_id,request_key,digest,content)
            select a.event_id,a.account_id,uuid(),unhex(sha2(?,256)),?
            from appointments a left join proposals p on a.event_id=p.event_id
            where a.role='DIRECTOR' and a.event_id in (1,2,3) and p.event_id is null
            """, pdf, pdf);
    }

    private void seed() {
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
