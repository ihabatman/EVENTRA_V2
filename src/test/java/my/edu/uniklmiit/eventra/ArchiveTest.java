package my.edu.uniklmiit.eventra;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.PlatformTransactionManager;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class ArchiveTest extends Scenario {
    @MockitoBean Clock clock;
    @Autowired ReportService reports;
    static final String URL = "/api/events/1/";
    static final String BOTH = "{\"acknowledgedMissing\":[0,1]}";
    static final String NONE = "{\"acknowledgedMissing\":[]}";

    @BeforeEach void finished() {
        when(clock.instant()).thenReturn(Instant.parse("2027-02-16T16:00:00Z"));
    }

    void preview(String expected) throws Exception {
        var response = mvc.perform(get(URL+"completion").session(signIn("director"))).andReturn().getResponse();
        assertEquals(200,response.getStatus());
        assertEquals(json.readTree(expected),json.readTree(response.getContentAsString()));
    }

    void report(long actor, long scope) {
        reports.save(actor,A,null,new ReportService.Input(scope,"Setup","Done","Time","Early",null),null);
    }

    @Autowired PlatformTransactionManager transactions;
    @Autowired ArchiveService archive;

    @Test
    @Transactional(propagation=Propagation.NOT_SUPPORTED)
    void writesQueuedBehindCompletion() throws Exception {
        db.update("""
            insert into events(id,name,start_date,end_date,venue,description)
            values(-707,'Archive race','2027-01-01','2027-01-02','Hall','Test')
            """);
        String url = "/api/events/-707/";
        try (var pool = Executors.newFixedThreadPool(2)) {
            db.update("insert into appointments(event_id,account_id,role) values(-707,1,'DIRECTOR')");
            var transaction = transactions.getTransaction(TransactionDefinition.withDefaults());
            try {
                archive.complete(1,-707,java.util.List.of(0L));
                var late = pool.submit(() -> submit("director",url+"departments","{\"name\":\"Late\"}"));
                var repeat = pool.submit(() -> submit("director",url+"complete","{\"acknowledgedMissing\":[0]}"));
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
                while (db.queryForList("show full processlist").stream().filter(row ->
                        String.valueOf(row.get("Info")).startsWith("select id from events where id=-707")).count() < 2) {
                    if (System.nanoTime() > deadline) fail("Both writes must wait for the event");
                    Thread.sleep(20);
                }
                transactions.commit(transaction);
                assertEquals(403,late.get(5,TimeUnit.SECONDS));
                assertEquals(409,repeat.get(5,TimeUnit.SECONDS));
                assertEquals(0,db.queryForObject("select count(*) from departments where event_id=-707",Integer.class));
            } finally {
                if (!transaction.isCompleted()) transactions.rollback(transaction);
            }
        } finally {
            db.update("delete from departments where event_id=-707");
            db.update("delete from appointments where event_id=-707");
            db.update("delete from events where id=-707");
        }
    }

    @Test void replacedMissingScopeWithSameName() throws Exception {
        report(8,1);
        preview("[{\"id\":0,\"name\":\"Overall\"}]");
        assertEquals(201,submit("director",URL+"departments","{\"name\":\"Overall\"}"));
        report(1,0);
        assertEquals(409,submit("director",URL+"complete","{\"acknowledgedMissing\":[0]}"));
        assertFalse(db.queryForObject("select archived from events where id=1",Boolean.class));
    }

    @Test void archiveOnce() throws Exception {
        preview("[{\"id\":0,\"name\":\"Overall\"},{\"id\":1,\"name\":\"Registration\"}]");
        report(8,1);
        preview("[{\"id\":0,\"name\":\"Overall\"}]");
        assertEquals(409,submit("director",URL+"complete",BOTH));
        report(1,0);
        preview("[]");
        var original = db.queryForObject("select content from proposals where event_id=1",byte[].class);
        assertEquals(204,submit("director",URL+"complete",NONE));
        assertEquals(409,submit("director",URL+"complete",NONE));
        var director = signIn("director");
        var events = json.readTree(mvc.perform(get("/api/events").session(director)).andReturn().getResponse().getContentAsString());
        assertEquals(2,events.size());
        assertTrue(events.get(0).get("archived").asBoolean());
        assertTrue(events.get(1).get("archived").asBoolean());
        assertEquals(1,db.queryForObject("select count(*) from events where archived and id=1",Integer.class));
        assertArrayEquals(original,mvc.perform(get(URL+"proposal").session(director)).andReturn().getResponse().getContentAsByteArray());
        assertEquals(403,status(get(URL+"proposal").session(signIn("leader"))));
        assertEquals(403,open(signIn("other"),A));
        assertEquals(403,submit("director",URL+"departments","{\"name\":\"Late\"}"));
        var page = reports.list(1,A);
        assertEquals(2,page.reports().size());
        assertTrue(page.drafts().isEmpty());
        assertFalse(page.reports().getFirst().editable());
    }

    @Test void warningAndAccess() throws Exception {
        when(clock.instant()).thenReturn(Instant.parse("2027-02-16T15:59:59Z"));
        assertEquals(409,submit("director",URL+"complete",BOTH));
        finished();
        for (String actor : new String[]{"other","hicom","leader"}) {
            assertEquals(403,status(get(URL+"completion").session(signIn(actor))));
            assertEquals(403,submit(actor,URL+"complete",BOTH));
        }
        report(1,0);
        preview("[{\"id\":1,\"name\":\"Registration\"}]");
        assertEquals(409,submit("director",URL+"complete",NONE));
        assertEquals(204,submit("director",URL+"complete","{\"acknowledgedMissing\":[1]}"));
    }
}
