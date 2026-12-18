package my.edu.uniklmiit.eventra;

import org.junit.jupiter.api.*;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class ReportTest extends Scenario {
    @org.springframework.beans.factory.annotation.Autowired ReportService reportsService;
    static final String PATH = "/api/events/1/reports";
    MockHttpSession leader, director, helper;
    byte[] pdf;

    @BeforeEach void setup() throws Exception {
        leader = signIn("leader");
        director = signIn("director");
        helper = signIn("helper");
        db.update("insert into departments(id,event_id,name) values(701,1,'Media')");
        db.update("insert into appointments(event_id,department_id,account_id,role) values(1,701,9,'LEADER')");
        db.update("""
            insert into tasks(department_id,title,description,deadline,priority,pic,status) values
            (1,'Badges','Print',curdate(),'Low',2,'Completed'),(1,'Wait','Hold',curdate(),'Low',2,'Open'),
            (701,'Camera','Film',curdate(),'High',9,'Completed'),(2,'External','Test',curdate(),'High',2,'Completed')
            """);
        pdf = db.queryForObject("select content from proposals where event_id=1",byte[].class);
    }

    int save(MockHttpSession who, long scope, String suffix, String duties, byte[] file) throws Exception {
        var request = multipart(suffix.isEmpty() ? HttpMethod.POST : HttpMethod.PATCH, PATH + suffix);
        if (file != null) request.file("attachment",file);
        return status(request.session(who).with(csrf()).param("scope",String.valueOf(scope))
            .param("duties",duties).param("achievements","Done").param("challenges","Time")
            .param("recommendations","Start early").param("version","1"));
    }

    JsonNode read(MockHttpSession who) throws Exception {
        var response = mvc.perform(get(PATH).session(who)).andReturn().getResponse();
        assertEquals(200,response.getStatus());
        return json.readTree(response.getContentAsString());
    }

    @Test void evidenceIsFrozen() throws Exception {
        var preview = read(leader).get("drafts").get(0).get("evidence");
        assertTrue(preview.toString().contains("Badges"));
        assertTrue(preview.toString().contains("student@"));
        for (String excluded : new String[]{"External","Wait","Camera","helper@"})
            assertFalse(preview.toString().contains(excluded));
        assertEquals(400,save(leader,1,""," ",null));
        assertEquals(400,save(leader,1,"","Setup",new byte[40]));
        assertEquals(201,save(leader,1,"","Setup",pdf));
        assertEquals(409,save(leader,1,"","Duplicate",null));
        var saved = read(leader).get("reports").get(0);
        String suffix = "/" + saved.get("id").asLong();
        db.update("update tasks set title='Changed' where department_id=1");
        db.update("delete from appointments where event_id=1 and account_id=2");
        assertEquals(204,save(leader,1,suffix,"Revised",null));
        assertEquals(409,save(leader,1,suffix,"Stale",null));
        var reopened = read(director).get("reports").get(0);
        assertEquals(preview,reopened.get("evidence"));
        assertEquals("Revised",reopened.get("duties").asString());
        assertArrayEquals(pdf,mvc.perform(get(PATH+suffix+"/file").session(director))
            .andReturn().getResponse().getContentAsByteArray());
        db.update("update events set archived=true where id=1");
        assertEquals(409,save(leader,1,suffix,"Late",null));
        assertFalse(read(leader).get("reports").get(0).get("editable").asBoolean());
    }

    @Test void readersAndAuthorsAreScoped() throws Exception {
        assertEquals(java.util.List.of("Overall","Registration","Media"),reportsService.missing(1).stream().map(ReportRepository.Scope::name).toList());
        assertEquals(403,save(leader,701,"","Wrong",null));
        assertEquals(201,save(leader,1,"","Setup",pdf));
        assertEquals(201,save(helper,701,"","Film",null));
        assertEquals(201,save(director,0,"","Overall",null));
        assertTrue(reportsService.missing(1).isEmpty());
        for (var who : new MockHttpSession[]{director,signIn("hicom"),helper}) {
            var reports = read(who).get("reports");
            assertEquals(3,reports.size());
            var overall = reports.get(2).get("evidence").toString();
            assertTrue(overall.contains("Badges") && overall.contains("Camera"));
            assertTrue(reports.toString().contains("Camera"));
            assertFalse(reports.toString().contains("External"));
        }
        String suffix = "/" + read(helper).get("reports").get(0).get("id").asLong();
        assertEquals(403,save(helper,1,suffix,"Other",null));
        for (var who : new MockHttpSession[]{signIn("student"),signIn("other")}) {
            assertEquals(403,status(get(PATH).session(who)));
            assertEquals(403,status(get(PATH+suffix+"/file").session(who)));
        }
        assertEquals(404,status(get("/api/events/2/reports"+suffix+"/file").session(signIn("other"))));
        db.update("update appointments set account_id=9 where event_id=1 and department_id=1 and role='LEADER'");
        assertEquals(403,save(helper,1,suffix,"Replacement",null));
        assertEquals(403,save(leader,1,suffix,"Removed",null));
    }
}
