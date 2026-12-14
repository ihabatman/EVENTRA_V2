package my.edu.uniklmiit.eventra.committee;
import java.util.List; import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long> {
    List<Department> findByEventPublicIdOrderByName(String eventId);
    Optional<Department> findByPublicIdAndEventPublicId(String publicId,String eventId);
    boolean existsByEventPublicId(String eventId);
    boolean existsByEventPublicIdAndNameIgnoreCase(String eventId,String name);
}
