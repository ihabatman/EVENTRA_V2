package my.edu.uniklmiit.eventra.task; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface EventTaskRepository extends JpaRepository<EventTask,Long>{Optional<EventTask> findByPublicIdAndEventPublicId(String id,String eventId);List<EventTask> findByEventPublicIdOrderByDueDateAsc(String eventId);boolean existsByDepartmentId(Long departmentId);}
