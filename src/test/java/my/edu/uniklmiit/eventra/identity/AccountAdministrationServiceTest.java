package my.edu.uniklmiit.eventra.identity;

import static org.assertj.core.api.Assertions.*;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest @ActiveProfiles("test")
class AccountAdministrationServiceTest {
    @Autowired AccountAdministrationService service;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder passwords;

    @Test void administratorCreatesOperationalAccountWithForcedPasswordChange() {
        var admin = accounts.save(Account.active("admin.create@example.test", "Administrator", passwords.encode("secret"), false, AccountRole.SYSTEM_ADMIN));
        var created = service.create(new CreateAccountCommand("director.create@example.test", "Program Director", "Temporary123!", AccountRole.PROGRAM_DIRECTOR), current(admin));
        assertThat(created.roles()).containsExactly(AccountRole.PROGRAM_DIRECTOR);
        assertThat(created.forcePasswordChange()).isTrue();
        assertThat(accounts.findByEmailIgnoreCase(created.email()).orElseThrow().getPasswordHash()).doesNotContain("Temporary123!");
    }

    @Test void nonAdministratorCannotCreateAccounts() {
        var member = accounts.save(Account.active("member.create@example.test", "Member", passwords.encode("secret"), false, AccountRole.COMMITTEE_MEMBER));
        assertThatThrownBy(() -> service.create(new CreateAccountCommand("other@example.test", "Other", "Temporary123!", AccountRole.COMMITTEE_MEMBER), current(member)))
            .isInstanceOf(ApiProblemException.class);
    }

    @Test void administratorDeactivatesAnotherAccountWithoutDeletingItsRecord() {
        var admin = accounts.save(Account.active("admin.deactivate@example.test", "Administrator", passwords.encode("secret"), false, AccountRole.SYSTEM_ADMIN));
        var director = accounts.save(Account.active("director.deactivate@example.test", "Director", passwords.encode("secret"), false, AccountRole.PROGRAM_DIRECTOR));

        var deactivated = service.deactivate(director.getPublicId(), current(admin));

        assertThat(deactivated.status()).isEqualTo(AccountStatus.INACTIVE);
        assertThat(accounts.findByPublicId(director.getPublicId())).get().extracting(Account::isActive).isEqualTo(false);
    }

    @Test void administratorCannotDeactivateOwnAccount() {
        var admin = accounts.save(Account.active("admin.self@example.test", "Administrator", passwords.encode("secret"), false, AccountRole.SYSTEM_ADMIN));

        assertThatThrownBy(() -> service.deactivate(admin.getPublicId(), current(admin)))
            .isInstanceOf(ApiProblemException.class)
            .hasMessageContaining("own account");
    }

    private CurrentUser current(Account account) { return new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(), account.getRoles(), account.isForcePasswordChange()); }
}
