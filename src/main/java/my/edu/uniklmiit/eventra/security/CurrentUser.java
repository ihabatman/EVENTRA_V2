package my.edu.uniklmiit.eventra.security;

import java.util.Set;

import my.edu.uniklmiit.eventra.identity.AccountRole;

public record CurrentUser(
    String publicId,
    String email,
    String displayName,
    Set<AccountRole> roles,
    boolean forcePasswordChange
) {}
