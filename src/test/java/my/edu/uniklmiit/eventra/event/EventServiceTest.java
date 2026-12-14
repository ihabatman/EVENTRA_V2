package my.edu.uniklmiit.eventra.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EventServiceTest {
    @Autowired EventService events;
    @Autowired EventRepository eventRepository;
    @Autowired EventAssignmentRepository assignments;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;

    private CurrentUser director;
    private CurrentUser member;

    @BeforeEach
    void setup() {
        assignments.deleteAll();
        eventRepository.deleteAll();
        accounts.deleteAll();
        Account directorAccount = accounts.save(Account.active("director@example.test", "Program Director",
            passwords.encode("password"), false, AccountRole.PROGRAM_DIRECTOR));
        Account memberAccount = accounts.save(Account.active("member@example.test", "Committee Member",
            passwords.encode("password"), false, AccountRole.COMMITTEE_MEMBER));
        director = current(directorAccount);
        member = current(memberAccount);
    }

    @Test
    void programDirectorCreatesOnlyDraftAndReceivesAssignment() {
        EventSummary created = events.createDraft(
            new CreateEventCommand("Dean List Ceremony", "Multipurpose Hall", LocalDate.now().plusMonths(2)), director);

        assertThat(created.status()).isEqualTo(EventStatus.DRAFT);
        assertThat(created.publicId()).isNotBlank();
        assertThat(assignments.existsActiveAssignment(created.publicId(), director.publicId())).isTrue();
    }

    @Test
    void committeeMemberCannotCreateOrEnumerateUnassignedEvent() {
        EventSummary created = events.createDraft(
            new CreateEventCommand("Riang Raya", "Grand Hall", LocalDate.now().plusMonths(1)), director);

        assertThatThrownBy(() -> events.createDraft(
            new CreateEventCommand("Not Allowed", "Hall", LocalDate.now().plusDays(20)), member))
            .isInstanceOf(ApiProblemException.class);
        assertThat(events.findAssigned(member)).isEmpty();
        assertThatThrownBy(() -> events.getAssigned(created.publicId(), member))
            .isInstanceOf(ApiProblemException.class)
            .hasMessage("Event not found or unavailable.");
    }

    @Test
    void rejectsBlankAndOversizedValuesWithoutDatabaseWrite() {
        long before = eventRepository.count();
        assertThatThrownBy(() -> events.createDraft(
            new CreateEventCommand(" ", "x".repeat(151), null), director))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(eventRepository.count()).isEqualTo(before);
    }

    private CurrentUser current(Account account) {
        return new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
            account.getRoles(), account.isForcePasswordChange());
    }
}
