package my.edu.uniklmiit.eventra;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class ProgressService {
    public record ProgressInput(String status, Integer item, Boolean checked, String comment) {}
    public record ChangeView(String actor, Instant timestamp, String details) {}

    private final RosterRepository roster;
    private final TaskService tasks;
    private final TaskRepository changes;
    private final ProgressRepository progress;

    ProgressService(RosterRepository roster, TaskService tasks, TaskRepository changes, ProgressRepository progress) {
        this.roster = roster;
        this.tasks = tasks;
        this.changes = changes;
        this.progress = progress;
    }

    private TaskService.TaskView editable(long actor, long event, long department, long task) {
        if (!roster.lock(event,department) || !progress.lock(department,task))
            throw new ResponseStatusException(FORBIDDEN);
        var view = tasks.get(actor,event,department,task);
        if (!view.canUpdate()) throw new ResponseStatusException(FORBIDDEN);
        return view;
    }

    public void update(long actor, long event, long department, long task, ProgressInput input) {
        var view = editable(actor,event,department,task);
        if (view.status().equals("Completed")) throw new ResponseStatusException(CONFLICT);
        String status = input.status();
        Integer item = input.item();
        String comment = input.comment();
        if ((status == null && item == null && comment == null)
            || (status != null && !List.of("Open","In progress").contains(status))
            || (item == null) != (input.checked() == null)
            || (item != null && (item < 1 || item > view.checklist().size()))
            || (comment != null && (comment.isBlank() || comment.length() > 2000)))
            throw new ResponseStatusException(BAD_REQUEST);

        if (status != null && !status.equals(view.status())) {
            progress.status(task,status);
            changes.append(task,actor,"Status changed to " + status);
        }
        if (item != null && view.checked().contains(item) != input.checked()) {
            progress.tick(task,item,input.checked());
            String label = view.checklist().get(item-1);
            if (view.checklist().indexOf(label) != view.checklist().lastIndexOf(label))
                label += " (item " + item + ")";
            changes.append(task,actor,(input.checked() ? "Checked " : "Unchecked ") + label);
        }
        if (comment != null) changes.append(task,actor,"Comment: " + comment.strip());
    }

    void complete(long actor, long event, long department, long task) {
        var view = editable(actor,event,department,task);
        if (!view.isPic()) throw new ResponseStatusException(FORBIDDEN);
        if (view.status().equals("Completed") || view.checked().size() != view.checklist().size())
            throw new ResponseStatusException(CONFLICT);
        progress.status(task,"Completed");
        changes.append(task,actor,"Completed");
    }

    @Transactional(readOnly = true)
    public List<ChangeView> history(long actor, long event, long department, long task) {
        tasks.get(actor,event,department,task);
        return progress.history(task);
    }
}
