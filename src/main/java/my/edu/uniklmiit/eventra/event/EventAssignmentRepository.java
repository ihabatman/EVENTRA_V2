package my.edu.uniklmiit.eventra.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventAssignmentRepository extends JpaRepository<EventAssignment, Long> {
    @Query("select count(a) > 0 from EventAssignment a where a.event.publicId = :eventPublicId " +
        "and a.account.publicId = :accountPublicId and a.active = true")
    boolean existsActiveAssignment(@Param("eventPublicId") String eventPublicId,
                                   @Param("accountPublicId") String accountPublicId);
}
