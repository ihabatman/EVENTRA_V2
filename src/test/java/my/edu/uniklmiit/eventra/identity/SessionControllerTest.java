package my.edu.uniklmiit.eventra.identity;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import my.edu.uniklmiit.eventra.event.EventAssignmentRepository;
import my.edu.uniklmiit.eventra.event.EventRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SessionControllerTest {

    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;
    @Autowired EventAssignmentRepository assignments;
    @Autowired EventRepository events;

    @BeforeEach
    void resetAccounts() {
        assignments.deleteAll();
        events.deleteAll();
        accounts.deleteAll();
        accounts.save(Account.active(
            "admin@example.test",
            "Prototype Admin",
            passwords.encode("StrongPassword123!"),
            true,
            AccountRole.SYSTEM_ADMIN
        ));
        accounts.save(Account.inactive(
            "inactive@example.test",
            "Inactive User",
            passwords.encode("StrongPassword123!"),
            AccountRole.COMMITTEE_MEMBER
        ));
    }

    @Test
    void validLoginCreatesSessionWithoutExposingPasswordData() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/session").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"admin@example.test","password":"StrongPassword123!"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.displayName").value("Prototype Admin"))
            .andExpect(jsonPath("$.roles[0]").value("SYSTEM_ADMIN"))
            .andExpect(jsonPath("$.forcePasswordChange").value(true))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();

        mvc.perform(get("/api/v1/session").session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("admin@example.test"));
    }

    @Test
    void invalidAndInactiveCredentialsUseSameSafeResponse() throws Exception {
        String unknown = loginBody("unknown@example.test", "wrong");
        String inactive = loginBody("inactive@example.test", "StrongPassword123!");

        mvc.perform(post("/api/v1/session").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(unknown))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("invalid_credentials"));
        mvc.perform(post("/api/v1/session").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(inactive))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("invalid_credentials"));
    }

    @Test
    void loginRequiresCsrfAndValidFields() throws Exception {
        mvc.perform(post("/api/v1/session").contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("admin@example.test", "StrongPassword123!")))
            .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/session").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("validation_failed"))
            .andExpect(jsonPath("$.fieldErrors.email").exists())
            .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void logoutEndsTheAuthenticatedSession() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/session").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("admin@example.test", "StrongPassword123!")))
            .andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(delete("/api/v1/session").with(csrf()).session(session))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/session").session(session))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void deactivatedAccountCannotContinueUsingAnExistingSession() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/session").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("admin@example.test", "StrongPassword123!")))
            .andExpect(status().isOk())
            .andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
        var account = accounts.findByEmailIgnoreCase("admin@example.test").orElseThrow();
        account.deactivate();
        accounts.saveAndFlush(account);

        mvc.perform(get("/api/v1/session").session(session))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("authentication_required"));
    }

    private String loginBody(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }
}
