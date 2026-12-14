package my.edu.uniklmiit.eventra.task;
import java.time.LocalDate;import java.util.List;import jakarta.validation.constraints.*;
public record CreateTaskRequest(@NotBlank @Size(max=180) String title,@NotBlank @Size(max=5000) String description,@NotNull LocalDate dueDate,@NotNull TaskPriority priority,@NotBlank String accountableAssigneeId,List<String> collaboratorIds){CreateTaskCommand toCommand(){return new CreateTaskCommand(title,description,dueDate,priority,accountableAssigneeId,collaboratorIds==null?List.of():collaboratorIds);}}
