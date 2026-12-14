package my.edu.uniklmiit.eventra.inventory;
import java.util.List;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import my.edu.uniklmiit.eventra.security.CurrentUserService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController@RequestMapping("/api/v1")public class InventoryController{
 private final InventoryService inventory;private final CurrentUserService users;public InventoryController(InventoryService i,CurrentUserService u){inventory=i;users=u;}
 @PostMapping("/inventory/items")InventoryItemView create(@Valid@RequestBody ItemRequest r,Authentication a){return inventory.createItem(r.ownerName(),r.itemName(),r.quantityAvailable(),r.qrReference(),users.require(a));}
 @GetMapping("/events/{eventId}/inventory/items")List<InventoryItemView> catalogue(@PathVariable String eventId,Authentication a){return inventory.catalogue(eventId,users.require(a));}
 @PostMapping("/events/{eventId}/borrow-requests")BorrowRequestView request(@PathVariable String eventId,@Valid@RequestBody BorrowRequestBody r,Authentication a){return inventory.request(eventId,r.departmentId(),r.itemId(),r.quantity(),r.purpose(),users.require(a));}
 @GetMapping("/events/{eventId}/borrow-requests")List<BorrowRequestView> requests(@PathVariable String eventId,Authentication a){return inventory.requests(eventId,users.require(a));}
 @PostMapping("/events/{eventId}/borrow-requests/{requestId}/decisions")BorrowRequestView decide(@PathVariable String eventId,@PathVariable String requestId,@Valid@RequestBody DecisionRequest r,Authentication a){return inventory.decide(eventId,requestId,r.decision(),r.reason(),users.require(a));}
 @GetMapping("/events/{eventId}/borrow-requests/{requestId}/decisions")List<BorrowDecisionView> decisions(@PathVariable String eventId,@PathVariable String requestId,Authentication a){return inventory.decisions(eventId,requestId,users.require(a));}
 public record ItemRequest(@NotBlank@Size(max=160)String ownerName,@NotBlank@Size(max=160)String itemName,@Min(1)int quantityAvailable,@Size(max=120)String qrReference){}
 public record BorrowRequestBody(@NotBlank String departmentId,@NotBlank String itemId,@Min(1)int quantity,@NotBlank@Size(max=1000)String purpose){}
 public record DecisionRequest(@NotNull BorrowDecision decision,@NotBlank@Size(max=1000)String reason){}
}
