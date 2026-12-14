package my.edu.uniklmiit.eventra.proposal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

import my.edu.uniklmiit.eventra.event.Event;
import my.edu.uniklmiit.eventra.event.EventRepository;
import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProposalService {
    private final ProposalRepository proposals;
    private final ProposalRevisionRepository revisions;
    private final EventRepository events;
    private final AccountRepository accounts;

    public ProposalService(ProposalRepository proposals, ProposalRevisionRepository revisions,
                           EventRepository events, AccountRepository accounts) {
        this.proposals = proposals; this.revisions = revisions; this.events = events; this.accounts = accounts;
    }

    @Transactional
    public ProposalDraft saveDraft(String eventId, SaveProposalCommand command, CurrentUser user) {
        requireDirector(user);
        Event event = requireEvent(eventId, user);
        validate(command);
        var actor = accounts.findByEmailIgnoreCase(user.email()).orElseThrow();
        Proposal proposal = proposals.findByEventPublicId(eventId).orElseGet(() -> new Proposal(event, command, actor));
        if (proposal.getId() != null) proposal.update(command, actor);
        return ProposalDraft.from(proposals.save(proposal));
    }

    @Transactional(readOnly = true)
    public ProposalDraft getDraft(String eventId, CurrentUser user) {
        requireEvent(eventId, user);
        return proposals.findByEventPublicId(eventId).map(ProposalDraft::from)
            .orElseThrow(() -> new ApiProblemException(HttpStatus.NOT_FOUND, "not_found", "No proposal draft exists yet."));
    }

    @Transactional
    public ProposalRevisionView submit(String eventId, CurrentUser user) {
        requireDirector(user);
        requireEvent(eventId, user);
        Proposal proposal = proposals.findByEventPublicIdForUpdate(eventId)
            .orElseThrow(() -> new ApiProblemException(HttpStatus.BAD_REQUEST, "proposal_missing", "Save the proposal draft before submitting."));
        String hash = fingerprint(proposal);
        var latest = revisions.findTopByProposalIdOrderByRevisionNumberDesc(proposal.getId());
        if (latest.map(ProposalRevision::getContentHash).filter(hash::equals).isPresent()) {
            throw new ApiProblemException(HttpStatus.CONFLICT, "proposal_unchanged",
                "Change the proposal draft before submitting another revision.");
        }
        int number = latest.map(value -> value.getRevisionNumber() + 1).orElse(1);
        var actor = accounts.findByEmailIgnoreCase(user.email()).orElseThrow();
        return ProposalRevisionView.from(revisions.save(new ProposalRevision(proposal, number, hash, actor)));
    }

    @Transactional(readOnly = true)
    public List<ProposalRevisionView> revisions(String eventId, CurrentUser user) {
        requireEvent(eventId, user);
        return proposals.findByEventPublicId(eventId)
            .map(proposal -> revisions.findByProposalIdOrderByRevisionNumberDesc(proposal.getId()).stream()
                .map(ProposalRevisionView::from).toList())
            .orElse(List.of());
    }

    private Event requireEvent(String eventId, CurrentUser user) {
        return events.findAssignedByPublicId(eventId, user.publicId())
            .orElseThrow(() -> new ApiProblemException(HttpStatus.NOT_FOUND, "not_found", "Event not found or unavailable."));
    }

    private void requireDirector(CurrentUser user) {
        if (!user.roles().contains(AccountRole.PROGRAM_DIRECTOR)) {
            throw new ApiProblemException(HttpStatus.FORBIDDEN, "request_rejected",
                "Only the assigned Program Director can change the proposal.");
        }
    }

    private void validate(SaveProposalCommand c) {
        if (c == null || blank(c.title()) || c.title().length() > 180 || blank(c.objectives())
            || c.startDate() == null || c.endDate() == null || c.endDate().isBefore(c.startDate())
            || blank(c.venue()) || c.venue().length() > 180 || c.attendanceEstimate() < 1
            || blank(c.scheduleSummary()) || blank(c.committeeArrangement()) || blank(c.budgetSummary())
            || length(c.attachmentName()) > 255 || length(c.attachmentReference()) > 500) {
            throw new IllegalArgumentException("Proposal content is invalid.");
        }
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
    private int length(String value) { return value == null ? 0 : value.length(); }

    private String fingerprint(Proposal p) {
        String content = String.join("\u001f", p.getTitle(), p.getObjectives(), p.getStartDate().toString(),
            p.getEndDate().toString(), p.getVenue(), Integer.toString(p.getAttendanceEstimate()),
            p.getScheduleSummary(), p.getCommitteeArrangement(), p.getBudgetSummary(),
            Objects.toString(p.getAttachmentName(), ""), Objects.toString(p.getAttachmentReference(), ""));
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
