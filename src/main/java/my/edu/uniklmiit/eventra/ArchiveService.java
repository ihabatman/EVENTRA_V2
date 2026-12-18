package my.edu.uniklmiit.eventra;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class ArchiveService {
    private final EventAccess access;
    private final ArchiveRepository archive;
    private final ReportService reports;
    private final VisitorService visitors;
    private final Clock clock;

    ArchiveService(EventAccess access, ArchiveRepository archive, ReportService reports,
                   VisitorService visitors, Clock clock) {
        this.access = access;
        this.archive = archive;
        this.reports = reports;
        this.visitors = visitors;
        this.clock = clock;
    }

    @Transactional(readOnly=true)
    List<String> preview(long actor, long eventId) {
        var event = access.open(actor,eventId);
        if (!event.role().equals("DIRECTOR")) throw new ResponseStatusException(FORBIDDEN);
        var today = LocalDate.ofInstant(clock.instant(), ZoneId.of("Asia/Kuala_Lumpur"));
        if (event.archived() || !today.isAfter(event.endDate())) throw new ResponseStatusException(CONFLICT);
        return reports.missing(eventId);
    }

    @Transactional
    public void complete(long actor, long eventId, List<String> acknowledgedMissing) {
        access.lock(eventId);
        var missing = preview(actor,eventId);
        if (acknowledgedMissing == null || acknowledgedMissing.stream().anyMatch(java.util.Objects::isNull))
            throw new ResponseStatusException(BAD_REQUEST);
        if (!missing.stream().sorted().toList().equals(acknowledgedMissing.stream().sorted().toList()))
            throw new ResponseStatusException(CONFLICT);
        visitors.archive(eventId);
        if (!archive.markArchived(eventId)) throw new ResponseStatusException(CONFLICT);
    }
}
