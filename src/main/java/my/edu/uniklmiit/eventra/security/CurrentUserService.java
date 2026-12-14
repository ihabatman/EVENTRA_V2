package my.edu.uniklmiit.eventra.security;

import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final AccountRepository accounts;

    public CurrentUserService(AccountRepository accounts) { this.accounts = accounts; }

    public CurrentUser require(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ApiProblemException(HttpStatus.UNAUTHORIZED, "authentication_required", "Sign in to continue.");
        }
        return accounts.findByEmailIgnoreCase(authentication.getName())
            .filter(my.edu.uniklmiit.eventra.identity.Account::isActive)
            .map(account -> new CurrentUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
                account.getRoles(), account.isForcePasswordChange()))
            .orElseThrow(() -> new ApiProblemException(HttpStatus.UNAUTHORIZED,
                "authentication_required", "Sign in to continue."));
    }
}
