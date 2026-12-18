package my.edu.uniklmiit.eventra;

import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class BorrowingTest extends Scenario {
    static final String PATH = "/api/requests";
    static final String CREATE = "/api/events/1/departments/1/requests";
    MockHttpSession leader, src;

    @BeforeEach void setup() throws Exception {
        leader = signIn("leader");
        src = signIn("src");
        db.update("""
            insert into equipment_types(id,name,category,description,location,total,damaged,image,media_type,code)
            values(701,'Chair','Furniture','Wood','Hall',50,0,'a','image/png',uuid()),
                  (702,'Table','Furniture','Wood','Hall',5,0,'a','image/png',uuid())
            """);
    }

    @AfterEach void cleanup() {
        db.update("delete from borrowing_lines where type_id in (701,702)");
        db.update("delete from borrowing_requests where purpose='Test workshop'");
        db.update("delete from equipment_types where id in (701,702)");
        db.update("delete from appointments where event_id=2 and account_id=9 and role='LEADER'");
        db.update("delete from appointments where event_id=1 and department_id=701 and account_id=9");
        db.update("delete from departments where event_id=1 and id=701 and name='Loan testing'");
        db.update("update accounts set is_src=false where id=8");
        db.update("update events set archived=false where id=1");
    }

    String body(int from, int to, String lines) {
        return """
            {"purpose":"Test workshop","remarks":"Indoor","startDate":"2027-01-%02d","endDate":"2027-01-%02d","lines":[%s]}
            """.formatted(from,to,lines);
    }

    String line(int type, int qty) {
        return """
            {"typeId":%d,"quantity":%d}
            """.formatted(type,qty);
    }

    int send(MockHttpSession who, String path, String body) throws Exception {
        return status(post(path).session(who).with(csrf()).contentType("application/json").content(body));
    }

    long latest() {
        return db.queryForObject("select max(id) from borrowing_requests where purpose='Test workshop'",Long.class);
    }

    long request(int from, int to, int qty) throws Exception {
        assertEquals(201, send(leader,CREATE,body(from,to,line(701,qty))));
        return latest();
    }

    int decide(MockHttpSession who, long id, String outcome, String reason) throws Exception {
        return send(who,PATH+"/"+id+"/decision","""
            {"outcome":"%s","explanation":"%s"}
            """.formatted(outcome,reason));
    }

    JsonNode read(MockHttpSession who, String suffix) throws Exception {
        var result = mvc.perform(get(PATH+suffix).session(who)).andReturn().getResponse();
        assertEquals(200,result.getStatus());
        return json.readTree(result.getContentAsString());
    }

    @Test void completeOrNothing() throws Exception {
        db.update("update equipment_types set damaged=5 where id=701");
        String tables = line(702,5);
        for (String bad : List.of(line(701,46),tables,line(701,0),"null",line(703,1),line(701,1).replace(":1}",":1.5}")))
            assertEquals(400,send(leader,CREATE,body(1,2,tables+","+bad)));
        assertEquals(400,send(leader,CREATE,body(2,1,tables)));
        assertEquals(400,send(leader,CREATE,body(1,2,"")));
        assertEquals(400,send(leader,CREATE,body(1,2,tables).replace("Test workshop"," ")));
        assertEquals(403,send(leader,CREATE.replace("departments/1","departments/2"),body(1,2,tables)));
        assertEquals(403,send(signIn("student"),CREATE,body(1,2,tables)));
        assertEquals(0,read(leader,"?eventId=1").get("requests").size());
        assertEquals(201,send(leader,CREATE,body(1,2,tables+","+line(701,45))));
        var saved = read(leader,"/"+latest());
        assertEquals("Indoor",saved.get("remarks").asString());
        assertEquals(45,saved.get("lines").get(0).get("quantity").asInt());
        assertEquals(5,saved.get("lines").get(1).get("quantity").asInt());
        assertEquals(201,send(leader,CREATE,body(2,2,line(702,1))));
        assertEquals(1,read(src,"/"+latest()).get("lines").size());
    }

    @Test void peakAndExplanation() throws Exception {
        assertEquals(204,decide(src,request(1,3,40),"APPROVED",""));
        assertEquals(204,decide(src,request(4,5,30),"APPROVED",""));
        assertEquals(204,decide(src,request(2,5,10),"APPROVED",""));
        long id = request(3,3,30);
        assertEquals(422,decide(src,id,"APPROVED",""));
        assertEquals(400,decide(src,id,"REJECTED"," "));
        assertEquals(422,decide(src,id,"APPROVED","Extra hire"));
        assertEquals(204,send(src,PATH+"/"+id+"/decision","""
            {"outcome":"APPROVED","override":true,"explanation":"Extra hire"}
            """));
        for (var who : List.of(src,leader,signIn("director"),signIn("hicom"))) {
            assertEquals("Extra hire",read(who,"/"+id).get("explanation").asString());
            assertEquals("APPROVED",read(who,"?eventId=1").get("requests").get(0).get("status").asString());
        }
        long other = request(3,4,30);
        assertEquals(204,decide(src,other,"REJECTED","No stock"));
        assertEquals("No stock",read(leader,"/"+other).get("explanation").asString());
    }

    @Test void privacyAndStaleActions() throws Exception {
        long id = request(1,3,10);
        db.update("insert into departments(id,event_id,name) values(701,1,'Loan testing')");
        db.update("insert into appointments(event_id,account_id,department_id,role) values(1,9,701,'LEADER')");
        for (var actor : List.of(signIn("helper"),signIn("other"),signIn("student"),signIn("admin"))) {
            assertEquals(403,status(get(PATH+"/"+id).session(actor)));
            assertEquals(0,read(actor,"").get("requests").size());
        }
        assertEquals(403,decide(leader,id,"APPROVED",""));
        db.update("delete from appointments where department_id=1 and account_id=8");
        try {
            assertEquals(403,status(get(PATH+"/"+id).session(leader)));
            assertEquals(0,read(leader,"?eventId=1").get("requests").size());
            assertEquals(403,send(leader,CREATE,body(1,2,line(701,1))));
        } finally {
            db.update("insert into appointments(event_id,account_id,department_id,role) values(1,8,1,'LEADER')");
        }
        db.update("update accounts set is_src=true where id=8");
        assertEquals(403,decide(leader,id,"APPROVED",""));
        db.update("update events set archived=true where id=1");
        assertEquals(409,decide(src,id,"APPROVED",""));
        assertEquals(409,send(leader,CREATE,body(1,2,line(701,1))));
    }

    List<Integer> race(long first, long second) throws Exception {
        var barrier = new CyclicBarrier(2);
        var another = signIn("src");
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { barrier.await(); return decide(src,first,"APPROVED",""); });
            var b = pool.submit(() -> { barrier.await(); return decide(another,second,"APPROVED",""); });
            return List.of(a.get(),b.get()).stream().sorted().toList();
        }
    }

    @Test void oneDecision() throws Exception {
        long id = request(1,2,40);
        assertEquals(List.of(204,409),race(id,id));
        assertEquals(409,decide(src,id,"REJECTED","Late"));
        assertEquals("APPROVED",read(src,"/"+id).get("status").asString());
        assertEquals(50,db.queryForObject("select total from equipment_types where id=701",Integer.class));
    }

    @Test void revokedWhileWaitingForEvent() throws Exception {
        long id = request(1,2,10);
        String email = "src" + DOMAIN;
        try (var pool = Executors.newSingleThreadExecutor();
             var connection = db.getDataSource().getConnection();
             var statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.executeQuery("select id from events where id=1 for update").close();
            var queued = pool.submit(() -> decide(src,id,"APPROVED",""));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (db.queryForList("show full processlist").stream().noneMatch(row ->
                    String.valueOf(row.get("Info")).startsWith("select archived from events where id="))) {
                if (System.nanoTime() > deadline) fail("Decision never reached the locked event");
                Thread.sleep(20);
            }
            assertEquals(1,db.update("update accounts set is_src=false where email=?",email));
            connection.commit();
            assertEquals(403,queued.get(5,TimeUnit.SECONDS));
            assertEquals("PENDING",read(leader,"/"+id).get("status").asString());
        } finally {
            db.update("update accounts set is_src=true where email=?",email);
        }
    }

    @Test void concurrentEvents() throws Exception {
        long id = request(1,2,40);
        db.update("insert into appointments(event_id,account_id,department_id,role) values(2,9,2,'LEADER')");
        assertEquals(201,send(signIn("helper"),"/api/events/2/departments/2/requests",body(2,3,line(701,30))));
        assertEquals(List.of(204,422),race(id,latest()));
    }
}
