package my.edu.uniklmiit.eventra.proposal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import my.edu.uniklmiit.eventra.event.CreateEventCommand;
import my.edu.uniklmiit.eventra.event.EventAssignmentRepository;
import my.edu.uniklmiit.eventra.event.EventRepository;
import my.edu.uniklmiit.eventra.event.EventService;
import my.edu.uniklmiit.eventra.event.EventSummary;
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
class ProposalServiceTest {
    @Autowired ProposalService proposals;
    @Autowired ProposalRevisionRepository revisions;
    @Autowired ProposalRepository proposalRepository;
    @Autowired EventService eventService;
    @Autowired EventAssignmentRepository assignments;
    @Autowired EventRepository events;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;

    private CurrentUser director;
    private CurrentUser outsider;
    private EventSummary event;

    @BeforeEach
    void setup() {
        revisions.deleteAll();
        proposalRepository.deleteAll();
        assignments.deleteAll();
        events.deleteAll();
        accounts.deleteAll();
        Account owner = accounts.save(Account.active("proposal.director@example.test", "Proposal Director",
            passwords.encode("password"), false, AccountRole.PROGRAM_DIRECTOR));
        Account other = accounts.save(Account.active("proposal.member@example.test", "Other Member",
            passwords.encode("password"), false, AccountRole.COMMITTEE_MEMBER));
        director = current(owner);
        outsider = current(other);
        event = eventService.createDraft(new CreateEventCommand("Dean List", "Hall",
            LocalDate.now().plusMonths(2)), director);
    }

    @Test
    void savesDraftAndCreatesImmutableSequentialRevisions() {
        ProposalDraft first = proposals.saveDraft(event.publicId(), command("First objective", 120), director);
        ProposalRevisionView revisionOne = proposals.submit(event.publicId(), director);
        proposals.saveDraft(event.publicId(), command("Updated objective", 150), director);
        ProposalRevisionView revisionTwo = proposals.submit(event.publicId(), director);

        assertThat(first.title()).isEqualTo("Dean List Proposal");
        assertThat(revisionOne.revisionNumber()).isEqualTo(1);
        assertThat(revisionOne.objectives()).isEqualTo("First objective");
        assertThat(revisionTwo.revisionNumber()).isEqualTo(2);
        assertThat(revisionTwo.objectives()).isEqualTo("Updated objective");
        assertThat(proposals.revisions(event.publicId(), director)).hasSize(2);
    }

    @Test
    void rejectsRepeatedUnchangedSubmission() {
        proposals.saveDraft(event.publicId(), command("Objective", 120), director);
        proposals.submit(event.publicId(), director);

        assertThatThrownBy(() -> proposals.submit(event.publicId(), director))
            .isInstanceOf(ApiProblemException.class)
            .hasMessage("Change the proposal draft before submitting another revision.");
        assertThat(revisions.count()).isEqualTo(1);
    }

    @Test
    void unassignedUserCannotReadOrChangeProposal() {
        proposals.saveDraft(event.publicId(), command("Objective", 120), director);
        assertThatThrownBy(() -> proposals.getDraft(event.publicId(), outsider))
            .isInstanceOf(ApiProblemException.class)
            .hasMessage("Event not found or unavailable.");
        assertThatThrownBy(() -> proposals.saveDraft(event.publicId(), command("Changed", 120), outsider))
            .isInstanceOf(ApiProblemException.class);
    }

    private SaveProposalCommand command(String objectives, int attendance) {
        return new SaveProposalCommand("Dean List Proposal", objectives, LocalDate.now().plusMonths(2),
            LocalDate.now().plusMonths(2).plusDays(1), "Hall", attendance, "Registration and ceremony",
            "Academic committee", "RM 2,500", null, null);
    }

    private CurrentUser current(Account account) {
        return new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
            account.getRoles(), account.isForcePasswordChange());
    }
}
