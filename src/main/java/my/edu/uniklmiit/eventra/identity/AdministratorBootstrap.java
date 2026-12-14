package my.edu.uniklmiit.eventra.identity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdministratorBootstrap implements ApplicationRunner {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final String email;
    private final String password;
    private final String displayName;

    public AdministratorBootstrap(AccountRepository accounts, PasswordEncoder passwords,
            @Value("${eventra.bootstrap.email:}") String email,
            @Value("${eventra.bootstrap.password:}") String password,
            @Value("${eventra.bootstrap.display-name:Technical Administrator}") String displayName) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (accounts.count() == 0 && !email.isBlank() && !password.isBlank()) {
            accounts.save(Account.active(email, displayName, passwords.encode(password), true,
                AccountRole.SYSTEM_ADMIN));
        }
    }
}
