package my.edu.uniklmiit.eventra.attendance;
import java.time.Instant;import java.util.List;import jakarta.servlet.http.HttpServletRequest;import jakarta.validation.Valid;import jakarta.validation.constraints.NotNull;import my.edu.uniklmiit.eventra.security.CurrentUserService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController public class VisitorCheckInController{
 private final VisitorCheckInService service;private final CurrentUserService users;public VisitorCheckInController(VisitorCheckInService s,CurrentUserService u){service=s;users=u;}
 @PostMapping("/api/v1/events/{eventId}/visitor-qr")VisitorQrCreated create(@PathVariable String eventId,@Valid@RequestBody CreateQrRequest r,Authentication a){return service.create(eventId,r.opensAt(),r.closesAt(),users.require(a));}
 @GetMapping("/api/v1/events/{eventId}/visitor-qr")List<VisitorQrSummary> summaries(@PathVariable String eventId,Authentication a){return service.summaries(eventId,users.require(a));}
 @GetMapping("/api/v1/public/check-ins/{token}")VisitorQrSummary info(@PathVariable String token){return service.publicInfo(token);}
 @PostMapping("/api/v1/public/check-ins/{token}")VisitorSubmissionView submit(@PathVariable String token,HttpServletRequest request){return service.submit(token,request.getRemoteAddr());}
 public record CreateQrRequest(@NotNull Instant opensAt,@NotNull Instant closesAt){}
}
