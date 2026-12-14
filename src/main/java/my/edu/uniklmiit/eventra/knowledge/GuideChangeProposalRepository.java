package my.edu.uniklmiit.eventra.knowledge;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface GuideChangeProposalRepository extends JpaRepository<GuideChangeProposal,Long>{
    List<GuideChangeProposal> findBySourceReportEventPublicIdOrderByIdDesc(String eventId);
}
