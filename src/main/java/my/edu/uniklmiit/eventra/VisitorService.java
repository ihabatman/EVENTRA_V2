package my.edu.uniklmiit.eventra;

import java.security.SecureRandom;
import java.time.*;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
class VisitorService {
    private static final ZoneId MALAYSIA = ZoneId.of("Asia/Kuala_Lumpur");
    private final SecureRandom random = new SecureRandom();
    private final EventAccess access;
    private final VisitorRepository repo;
    private final Clock clock;

    VisitorService(EventAccess access, VisitorRepository repo, Clock clock) {
        this.access = access;
        this.repo = repo;
        this.clock = clock;
    }

    record Input(LocalDateTime start, LocalDateTime end) {}
    record Window(LocalDateTime start, LocalDateTime end, String code) {}
    record Daily(LocalDate day, long submissions) {}
    record Totals(Window window, List<Daily> daily, long total) {}
    record EventName(String name) {}

    private boolean manages(String role) {
        return role.equals("DIRECTOR") || role.equals("HICOM");
    }

    @Transactional
    Window create(long user, long id, Input input) {
        boolean archived = repo.lock(id);
        if (!manages(access.open(user,id).role())) throw new ResponseStatusException(FORBIDDEN);
        if (archived || repo.window(id) != null) throw new ResponseStatusException(CONFLICT);
        if (!valid(input.start()) || !valid(input.end()) || !input.end().isAfter(input.start()))
            throw new ResponseStatusException(BAD_REQUEST);
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        var window = new Window(input.start(),input.end(),Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        repo.create(id,window);
        return window;
    }

    private boolean valid(LocalDateTime time) {
        return time != null && time.getYear() >= 1000 && time.getYear() <= 9999 && time.getNano() == 0;
    }

    @Transactional(readOnly = true)
    Totals totals(long user, long id) {
        var event = access.open(user,id);
        if (!manages(event.role()) && !event.role().equals("LEADER")) throw new ResponseStatusException(FORBIDDEN);
        var window = manages(event.role()) && !event.archived() ? repo.window(id) : null;
        var daily = repo.daily(id);
        return new Totals(window,daily,daily.stream().mapToLong(Daily::submissions).sum());
    }

    @Transactional
    EventName visit(String code, boolean confirm) {
        if (code == null || !code.matches("[a-zA-Z0-9_-]{43}")) throw new ResponseStatusException(NOT_FOUND);
        var target = repo.target(code,confirm);
        var now = LocalDateTime.ofInstant(clock.instant(),MALAYSIA);
        if (now.isBefore(target.opensAt()) || !now.isBefore(target.closesAt()))
            throw new ResponseStatusException(NOT_FOUND);
        if (confirm) repo.recordSubmission(target.id(),now.toLocalDate());
        return new EventName(target.name());
    }

    @Transactional
    void archive(long eventId) {
        repo.lock(eventId);
        repo.compact(eventId);
    }
}
