package my.edu.uniklmiit.eventra.identity;
import java.util.List;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import my.edu.uniklmiit.eventra.security.CurrentUserService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController@RequestMapping("/api/v1/administration/accounts")public class AccountAdministrationController{
 private final AccountAdministrationService service;private final CurrentUserService users;public AccountAdministrationController(AccountAdministrationService s,CurrentUserService u){service=s;users=u;}
 @GetMapping List<AccountView> list(Authentication a){return service.list(users.require(a));}
 @PostMapping AccountView create(@Valid@RequestBody CreateAccountRequest r,Authentication a){return service.create(new CreateAccountCommand(r.email(),r.displayName(),r.temporaryPassword(),r.role()),users.require(a));}
 @DeleteMapping("/{accountId}")AccountView deactivate(@PathVariable String accountId,Authentication a){return service.deactivate(accountId,users.require(a));}
 public record CreateAccountRequest(@NotBlank@Email@Size(max=254)String email,@NotBlank@Size(max=120)String displayName,@NotBlank@Size(min=12,max=200)String temporaryPassword,@NotNull AccountRole role){}
}
