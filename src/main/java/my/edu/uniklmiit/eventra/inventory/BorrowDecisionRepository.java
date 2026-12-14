package my.edu.uniklmiit.eventra.inventory;import java.util.List;import org.springframework.data.jpa.repository.JpaRepository;
public interface BorrowDecisionRepository extends JpaRepository<BorrowDecisionRecord,Long>{List<BorrowDecisionRecord>findByRequestIdOrderByIdAsc(Long id);boolean existsByRequestId(Long id);}
