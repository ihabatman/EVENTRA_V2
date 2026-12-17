package my.edu.uniklmiit.eventra;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint.NONE)
abstract class Scenario {
    static final long A = 1, B = 2, C = 3;
    static final String DOMAIN = "@s.unikl.edu.my";
    final String password = System.getenv("EVENTRA_DEMO_PASSWORD");
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper json;

    @DynamicPropertySource
    static void testDatabase(DynamicPropertyRegistry registry) {
        String url = System.getenv("EVENTRA_TEST_DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/]+/eventra30_test([?].*)?")) {
            throw new IllegalStateException("Set EVENTRA_TEST_DB_URL to the isolated eventra30_test schema");
        }
        registry.add("spring.datasource.url", () -> url);
    }

    @BeforeEach
    void verifySchema() {
        assertEquals("eventra30_test", db.queryForObject("select database()", String.class));
    }

    int status(RequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    int login(MockHttpSession session, String email, String secret) throws Exception {
        return status(post("/api/login").session(session).with(csrf())
            .param("email", email).param("password", secret));
    }

    MockHttpSession signIn(String account) throws Exception {
        var session = new MockHttpSession();
        String original = session.getId();
        assertEquals(204, login(session, account + DOMAIN, password));
        assertFalse(original.equals(session.getId()), "Session must rotate");
        return session;
    }

    int submit(String actor, String path, String body) throws Exception {
        return status(post(path).session(signIn(actor)).with(csrf()).contentType("application/json").content(body));
    }

    int remove(String actor, String path) throws Exception {
        return status(delete(path).session(signIn(actor)).with(csrf()));
    }

    int open(MockHttpSession session, long event) throws Exception {
        var request = get("/api/events/" + event);
        if (!session.isInvalid()) request.session(session);
        return status(request);
    }
}
