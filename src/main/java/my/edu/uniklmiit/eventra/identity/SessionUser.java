package my.edu.uniklmiit.eventra.identity;

import java.util.Set;

public record SessionUser(
    String publicId,
    String email,
    String displayName,
    Set<AccountRole> roles,
    boolean forcePasswordChange
) {
    static SessionUser from(Account account) {
        return new SessionUser(account.getPublicId(), account.getEmail(), account.getDisplayName(),
            account.getRoles(), account.isForcePasswordChange());
    }
}
