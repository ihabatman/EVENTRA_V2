package my.edu.uniklmiit.eventra.identity;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/session")
public class SessionController {
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accounts;
    private final AccountCredentialService credentials;
    private final my.edu.uniklmiit.eventra.security.CurrentUserService users;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    public SessionController(AuthenticationManager authenticationManager, AccountRepository accounts, AccountCredentialService credentials, my.edu.uniklmiit.eventra.security.CurrentUserService users) {
        this.authenticationManager = authenticationManager;
        this.accounts = accounts;
        this.credentials = credentials;
        this.users = users;
    }

    @PostMapping
    public SessionUser login(@Valid @RequestBody LoginRequest login, HttpServletRequest request,
                             HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(login.email(), login.password()));
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            contextRepository.saveContext(context, request, response);
            return currentAccount(authentication);
        } catch (BadCredentialsException | DisabledException exception) {
            throw new ApiProblemException(HttpStatus.UNAUTHORIZED, "invalid_credentials",
                "Email or password is incorrect, or the account is unavailable.");
        }
    }

    @GetMapping
    public SessionUser current(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
            || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ApiProblemException(HttpStatus.UNAUTHORIZED, "authentication_required", "Sign in to continue.");
        }
        var currentUser = users.require(authentication);
        return accounts.findByPublicId(currentUser.publicId())
            .map(SessionUser::from)
            .orElseThrow(() -> new ApiProblemException(HttpStatus.UNAUTHORIZED,
                "authentication_required", "Sign in to continue."));
    }

    @DeleteMapping
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password")
    public SessionUser changePassword(@Valid @RequestBody ChangePasswordRequest body, Authentication authentication) {
        return credentials.changePassword(body.currentPassword(), body.newPassword(), users.require(authentication));
    }

    public record ChangePasswordRequest(@jakarta.validation.constraints.NotBlank String currentPassword,
                                        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min=12,max=200) String newPassword) {}

    private SessionUser currentAccount(Authentication authentication) {
        return accounts.findByEmailIgnoreCase(authentication.getName())
            .map(SessionUser::from)
            .orElseThrow(() -> new ApiProblemException(HttpStatus.UNAUTHORIZED,
                "authentication_required", "Sign in to continue."));
    }
}
