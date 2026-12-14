package my.edu.uniklmiit.eventra.attendance;import org.springframework.data.jpa.repository.JpaRepository;
public interface VisitorSubmissionRepository extends JpaRepository<VisitorSubmission,Long>{long countByQrId(Long id);}
