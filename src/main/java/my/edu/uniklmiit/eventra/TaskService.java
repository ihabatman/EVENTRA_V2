package my.edu.uniklmiit.eventra;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class TaskService {
    record TaskInput(String title, String description, LocalDate deadline, String priority,
                     List<Long> pics, List<Long> supporters, List<String> checklist, Long version) {
        TaskInput {
            if (supporters == null) supporters = List.of();
            if (checklist == null) checklist = List.of();
        }
    }
    record TaskSummary(long id, String title, LocalDate deadline, String priority) {}
    record TaskView(long id, String title, String description, LocalDate deadline, String priority,
                    long pic, List<Long> supporters, List<String> checklist, String status,
                    List<Integer> checked, boolean canUpdate, boolean isPic, long version) {}

    private final TaskRepository tasks;
    private final RosterService roster;

    TaskService(TaskRepository tasks, RosterService roster) {
        this.tasks = tasks;
        this.roster = roster;
    }

    @Transactional(readOnly = true)
    List<TaskSummary> list(long actor, long event, long department) {
        if (roster.list(actor,event).departments().stream().noneMatch(d -> d.id() == department))
            throw new ResponseStatusException(FORBIDDEN);
        return tasks.visible(actor,event,department,null).stream()
            .map(t -> new TaskSummary(t.id(),t.title(),t.deadline(),t.priority())).toList();
    }

    @Transactional(readOnly = true)
    TaskView get(long actor, long event, long department, long task) {
        return tasks.visible(actor,event,department,task).stream().findFirst().map(row -> tasks.view(row,actor))
            .orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
    }

    private boolean invalid(String text, int length) {
        return text == null || text.isBlank() || text.length() > length;
    }

    private void validate(long event, long department, TaskInput input) {
        if (invalid(input.title(),160) || invalid(input.description(),10000)
            || input.deadline() == null || input.deadline().getYear() < 1000 || input.deadline().getYear() > 9999
            || input.priority() == null || !List.of("Low","Medium","High").contains(input.priority())
            || input.pics() == null || input.pics().size() != 1 || input.pics().getFirst() == null
            || input.checklist().stream().anyMatch(item -> invalid(item,255))
            || input.supporters().stream().distinct().count() != input.supporters().size())
            throw new ResponseStatusException(BAD_REQUEST);
        roster.requireLeader(event,department,input.pics().getFirst());
        for (Long account : input.supporters()) {
            if (account == null || !tasks.member(department,account)) throw new ResponseStatusException(BAD_REQUEST);
        }
    }

    public long create(long actor, long event, long department, TaskInput input) {
        roster.requireManager(actor,event,department);
        validate(event,department,input);
        long id = tasks.insert(department,input);
        tasks.assign(id,input.supporters());
        tasks.append(id,actor,"Created " + input.title().strip() + ". PIC #" + input.pics().getFirst()
            + ". Deadline " + input.deadline() + ". Priority " + input.priority() + ". Supporters " + input.supporters());
        return id;
    }

    public void change(long actor, long event, long department, long task, TaskInput input) {
        roster.requireManager(actor,event,department);
        var previous = get(actor,event,department,task);
        if (input.version() == null) throw new ResponseStatusException(BAD_REQUEST);
        if (input.version() != previous.version()) throw new ResponseStatusException(CONFLICT);
        validate(event,department,input);
        if (!previous.title().equals(input.title().strip()) || !previous.description().equals(input.description().strip())
            || previous.pic() != input.pics().getFirst() || !previous.checklist().equals(input.checklist()))
            throw new ResponseStatusException(BAD_REQUEST);

        var changes = new ArrayList<String>();
        if (!previous.deadline().equals(input.deadline()))
            changes.add("Deadline " + previous.deadline() + " to " + input.deadline());
        if (!previous.priority().equals(input.priority()))
            changes.add("Priority " + previous.priority() + " to " + input.priority());
        if (!previous.supporters().equals(input.supporters().stream().sorted().toList())) {
            tasks.assign(task,input.supporters());
            changes.add("Supporters " + previous.supporters() + " to " + input.supporters());
        }
        if (!changes.isEmpty()) {
            tasks.edit(task,input);
            tasks.append(task,actor,String.join(". ",changes));
        }
    }
}
