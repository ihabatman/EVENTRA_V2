package my.edu.uniklmiit.eventra;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class TaskTest extends Scenario {
    static final String DEPT = "/api/events/1/departments/1";
    static final String PATH = DEPT + "/tasks";

    static String body(String priority, String pics, String helpers) {
        return """
            {"title":"Badges","description":"Print badges","deadline":"2027-02-14",
             "priority":"%s","pics":%s,"supporters":%s,"checklist":["Print","Sort"]}
            """.formatted(priority, pics, helpers);
    }

    long create(String actor, String priority, String helpers) throws Exception {
        var response = mvc.perform(post(PATH).session(signIn(actor)).with(csrf())
            .contentType("application/json").content(body(priority,"[8]",helpers))).andReturn().getResponse();
        assertEquals(201, response.getStatus());
        return Long.parseLong(response.getContentAsString());
    }

    JsonNode read(MockHttpSession session, String path) throws Exception {
        var response = mvc.perform(get(path).session(session)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        return json.readTree(response.getContentAsString());
    }

    static String versioned(String body, JsonNode task) {
        return body.replace("{","{\"version\":" + task.get("version").asLong() + ",");
    }

    @Test void staleDeadlineCannotRestoreSupporter() throws Exception {
        String path = PATH + "/" + create("leader","High","[2]");
        var director = signIn("director");
        var hicom = signIn("hicom");
        var student = signIn("student");
        var original = read(director,path);
        var current = read(hicom,path);
        var deadline = body("High","[8]","[2]").replace("02-14","02-15");
        assertEquals(400,status(patch(path).session(director).with(csrf())
            .contentType("application/json").content(deadline)));
        assertEquals(204,status(patch(path).session(hicom).with(csrf())
            .contentType("application/json").content(versioned(body("High","[8]","[]"),current))));
        assertEquals(403,status(get(path+"/history").session(student)));
        assertEquals(409,status(patch(path).session(director).with(csrf())
            .contentType("application/json").content(versioned(deadline,original))));
        assertEquals(403,status(get(path+"/history").session(student)));
        var latest = read(director,path);
        assertTrue(latest.get("supporters").isEmpty());
        assertEquals("2027-02-14",latest.get("deadline").asString());
        assertEquals(2,read(director,path+"/history").size());
    }

    @Test void priorities() throws Exception {
        for (var priority : new String[]{"High","Low","Medium"}) {
            long id = create("leader", priority, "[]");
            var task = read(signIn("hicom"), PATH + "/" + id);
            assertEquals(priority, task.get("priority").asString());
            assertEquals(8, task.get("pic").asLong());
            assertEquals("Badges", task.get("title").asString());
            assertEquals("Print badges", task.get("description").asString());
            assertEquals("2027-02-14", task.get("deadline").asString());
            assertEquals("[\"Print\",\"Sort\"]", task.get("checklist").toString());
            assertTrue(task.get("supporters").isEmpty());
        }
    }

    @Test void oneLeaderOnly() throws Exception {
        db.update("insert into appointments values (2,10,2,'LEADER',default)");
        int before = db.queryForObject("select count(*) from tasks", Integer.class);
        for (var pics : new String[]{"[]","[8,10]","[10]","[2]"}) {
            assertEquals(400, submit("director", PATH, body("High", pics, "[]")));
        }
        assertEquals(400, submit("director", PATH, body("High","[8]","[2,10]")));
        assertEquals(400, submit("director", PATH, body("Urgent","[8]","[]")));
        assertEquals(before, db.queryForObject("select count(*) from tasks", Integer.class));
    }

    @Test void supporters() throws Exception {
        assertEquals(201, submit("leader", DEPT + "/members", "{\"accountId\":9}"));
        long high = create("hicom","High","[2,9]");
        long low = create("director","Low","[]");
        var student = signIn("student");
        assertEquals(1, read(student,PATH).size());
        String path = PATH + "/" + high;
        assertEquals(2, read(student,path).get("supporters").size());
        assertEquals(403, status(get(PATH + "/" + low).session(student)));
        assertEquals(403, status(get("/api/events/2/departments/2/tasks/" + high).session(student)));
        assertEquals(403, submit("student",PATH,body("Low","[8]","[]")));
        assertEquals(204, remove("leader",DEPT + "/members/2"));
        assertEquals(403, status(get(path).session(student)));
        assertEquals(201, submit("leader", DEPT + "/members", "{\"accountId\":2}"));
        assertEquals(403, status(get(path).session(student)));
        var original = read(signIn("leader"),path);
        assertEquals(204, status(patch(path).session(signIn("director")).with(csrf())
            .contentType("application/json").content(versioned(body("Medium","[8]","[]").replace("02-14","02-12"),original))));
        var updated = read(signIn("leader"),path);
        assertEquals("Medium", updated.get("priority").asString());
        assertEquals("2027-02-12", updated.get("deadline").asString());
        assertTrue(updated.get("supporters").isEmpty());
        assertEquals(3, db.queryForObject("select count(*) from task_changes where task_id=?", Integer.class,high));
        db.update("update events set archived=true where id=1");
        assertEquals(403, submit("director",PATH,body("Low","[8]","[]")));
        assertEquals(403, status(patch(path).session(signIn("director")).with(csrf())
            .contentType("application/json").content(versioned(body("Low","[8]","[]"),updated))));
    }

    @Test
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void concurrentRemovalAndAssignment() throws Exception {
        var director = signIn("director");
        var leader = signIn("leader");
        var hicom = signIn("hicom");
        String name = "Race " + java.util.UUID.randomUUID();
        db.update("insert into departments(event_id,name) values(1,?)",name);
        long id = db.queryForObject("select id from departments where event_id=1 and name=?",Long.class,name);
        String path = "/api/events/1/departments/" + id;
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(3)) {
            db.update("insert into appointments(event_id,department_id,account_id,role) values(1,?,8,'LEADER'),(1,?,9,'MEMBER')",id,id);
            var gate = new java.util.concurrent.CyclicBarrier(3);
            var create = pool.submit(() -> {
                gate.await();
                return status(post(path + "/tasks").session(leader).with(csrf())
                    .contentType("application/json").content(body("High","[8]","[]")));
            });
            var remove = pool.submit(() -> {
                gate.await();
                return status(delete(path).session(director).with(csrf()));
            });
            var assign = pool.submit(() -> {
                gate.await();
                return status(post(path + "/tasks").session(hicom).with(csrf())
                    .contentType("application/json").content(body("Low","[8]","[9]")));
            });
            assertEquals(201, create.get());
            assertEquals(409, remove.get());
            assertEquals(201, assign.get());
            long task = db.queryForObject("select id from tasks where department_id=? and priority='High'",Long.class,id);
            var original = read(leader,path + "/tasks/" + task);
            var start = new java.util.concurrent.CyclicBarrier(2);
            var edit = pool.submit(() -> {
                start.await();
                return status(patch(path + "/tasks/" + task).session(leader).with(csrf())
                    .contentType("application/json").content(versioned(body("High","[8]","[9]"),original)));
            });
            var revoke = pool.submit(() -> {
                start.await();
                return status(delete(path + "/members/9").session(director).with(csrf()));
            });
            assertEquals(204, revoke.get());
            assertTrue(java.util.Set.of(204,400).contains(edit.get()));
            assertEquals(2, db.queryForObject("select count(*) from tasks join departments d on d.id=department_id where d.id=?",Integer.class,id));
            assertEquals(0, db.queryForObject("select count(*) from task_supporters join tasks t on t.id=task_id where t.department_id=?",Integer.class,id));
        } finally {
            for (String table : java.util.List.of("task_changes","task_items","task_supporters")) {
                db.update("delete from " + table + " where task_id in (select id from tasks where department_id=?)",id);
            }
            db.update("delete from tasks where department_id=?",id);
            db.update("delete from appointments where department_id=?",id);
            db.update("delete from departments where id=?",id);
        }
    }

    @Test void deleteRace() throws Exception {
        long id = create("leader","High","[]");
        // Isolate the task constraint from the separate occupied-roster constraint.
        db.update("delete from appointments where department_id=1");
        assertEquals(409, remove("director",DEPT));
        assertEquals(1, db.queryForObject("select count(*) from tasks join departments d on d.id=department_id where tasks.id=?", Integer.class,id));
        db.update("insert into departments(event_id,name) values(1,'Empty')");
        String empty = "/api/events/1/departments/" + db.queryForObject("select id from departments where event_id=1 and name='Empty'",Long.class);
        assertEquals(204, remove("director",empty));
        assertEquals(403, submit("director",empty + "/tasks",body("High","[8]","[]")));
        assertEquals(0, db.queryForObject("select count(*) from tasks left join departments d on d.id=department_id where d.id is null",Integer.class));
    }
}
