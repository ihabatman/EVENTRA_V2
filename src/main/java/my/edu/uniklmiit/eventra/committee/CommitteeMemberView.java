package my.edu.uniklmiit.eventra.committee;
import my.edu.uniklmiit.eventra.identity.AccountRole;
public record CommitteeMemberView(String accountPublicId,String displayName,AccountRole role){static CommitteeMemberView from(CommitteeMembership m){return new CommitteeMemberView(m.getAccount().getPublicId(),m.getAccount().getDisplayName(),m.getRole());}}
