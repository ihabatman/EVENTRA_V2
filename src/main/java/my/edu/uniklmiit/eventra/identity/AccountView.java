package my.edu.uniklmiit.eventra.identity;
import java.util.Set;
public record AccountView(String publicId,String email,String displayName,AccountStatus status,Set<AccountRole> roles,boolean forcePasswordChange){static AccountView from(Account a){return new AccountView(a.getPublicId(),a.getEmail(),a.getDisplayName(),a.getStatus(),a.getRoles(),a.isForcePasswordChange());}}
