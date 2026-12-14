package my.edu.uniklmiit.eventra.inventory;import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface InventoryItemRepository extends JpaRepository<InventoryItem,Long>{Optional<InventoryItem>findByPublicId(String id);List<InventoryItem>findByActiveTrueOrderByOwnerNameAscItemNameAsc();}
