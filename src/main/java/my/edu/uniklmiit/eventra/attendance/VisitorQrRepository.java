package my.edu.uniklmiit.eventra.attendance;import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface VisitorQrRepository extends JpaRepository<VisitorQr,Long>{Optional<VisitorQr>findByPublicId(String id);Optional<VisitorQr>findByTokenHash(String hash);List<VisitorQr>findByEventPublicIdOrderByOpensAtDesc(String eventId);}
