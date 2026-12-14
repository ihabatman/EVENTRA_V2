package my.edu.uniklmiit.eventra.proposal;

import java.util.List;

import jakarta.validation.Valid;
import my.edu.uniklmiit.eventra.security.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events/{eventId}/proposal")
public class ProposalController {
    private final ProposalService proposals;
    private final CurrentUserService currentUsers;

    public ProposalController(ProposalService proposals, CurrentUserService currentUsers) {
        this.proposals = proposals; this.currentUsers = currentUsers;
    }

    @GetMapping
    ProposalDraft draft(@PathVariable String eventId, Authentication authentication) {
        return proposals.getDraft(eventId, currentUsers.require(authentication));
    }

    @PutMapping
    ProposalDraft save(@PathVariable String eventId, @Valid @RequestBody SaveProposalRequest request,
                       Authentication authentication) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("The end date must not be before the start date.");
        }
        return proposals.saveDraft(eventId, request.toCommand(), currentUsers.require(authentication));
    }

    @PostMapping("/submissions")
    ProposalRevisionView submit(@PathVariable String eventId, Authentication authentication) {
        return proposals.submit(eventId, currentUsers.require(authentication));
    }

    @GetMapping("/revisions")
    List<ProposalRevisionView> revisions(@PathVariable String eventId, Authentication authentication) {
        return proposals.revisions(eventId, currentUsers.require(authentication));
    }
}
