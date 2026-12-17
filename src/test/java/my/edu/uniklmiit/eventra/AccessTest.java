package my.edu.uniklmiit.eventra;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class AccessTest extends Scenario {
    @Test void browserCsrf() throws Exception {
        var session = new MockHttpSession();
        String before = token(session);
        assertEquals(204, status(post("/api/login").session(session).header("X-CSRF-TOKEN", before)
            .param("email", "student" + DOMAIN).param("password", password)));
        assertEquals(403, status(post("/api/logout").session(session).header("X-CSRF-TOKEN", before)));
        assertEquals(204, status(post("/api/logout").session(session).header("X-CSRF-TOKEN", token(session))));
    }

    private String token(MockHttpSession session) throws Exception {
        var response = mvc.perform(get("/api/csrf").session(session)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        return json.readTree(response.getContentAsString()).get("token").asString();
    }
    @Test void loginFailures() throws Exception {
        for (String name : new String[]{"123456", "student@example.org", "inactive" + DOMAIN}) {
            assertEquals(401, login(new MockHttpSession(), name, password));
        }
        assertEquals(401, login(new MockHttpSession(), "student" + DOMAIN, java.util.UUID.randomUUID().toString()));
    }

    @Test void noAppointments() throws Exception {
        var response = mvc.perform(get("/api/events").session(signIn("unassigned"))).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals(403, open(signIn("unassigned"), A));
        assertEquals("[]", response.getContentAsString());
        assertTrue(response.getHeader("Cache-Control").contains("no-store"));
    }

    @Test void twoDevices() throws Exception {
        var first = signIn("student");
        var second = signIn("student");
        assertEquals(204, status(post("/api/logout").session(first).with(csrf())));
        assertTrue(first.isInvalid());
        assertEquals(401, open(first, A));
        assertEquals(200, open(second, A));
        assertEquals(200, open(signIn("student"), A));
        assertEquals(200, open(second, B));
    }

    @Test @Transactional void revokedWhileSignedIn() throws Exception {
        var student = signIn("student");
        assertEquals(200, open(student, A));
        assertEquals(200, open(student, B));
        assertEquals(1, db.update("delete from appointments where account_id = ? and event_id = ?", 2, A));
        var denied = mvc.perform(get("/api/events/" + A).session(student)).andReturn().getResponse();
        assertEquals(403, denied.getStatus());
        assertEquals(0, denied.getContentAsByteArray().length);
        assertEquals(200, open(student, B));
        var list = mvc.perform(get("/api/events").session(student)).andReturn().getResponse();
        var events = json.readTree(list.getContentAsString());
        assertEquals(1, events.size());
        assertEquals(B, events.get(0).get("id").asLong());
    }

    @Test void expiredOrMissingCsrf() throws Exception {
        var expired = signIn("student");
        expired.invalidate();
        assertEquals(401, open(expired, A));
        var second = signIn("student");
        assertEquals(403, status(post("/api/logout").session(second)));
        assertEquals(200, open(second, A));
    }
}
