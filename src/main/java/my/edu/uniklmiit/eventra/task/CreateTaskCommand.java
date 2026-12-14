package my.edu.uniklmiit.eventra.task;
import java.time.LocalDate; import java.util.List;
public record CreateTaskCommand(String title,String description,LocalDate dueDate,TaskPriority priority,String accountableAssigneeId,List<String> collaboratorIds){}
