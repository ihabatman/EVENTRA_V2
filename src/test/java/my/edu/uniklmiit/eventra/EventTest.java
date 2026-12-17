package my.edu.uniklmiit.eventra;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.CyclicBarrier;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class EventTest extends Scenario {
    private final String key = UUID.randomUUID().toString();
    private final byte[] pdf = "%PDF-1.4\nsynthetic fixture\n%%EOF".getBytes();

    private RequestBuilder upload(MockHttpSession session, MockMultipartFile file) {
        var request = multipart("/api/events");
        if (file != null) request.file(file);
        return request.session(session).with(csrf()).param("key", key).param("name", key)
            .param("venue", "Hall 1").param("startDate", "2027-05-05").param("endDate", "2027-05-06")
            .param("description", "Exhibition");
    }

    private long create(MockHttpSession session) throws Exception {
        var result = mvc.perform(upload(session, new MockMultipartFile("proposal", pdf))).andReturn().getResponse();
        assertEquals(200, result.getStatus());
        return json.readTree(result.getContentAsString()).get("id").asLong();
    }

    private void count(int expected) {
        assertEquals(expected, db.queryForObject("select count(*) from events where name=?", Integer.class, key));
        assertEquals(expected, db.queryForObject("select count(*) from proposals where request_key=?", Integer.class, key));
    }

    @Test void retrySameKey() throws Exception {
        var first = signIn("director");
        var second = signIn("director");
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var one = pool.submit(() -> { start.await(); return create(first); });
            var two = pool.submit(() -> { start.await(); return create(second); });
            long id = one.get();
            assertEquals(id, two.get());
            assertEquals(id, create(first));
            count(1);
            assertArrayEquals(pdf, download(second, id));
            assertEquals(409, status(upload(first, new MockMultipartFile("proposal", "%PDF-1.4\nchanged\n%%EOF".getBytes()))));
        } finally {
            db.update("delete a from appointments a join events e on e.id=a.event_id where e.name=?", key);
            db.update("delete from proposals where request_key=?", key);
            db.update("delete from events where name=?", key);
        }
    }

    @Test void missingOrInterrupted() throws Exception {
        var director = signIn("director");
        assertEquals(400, status(upload(director, null)));
        assertEquals(400, status(upload(director, new MockMultipartFile("proposal", "%PDF-1.4".getBytes()))));
        assertEquals(400, status(upload(director, new MockMultipartFile("proposal", pdf) {
            public byte[] getBytes() throws IOException { throw new IOException(); }
        })));
        assertEquals(403, status(upload(signIn("student"), new MockMultipartFile("proposal", pdf))));
        count(0);
    }

    @Test @Transactional void eligibleWithoutAppointments() throws Exception {
        db.update("update accounts set can_create=true where id=5");
        var session = signIn("unassigned");
        var eligibility = mvc.perform(get("/api/events/eligibility").session(session)).andReturn().getResponse();
        assertEquals(200, eligibility.getStatus());
        assertTrue(json.readTree(eligibility.getContentAsString()).get("canCreate").asBoolean());
        assertEquals(200, open(session, create(session)));
    }

    private byte[] download(MockHttpSession session, long id) throws Exception {
        var result = mvc.perform(get("/api/events/" + id + "/proposal").session(session)).andReturn().getResponse();
        assertEquals(200, result.getStatus());
        assertTrue(result.getHeader("Cache-Control").contains("no-store"));
        assertTrue(result.getHeader("Content-Disposition").startsWith("attachment"));
        return result.getContentAsByteArray();
    }

    @Test @Transactional void privateDownload() throws Exception {
        var director = signIn("director");
        assertTrue(download(director, C).length > 0);
        long id = create(director);
        db.update("update events set archived=true where id=?", id);
        assertArrayEquals(pdf, download(director, id));
        for (String account : new String[]{"other", "hicom", "leader", "student", "admin"}) {
            var denied = mvc.perform(get("/api/events/1/proposal").session(signIn(account))).andReturn().getResponse();
            assertEquals(403, denied.getStatus());
            assertEquals(0, denied.getContentAsByteArray().length);
        }
        assertEquals(401, status(get("/api/events/1/proposal")));
    }

    private int edit(MockHttpSession actor, long id, String start, String end, String description) throws Exception {
        return status(patch("/api/events/" + id).session(actor).with(csrf()).contentType("application/json").content("""
            {"name":"Campus Design Fair","startDate":"%s","endDate":"%s","venue":"Hall 2","description":"%s"}
            """.formatted(start, end, description)));
    }

    @Test @Transactional void editActiveOnly() throws Exception {
        var director = signIn("director");
        byte[] original = download(director, A);
        assertEquals(204, edit(director, A, "2027-02-15", "2027-02-16", "Student design exhibition"));
        assertEquals("Hall 2", db.queryForObject("select venue from events where id=1", String.class));
        assertEquals(204, edit(director, A, "2027-04-01", "2027-04-02", "Updated"));
        assertEquals(400, edit(director, A, "2027-04-03", "2027-04-02", "Invalid"));
        assertEquals(403, edit(signIn("unassigned"), B, "2027-04-01", "2027-04-02", "Denied"));
        assertEquals(409, edit(director, C, "2027-04-01", "2027-04-02", "Denied"));
        assertEquals(0, db.queryForObject("select count(*) from events where description='Denied'", Integer.class));
        var fresh = signIn("director");
        var result = mvc.perform(get("/api/events/1").session(fresh)).andReturn().getResponse();
        var event = json.readTree(result.getContentAsString());
        assertEquals("Hall 2", event.get("venue").asString());
        assertEquals("2027-04-01", event.get("startDate").asString());
        assertEquals("2027-04-02", event.get("endDate").asString());
        assertEquals("Updated", event.get("description").asString());
        assertArrayEquals(original, download(fresh, A));
    }
}
