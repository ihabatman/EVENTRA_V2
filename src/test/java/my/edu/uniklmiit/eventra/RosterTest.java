package my.edu.uniklmiit.eventra;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class RosterTest extends Scenario {
    static final String ROOT = "/api/events/1/departments";

    String roster(MockHttpSession session) throws Exception {
        var result = mvc.perform(get(ROOT).session(session)).andReturn().getResponse();
        assertEquals(200, result.getStatus());
        return result.getContentAsString();
    }

    String create(String name) throws Exception {
        assertEquals(201, submit("director", ROOT, "{\"name\":\"" + name + "\"}"));
        return ROOT + "/" + db.queryForObject("select id from departments where event_id=1 and name=?", Long.class, name);
    }

    @Test void vacantOnly() throws Exception {
        String media = create("Media");
        assertTrue(roster(signIn("director")).contains("Media"));
        assertEquals(409, submit("director", ROOT, "{\"name\":\" Media \"}"));
        assertEquals(403, remove("hicom", media));
        assertEquals(204, remove("director", media));
        assertEquals(409, remove("director", ROOT + "/1"));
        assertFalse(roster(signIn("director")).contains("Media"));
        assertEquals(403, submit("director", "/api/events/3/departments", "{\"name\":\"Media\"}"));
    }

    @Test void leaderAppointment() throws Exception {
        String logistics = create("Logistics"), media = create("Media");
        assertEquals(201, submit("director", logistics + "/leader", "{\"accountId\":10}"));
        assertEquals(201, submit("hicom", media + "/leader", "{\"email\":\"helper@s.unikl.edu.my\"}"));
        assertEquals(409, submit("hicom", media + "/leader", "{\"accountId\":5}"));
        assertEquals(400, submit("director", media + "/members", "{\"accountId\":6}"));
        String visible = roster(signIn("candidate"));
        assertTrue(visible.contains("Logistics"));
        assertFalse(visible.contains("Media"));
        assertEquals(201, submit("candidate", logistics + "/members", "{\"accountId\":2}"));
        assertEquals(409, submit("candidate", logistics + "/members", "{\"accountId\":2}"));
        assertEquals(201, submit("hicom", media + "/members", "{\"accountId\":2}"));
        assertEquals(201, submit("director", media + "/members", "{\"accountId\":5}"));
        assertEquals(204, remove("candidate", logistics + "/members/2"));
        assertTrue(roster(signIn("student")).contains("Media"));
        assertFalse(roster(signIn("student")).contains("Logistics"));
    }

    @Test void scopeDenied() throws Exception {
        String media = create("Media");
        for (String actor : new String[]{"student", "other", "leader"}) {
            assertEquals(403, submit(actor, media + "/leader", "{\"accountId\":10}"));
            assertEquals(403, submit(actor, media + "/members", "{\"accountId\":10}"));
        }
        assertEquals(403, submit("director", ROOT + "/2/members", "{\"accountId\":10}"));
        assertEquals(403, remove("director", "/api/events/2/departments/2/members/2"));
        assertEquals(403, open(signIn("candidate"), A));
        assertEquals(200, open(signIn("student"), B));
    }

    @Test void removeFromA() throws Exception {
        var student = signIn("student");
        assertEquals(200, open(student, A));
        assertEquals(204, remove("director", ROOT + "/1/members/2"));
        assertEquals(403, open(student, A));
        assertEquals(403, status(get(ROOT).session(student)));
        assertEquals(200, open(student, B));
        assertEquals(403, open(signIn("student"), A));
        assertTrue(db.queryForObject("select active from accounts where id=2", Boolean.class));
    }
}
