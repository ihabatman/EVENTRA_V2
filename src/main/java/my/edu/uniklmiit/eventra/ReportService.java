package my.edu.uniklmiit.eventra;

import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true)
public class ReportService {
    record Input(long scope, String duties, String achievements, String challenges, String recommendations, Long version) {}
    record Evidence(List<String> tasks, List<String> committee) {}
    record Draft(long scope, String name, Evidence evidence) {}
    record Report(long id, long scope, String name, String author, long version, String duties, String achievements,
                  String challenges, String recommendations, Evidence evidence, boolean attached, boolean editable) {}
    record Page(List<Draft> drafts, List<Report> reports) {}

    private final EventAccess access;
    private final ReportRepository repository;

    ReportService(EventAccess access, ReportRepository repository) {
        this.access = access;
        this.repository = repository;
    }

    public List<ReportRepository.Scope> missing(long eventId) { return repository.missing(eventId); }

    private EventAccess.AssignedEvent reader(long actor, long event) {
        var assigned = access.open(actor,event);
        if (!List.of("DIRECTOR","HICOM","LEADER").contains(assigned.role())) throw new ResponseStatusException(FORBIDDEN);
        return assigned;
    }

    Page list(long actor, long event) {
        boolean archived = reader(actor,event).archived();
        var reports = repository.list(actor,event,archived);
        if (archived) return new Page(List.of(),reports);
        var drafts = repository.writable(actor,event).stream()
            .filter(s -> reports.stream().noneMatch(r -> r.scope()==s.id()))
            .map(s -> new Draft(s.id(),s.name(),repository.evidence(event,s.id()))).toList();
        return new Page(drafts,reports);
    }

    byte[] download(long actor, long event, long id) {
        reader(actor,event);
        return repository.attachment(event,id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    @Transactional
    void save(long actor, long event, Long id, Input body, MultipartFile attachment) {
        if (!repository.lock(event)) throw new ResponseStatusException(FORBIDDEN);
        if (reader(actor,event).archived()) throw new ResponseStatusException(CONFLICT);
        if (repository.writable(actor,event).stream().noneMatch(s -> s.id()==body.scope()))
            throw new ResponseStatusException(FORBIDDEN);
        if (Stream.of(body.duties(),body.achievements(),body.challenges(),body.recommendations())
                .anyMatch(value -> value==null || value.isBlank() || value.length()>4000))
            throw new ResponseStatusException(BAD_REQUEST);
        byte[] file = attachment == null ? null : EventService.readPdf(attachment);
        var reports = repository.list(actor,event,false);
        if (id == null) {
            if (reports.stream().anyMatch(r -> r.scope()==body.scope())) throw new ResponseStatusException(CONFLICT);
            repository.insert(actor,event,body,repository.evidence(event,body.scope()),file);
        } else {
            if (reports.stream().noneMatch(r -> r.id()==id && r.scope()==body.scope() && r.editable()))
                throw new ResponseStatusException(FORBIDDEN);
            if (body.version()==null || !repository.update(actor,event,id,body,file))
                throw new ResponseStatusException(CONFLICT);
        }
    }
}
