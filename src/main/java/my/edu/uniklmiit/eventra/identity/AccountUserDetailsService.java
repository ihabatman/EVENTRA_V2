package my.edu.uniklmiit.eventra.identity;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {
    private final AccountRepository accounts;

    public AccountUserDetailsService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accounts.findByEmailIgnoreCase(username)
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
        String[] authorities = account.getRoles().stream()
            .map(role -> "ROLE_" + role.name())
            .toArray(String[]::new);
        return User.withUsername(account.getEmail())
            .password(account.getPasswordHash())
            .disabled(!account.isActive())
            .authorities(authorities)
            .build();
    }
}
