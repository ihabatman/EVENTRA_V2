package my.edu.uniklmiit.eventra.proposal;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalRevisionRepository extends JpaRepository<ProposalRevision, Long> {
    Optional<ProposalRevision> findTopByProposalIdOrderByRevisionNumberDesc(Long proposalId);
    List<ProposalRevision> findByProposalIdOrderByRevisionNumberDesc(Long proposalId);
}
