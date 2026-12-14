package my.edu.uniklmiit.eventra.event;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {
    @Query("select e from Event e join EventAssignment a on a.event = e " +
        "where a.account.publicId = :accountPublicId and a.active = true order by e.proposedDate asc")
    List<Event> findAssignedTo(@Param("accountPublicId") String accountPublicId);

    @Query("select e from Event e join EventAssignment a on a.event = e " +
        "where e.publicId = :eventPublicId and a.account.publicId = :accountPublicId and a.active = true")
    Optional<Event> findAssignedByPublicId(@Param("eventPublicId") String eventPublicId,
                                           @Param("accountPublicId") String accountPublicId);
}
