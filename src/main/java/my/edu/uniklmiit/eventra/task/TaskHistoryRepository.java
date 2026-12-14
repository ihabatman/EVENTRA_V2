package my.edu.uniklmiit.eventra.task; import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface TaskHistoryRepository extends JpaRepository<TaskHistory,Long>{List<TaskHistory> findByTaskIdOrderByOccurredAtAsc(Long taskId);}
