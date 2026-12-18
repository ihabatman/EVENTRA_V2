package my.edu.uniklmiit.eventra;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class VisitorTest extends Scenario {
    @MockitoBean Clock clock;

    final MockHttpSession browser = new MockHttpSession();
    static final String WINDOW = "/api/events/1/visitor-window";
    static final String TOTALS = "/api/events/1/visitor-totals";
    static final String INPUT = """
        {"start":"2027-02-15T23:30","end":"2027-02-16T00:30"}
        """;

    JsonNode totals(String actor) throws Exception {
        var response = mvc.perform(get(TOTALS).session(signIn(actor))).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        return json.readTree(response.getContentAsString());
    }

    String create(long event, String actor) throws Exception {
        var response = mvc.perform(post("/api/events/" + event + "/visitor-window")
            .session(signIn(actor)).with(csrf()).contentType("application/json").content(INPUT))
            .andReturn().getResponse();
        assertEquals(201, response.getStatus());
        return json.readTree(response.getContentAsString()).get("code").asString();
    }

    int visit(String action, String code) throws Exception {
        var response = mvc.perform(post("/api/visitor/" + action).session(browser).with(csrf())
            .contentType("application/json").content("{\"code\":\"" + code + "\"}")).andReturn().getResponse();
        if (response.getStatus() == 200)
            assertEquals(json.readTree("{\"name\":\"Campus Design Fair\"}"), json.readTree(response.getContentAsString()));
        else assertTrue(response.getContentAsString().isEmpty());
        return response.getStatus();
    }

    @Test void midnightTotals() throws Exception {
        db.update("insert into appointments(event_id,account_id,role) values(2,3,'HICOM')");
        String a = create(A, "director"), b = create(B, "hicom");
        assertFalse(a.isBlank() || a.equals(b));
        when(clock.instant()).thenReturn(Instant.parse("2027-02-15T15:29:59Z"));
        assertEquals(404, visit("confirm", a));
        when(clock.instant()).thenReturn(Instant.parse("2027-02-15T15:30:00Z"));
        assertEquals(200, visit("lookup", a));
        assertEquals(200, visit("lookup", a));
        assertEquals(0, totals("director").get("total").asInt());
        assertEquals(204, visit("confirm", a));
        assertEquals(1, totals("director").get("total").asInt());
        assertEquals(204, visit("confirm", a));
        when(clock.instant()).thenReturn(Instant.parse("2027-02-15T16:00:00Z"));
        for (int i = 0; i < 4; i++) assertEquals(204, visit("confirm", a));
        assertEquals(204, visit("confirm", b));
        for (String actor : List.of("director", "hicom", "leader")) {
            var data = totals(actor);
            assertEquals(6, data.get("total").asInt());
            assertEquals(json.readTree("""
                [{"day":"2027-02-15","submissions":2},{"day":"2027-02-16","submissions":4}]
                """), data.get("daily"));
            if (actor.equals("leader")) assertFalse(data.toString().contains(a));
        }
        var before = totals("director").get("daily");
        when(clock.instant()).thenReturn(Instant.parse("2027-02-16T16:00:00Z"));
        assertEquals(204, submit("director", "/api/events/1/complete", ArchiveTest.BOTH));
        assertEquals(before, totals("director").get("daily"));
        when(clock.instant()).thenReturn(Instant.parse("2027-02-15T16:00:00Z"));
        assertEquals(404, visit("confirm", a));
        assertEquals(6, totals("director").get("total").asInt());
        assertEquals(0, db.queryForObject("select count(*) from visitor_submissions where event_id=1", Integer.class));
        assertEquals(1, db.queryForObject("select count(*) from visitor_submissions where event_id=2", Integer.class));
        assertEquals(204, visit("confirm", b));
    }

    @Test void rejectedActionsLeaveWindowIntact() throws Exception {
        assertEquals(400, submit("director", WINDOW, INPUT.replace("16T", "15T")));
        for (String actor : List.of("leader", "student", "other"))
            assertEquals(403, submit(actor, WINDOW, INPUT));
        String a = create(A, "director");
        assertEquals(409, submit("hicom", WINDOW, INPUT));
        assertTrue(a.equals(totals("director").get("window").get("code").asString()));
        assertEquals(403, status(get(TOTALS).session(signIn("student"))));
        assertEquals(401, status(get(TOTALS)));
        assertEquals(403, status(post("/api/visitor/confirm")));
        when(clock.instant()).thenReturn(Instant.parse("2027-02-15T16:30:00Z"));
        for (String action : List.of("lookup","confirm")) {
            assertEquals(404, visit(action, a));
            assertEquals(404, visit(action, "invalid"));
        }
        assertEquals(0, totals("director").get("total").asInt());
        assertEquals(409, submit("director", "/api/events/3/visitor-window", INPUT));
    }
}
