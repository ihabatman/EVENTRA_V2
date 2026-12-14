package my.edu.uniklmiit.eventra.committee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import my.edu.uniklmiit.eventra.event.CreateEventCommand;
import my.edu.uniklmiit.eventra.event.EventService;
import my.edu.uniklmiit.eventra.event.EventSummary;
import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import my.edu.uniklmiit.eventra.task.CreateTaskCommand;
import my.edu.uniklmiit.eventra.task.TaskPriority;
import my.edu.uniklmiit.eventra.task.TaskService;
import my.edu.uniklmiit.eventra.task.TaskStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CommitteeTaskServiceTest {
    @Autowired CommitteeService committees;
    @Autowired TaskService tasks;
    @Autowired EventService events;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;

    private CurrentUser director;
    private CurrentUser leader;
    private Account leaderAccount;
    private Account memberAccount;
    private EventSummary event;

    @BeforeAll
    void setup() {
        Account directorAccount = accounts.save(Account.active("committee.director@example.test", "Director",
            passwords.encode("password"), false, AccountRole.PROGRAM_DIRECTOR));
        leaderAccount = accounts.save(Account.active("leader@example.test", "Logistics Leader",
            passwords.encode("password"), false, AccountRole.DEPARTMENT_LEADER));
        memberAccount = accounts.save(Account.active("member.task@example.test", "Task Member",
            passwords.encode("password"), false, AccountRole.COMMITTEE_MEMBER));
        director = current(directorAccount);
        leader = current(leaderAccount);
        event = events.createDraft(new CreateEventCommand("Committee Test Event", "Hall",
            LocalDate.now().plusMonths(2)), director);
    }

    @Test
    void appliesIndependentTemplateAndEnforcesDepartmentAppointments() {
        List<DepartmentView> departments = committees.applyDefaultTemplate(event.publicId(), director);
        DepartmentView logistics = departments.stream().filter(item -> item.name().equals("Logistics")).findFirst().orElseThrow();
        committees.appointDepartmentLeader(event.publicId(), logistics.publicId(), leaderAccount.getPublicId(), director);
        committees.assignCommitteeMember(event.publicId(), logistics.publicId(), memberAccount.getPublicId(), leader);

        assertThat(committees.departments(event.publicId(), director)).hasSize(3);
        assertThat(committees.members(event.publicId(), logistics.publicId(), director))
            .extracting(CommitteeMemberView::role)
            .contains(AccountRole.DEPARTMENT_LEADER, AccountRole.COMMITTEE_MEMBER);

        DepartmentView protocol = departments.stream().filter(item -> item.name().equals("Protocol")).findFirst().orElseThrow();
        assertThatThrownBy(() -> committees.assignCommitteeMember(event.publicId(), protocol.publicId(),
            memberAccount.getPublicId(), leader)).isInstanceOf(ApiProblemException.class);
    }

    @Test
    void createsOneAccountableTaskAndAppendsStatusHistory() {
        DepartmentView logistics = committees.applyDefaultTemplate(event.publicId(), director).stream()
            .filter(item -> item.name().equals("Logistics")).findFirst().orElseThrow();
        committees.appointDepartmentLeader(event.publicId(), logistics.publicId(), leaderAccount.getPublicId(), director);
        committees.assignCommitteeMember(event.publicId(), logistics.publicId(), memberAccount.getPublicId(), leader);

        var task = tasks.create(event.publicId(), logistics.publicId(), new CreateTaskCommand(
            "Prepare venue", "Confirm layout and equipment", LocalDate.now().plusWeeks(3), TaskPriority.HIGH,
            memberAccount.getPublicId(), List.of(leaderAccount.getPublicId())), leader);
        var updated = tasks.changeStatus(event.publicId(), task.publicId(), TaskStatus.IN_PROGRESS, current(memberAccount));

        assertThat(updated.accountableAssigneeName()).isEqualTo("Task Member");
        assertThat(updated.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(tasks.history(event.publicId(), task.publicId(), current(memberAccount))).hasSize(2);
    }

    @Test
    void programDirectorCreatesAndRemovesAnEmptyDepartment() {
        EventSummary customEvent = events.createDraft(new CreateEventCommand("Custom Department Event", "Studio",
            LocalDate.now().plusMonths(3)), director);
        DepartmentView media = committees.createDepartment(customEvent.publicId(), "Media", director);

        assertThat(committees.departments(customEvent.publicId(), director)).extracting(DepartmentView::name).contains("Media");

        committees.removeDepartment(customEvent.publicId(), media.publicId(), director);

        assertThat(committees.departments(customEvent.publicId(), director)).extracting(DepartmentView::name).doesNotContain("Media");
    }

    @Test
    void rejectsDuplicateNamesAndRemovalWhenDepartmentHasMembers() {
        EventSummary protectedEvent = events.createDraft(new CreateEventCommand("Protected Department Event", "Lab",
            LocalDate.now().plusMonths(4)), director);
        DepartmentView technical = committees.createDepartment(protectedEvent.publicId(), "Technical", director);
        committees.appointDepartmentLeader(protectedEvent.publicId(), technical.publicId(), leaderAccount.getPublicId(), director);

        assertThatThrownBy(() -> committees.createDepartment(protectedEvent.publicId(), " technical ", director))
            .isInstanceOf(ApiProblemException.class)
            .hasMessageContaining("already exists");
        assertThatThrownBy(() -> committees.removeDepartment(protectedEvent.publicId(), technical.publicId(), director))
            .isInstanceOf(ApiProblemException.class)
            .hasMessageContaining("members or tasks");
        assertThatThrownBy(() -> committees.createDepartment(protectedEvent.publicId(), "Welfare", leader))
            .isInstanceOf(ApiProblemException.class)
            .hasMessageContaining("Only the Program Director");
    }

    private CurrentUser current(Account account) {
        return new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
            account.getRoles(), account.isForcePasswordChange());
    }
}
