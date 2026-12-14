package my.edu.uniklmiit.eventra.committee;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface CommitteeMembershipRepository extends JpaRepository<CommitteeMembership,Long>{
 List<CommitteeMembership> findByDepartmentPublicIdAndActiveTrue(String departmentId);
 boolean existsByDepartmentPublicIdAndAccountPublicIdAndRoleAndActiveTrue(String departmentId,String accountId,my.edu.uniklmiit.eventra.identity.AccountRole role);
 boolean existsByDepartmentPublicIdAndAccountPublicIdAndActiveTrue(String departmentId,String accountId);
 boolean existsByDepartmentId(Long departmentId);
}
