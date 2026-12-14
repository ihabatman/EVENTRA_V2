package my.edu.uniklmiit.eventra.knowledge;
import java.util.List;import jakarta.validation.Valid;import jakarta.validation.constraints.NotBlank;import my.edu.uniklmiit.eventra.security.CurrentUserService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController@RequestMapping("/api/v1/events/{eventId}/guide-change-proposals")public class GuideChangeProposalController{
 private final GuideChangeProposalService proposals;private final CurrentUserService users;public GuideChangeProposalController(GuideChangeProposalService p,CurrentUserService u){proposals=p;users=u;}
 @PostMapping GuideChangeProposalView create(@PathVariable String eventId,@Valid@RequestBody ProposalRequest r,Authentication a){return proposals.propose(eventId,r.sourceReportId(),r.proposedContent(),r.reason(),users.require(a));}
 @GetMapping List<GuideChangeProposalView> list(@PathVariable String eventId,Authentication a){return proposals.list(eventId,users.require(a));}
 public record ProposalRequest(@NotBlank String sourceReportId,@NotBlank String proposedContent,@NotBlank String reason){}
}
