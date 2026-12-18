package my.edu.uniklmiit.eventra;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class RosterService {
    record NewDepartment(String name) {}
    record Candidate(Long accountId, String email) {}
    record Person(long id, String email, String role) {}
    record Department(long id, String name, boolean canManage, List<Person> people) {}
    record Roster(boolean canCreate, boolean canAppoint, List<Department> departments) {}

    private final EventAccess access;
    private final RosterRepository repository;

    private final TaskRepository tasks;

    RosterService(EventAccess access, RosterRepository repository, TaskRepository tasks) {
        this.tasks = tasks;
        this.access = access;
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    Roster list(long actor, long event) {
        var assigned = access.open(actor, event);
        boolean director = access.isDirector(actor, event);
        boolean committee = director || assigned.role().equals("HICOM");
        boolean editable = !assigned.archived();
        return new Roster(editable && director, editable && committee,
            repository.visible(actor, event, committee).stream()
                .map(d -> new Department(d.id(), d.name(), editable && (committee || d.localLeader()),
                    repository.people(d.id()))).toList());
    }

    private String editableRole(long actor, long event) {
        access.requireAssigned(actor, event);
        var assigned = access.open(actor, event);
        if (assigned.archived()) throw new ResponseStatusException(FORBIDDEN);
        return assigned.role();
    }

    private void lock(long event, long department) {
        if (!repository.lock(event, department)) throw new ResponseStatusException(FORBIDDEN);
    }

    // Call first in a task write transaction, before taking a MySQL snapshot.
    public void requireManager(long actorId, long eventId, long departmentId) {
        lock(eventId, departmentId);
        String role = editableRole(actorId, eventId);
        if (!role.equals("DIRECTOR") && !role.equals("HICOM")
            && !repository.leads(eventId, departmentId, actorId)) throw new ResponseStatusException(FORBIDDEN);
    }

    public void requireLeader(long eventId, long departmentId, long candidateId) {
        if (!repository.leads(eventId, departmentId, candidateId)) throw new ResponseStatusException(BAD_REQUEST);
    }

    void create(long actor, long event, NewDepartment body) {
        access.lock(event);
        if (!editableRole(actor, event).equals("DIRECTOR")) throw new ResponseStatusException(FORBIDDEN);
        String name = body.name() == null ? "" : body.name().strip();
        if (name.isEmpty() || name.length() > 100) throw new ResponseStatusException(BAD_REQUEST);
        repository.create(event, name);
    }

    void delete(long actor, long event, long department) {
        lock(event, department);
        if (!editableRole(actor, event).equals("DIRECTOR")) throw new ResponseStatusException(FORBIDDEN);
        repository.delete(event, department);
    }

    void appoint(long actor, long event, long department, Candidate candidate, boolean leader) {
        if (leader) {
            lock(event, department);
            String role = editableRole(actor, event);
            if (!role.equals("DIRECTOR") && !role.equals("HICOM")) throw new ResponseStatusException(FORBIDDEN);
        } else requireManager(actor, event, department);
        if ((candidate.accountId() == null) == (candidate.email() == null)) throw new ResponseStatusException(BAD_REQUEST);
        String email = candidate.email() == null ? null : candidate.email().strip();
        long id = repository.active(candidate.accountId(), email).orElseThrow(() -> new ResponseStatusException(BAD_REQUEST));
        repository.appoint(event, department, id, leader ? "LEADER" : "MEMBER");
    }

    void remove(long actor, long event, long department, long account) {
        requireManager(actor, event, department);
        tasks.revoke(actor, department, account);
        if (!repository.remove(event, department, account)) throw new ResponseStatusException(CONFLICT);
    }
}
