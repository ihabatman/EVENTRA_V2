package my.edu.uniklmiit.eventra;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import static my.edu.uniklmiit.eventra.TaskTest.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class ProgressTest extends Scenario {
    String createTask(String supporters, boolean items) throws Exception {
        String input = body("High","[8]",supporters);
        if (!items) input = input.replace("[\"Print\",\"Sort\"]","[]");
        return createTask(input);
    }

    String createTask(String input) throws Exception {
        var result = mvc.perform(post(PATH).session(signIn("director")).with(csrf())
            .contentType("application/json").content(input)).andReturn().getResponse();
        assertEquals(201,result.getStatus());
        return PATH + "/" + result.getContentAsString();
    }

    JsonNode read(String actor, String path) throws Exception {
        var response = mvc.perform(get(path).session(signIn(actor))).andReturn().getResponse();
        assertEquals(200,response.getStatus());
        return json.readTree(response.getContentAsString());
    }

    int change(String actor, String path, String input) throws Exception {
        return status(patch(path).session(signIn(actor)).with(csrf()).contentType("application/json").content(input));
    }

    void tickBoth(String path) throws Exception {
        for (int item : new int[]{1,2})
            assertEquals(204,change("student",path+"/progress","{\"item\":"+item+",\"checked\":true}"));
    }

    @Test void earlyOrWrongActor() throws Exception {
        String path = createTask("[2]",true);
        assertEquals(409,submit("leader",path+"/complete",""));
        assertEquals(400,change("leader",path+"/progress","{\"status\":\"Completed\"}"));
        assertEquals(403,change("director",path+"/progress","{\"comment\":\"test\"}"));
        assertEquals(1,read("leader",path+"/history").size());
        tickBoth(path);
        assertEquals(403,submit("student",path+"/complete",""));
        assertEquals(3,read("leader",path+"/history").size());
        assertEquals("Open",read("leader",path).get("status").asString());
    }

    @Test void duplicateLabelsIncludePosition() throws Exception {
        String path = createTask(body("High","[8]","[2]").replace("Sort","Print\",\"Print (item 1)"));
        tickBoth(path);
        assertEquals(204,change("student",path+"/progress","{\"item\":3,\"checked\":true}"));
        var history = read("leader",path+"/history");
        assertEquals("Checked 1. Print",history.get(1).get("details").asString());
        assertEquals("Checked 2. Print",history.get(2).get("details").asString());
        assertEquals("Checked 3. Print (item 1)",history.get(3).get("details").asString());
    }

    @Test void lastTick() throws Exception {
        String path = createTask("[2]",true);
        assertEquals(204,change("student",path+"/progress","{\"status\":\"In progress\"}"));
        tickBoth(path);
        var task = read("leader",path);
        assertEquals("In progress",task.get("status").asString());
        assertEquals("[1,2]",task.get("checked").toString());
        assertEquals(204,submit("leader",path+"/complete",""));
        assertEquals("Completed",read("student",path).get("status").asString());
        assertEquals(409,change("leader",path+"/progress","{\"status\":\"Open\"}"));
    }

    @Test void noChecklist() throws Exception {
        String path = createTask("[]",false);
        assertEquals(204,submit("leader",path+"/complete",""));
        assertEquals("Completed",read("leader",path).get("status").asString());
    }

    @Test void orderedChanges() throws Exception {
        String path = createTask("[]",true);
        assertEquals(204,change("hicom",path,versioned(body("Low","[8]","[2]").replace("02-14","02-15"),read("hicom",path))));
        assertEquals(204,change("leader",path+"/progress","{\"status\":\"In progress\"}"));
        tickBoth(path);
        assertEquals(204,change("student",path+"/progress","{\"comment\":\"Ready\"}"));
        assertEquals(204,submit("leader",path+"/complete",""));
        String[] actors = {"director","hicom","leader","student","student","student","leader"};
        String[] details = {"Created Badges. PIC #8. Deadline 2027-02-14. Priority High. Supporters []",
            "Deadline 2027-02-14 to 2027-02-15. Priority High to Low. Supporters [] to [2]",
            "Status changed to In progress","Checked Print","Checked Sort","Comment: Ready","Completed"};
        var history = read("leader",path+"/history");
        assertEquals(details.length,history.size());
        Instant previous = Instant.EPOCH;
        for (int i=0;i<details.length;i++) {
            var entry = history.get(i);
            assertEquals(actors[i]+DOMAIN,entry.get("actor").asString());
            assertEquals(details[i],entry.get("details").asString());
            Instant time = Instant.parse(entry.get("timestamp").asString());
            assertFalse(time.isBefore(previous));
            previous = time;
        }
        for (String actor : new String[]{"director","hicom","student"})
            assertEquals(history,read(actor,path+"/history"));
        assertEquals(403,status(get(path+"/history").session(signIn("other"))));
    }

    @Test void departmentScope() throws Exception {
        String root = "/api/events/1/departments";
        assertEquals(201,submit("director",root,"{\"name\":\"Logistics\"}"));
        long id = db.queryForObject("select id from departments where event_id=1 and name='Logistics'",Long.class);
        String dept = root + "/" + id;
        assertTrue(read("director",root).toString().contains("Logistics"));
        assertFalse(read("other","/api/events/2/departments").toString().contains("Logistics"));
        assertEquals(201,submit("director",dept+"/leader","{\"accountId\":10}"));
        assertEquals(201,submit("hicom",dept+"/members","{\"accountId\":2}"));
        assertEquals(201,submit("candidate",dept+"/members","{\"accountId\":9}"));
        assertEquals(201,submit("candidate",dept+"/tasks",body("High","[10]","[2,9]")));
        String path = dept + "/tasks/" + read("director",dept+"/tasks").get(0).get("id").asLong();
        var task = read("helper",path);
        assertEquals(10,task.get("pic").asLong());
        assertEquals("[2,9]",task.get("supporters").toString());
        assertEquals("High",task.get("priority").asString());
        assertEquals("[\"Print\",\"Sort\"]",task.get("checklist").toString());
        for (String actor : new String[]{"director","hicom","candidate","student","helper"})
            assertEquals(1,read(actor,path+"/history").size());
        for (String actor : new String[]{"leader","other"})
            assertEquals(403,status(get(path+"/history").session(signIn(actor))));
        var session = signIn("student");
        assertEquals(204,remove("candidate",dept+"/members/2"));
        assertEquals(403,status(get(path+"/history").session(session)));
        assertEquals(403,status(patch(path+"/progress").session(session).with(csrf())
            .contentType("application/json").content("{\"comment\":\"test\"}")));
        assertEquals(2,read("director",path+"/history").size());
    }

    @Test void otherTask() throws Exception {
        String path = createTask("[]",true);
        createTask("[2]",true);
        assertEquals(403,status(get(path+"/history").session(signIn("student"))));
        assertEquals(403,change("student",path+"/progress","{\"comment\":\"test\"}"));
        assertEquals(1,read("leader",path+"/history").size());
        assertEquals("Open",read("leader",path).get("status").asString());
        db.update("update events set archived=true where id=1");
        assertEquals(403,change("leader",path+"/progress","{\"comment\":\"test\"}"));
    }
}
