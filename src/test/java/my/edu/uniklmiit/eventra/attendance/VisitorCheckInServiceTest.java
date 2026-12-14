package my.edu.uniklmiit.eventra.attendance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;

import my.edu.uniklmiit.eventra.event.CreateEventCommand;
import my.edu.uniklmiit.eventra.event.EventService;
import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class VisitorCheckInServiceTest {
    @Autowired VisitorCheckInService checkIns;
    @Autowired VisitorQrRepository qrRepository;
    @Autowired VisitorSubmissionRepository submissions;
    @Autowired EventService events;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;

    @Test
    void usesOpaqueRawTokenButStoresOnlyHashAndCountsAnonymousSubmissions() {
        Account owner = accounts.save(Account.active("attendance.director@example.test", "Attendance Director",
            passwords.encode("password"), false, AccountRole.PROGRAM_DIRECTOR));
        CurrentUser director = current(owner);
        var event = events.createDraft(new CreateEventCommand("Visitor Event", "Hall",
            LocalDate.now().plusWeeks(2)), director);

        VisitorQrCreated created = checkIns.create(event.publicId(), Instant.now().minusSeconds(60),
            Instant.now().plusSeconds(3600), director);
        VisitorSubmissionView first = checkIns.submit(created.token(), "test-client-a");
        VisitorSubmissionView second = checkIns.submit(created.token(), "test-client-b");

        assertThat(created.token()).hasSizeGreaterThan(30);
        assertThat(qrRepository.findByPublicId(created.publicId()).orElseThrow().getTokenHash())
            .isNotEqualTo(created.token()).hasSize(64);
        assertThat(first.eventName()).isEqualTo("Visitor Event");
        assertThat(second.label()).isEqualTo("Visitor QR check-in submissions");
        assertThat(submissions.count()).isEqualTo(2);
    }

    @Test
    void rejectsClosedOrInvalidTokensWithoutEventDisclosure() {
        assertThatThrownBy(() -> checkIns.submit("invalid-public-token", "test-client"))
            .isInstanceOf(ApiProblemException.class)
            .hasMessage("This check-in link is invalid or unavailable.");
    }

    private CurrentUser current(Account account) {
        return new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
            account.getRoles(), account.isForcePasswordChange());
    }
}
