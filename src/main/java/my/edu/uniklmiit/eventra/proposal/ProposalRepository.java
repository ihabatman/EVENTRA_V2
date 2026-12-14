package my.edu.uniklmiit.eventra.proposal;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProposalRepository extends JpaRepository<Proposal, Long> {
    Optional<Proposal> findByEventPublicId(String eventPublicId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Proposal p where p.event.publicId = :eventPublicId")
    Optional<Proposal> findByEventPublicIdForUpdate(@Param("eventPublicId") String eventPublicId);
}
