package my.edu.uniklmiit.eventra.reporting;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentReportRepository extends JpaRepository<DepartmentReport, Long> {
    List<DepartmentReport> findByEventPublicIdOrderByIdDesc(String eventId);
    Optional<DepartmentReport> findByPublicIdAndEventPublicId(String publicId, String eventId);
}
