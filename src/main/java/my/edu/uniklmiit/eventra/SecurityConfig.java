package my.edu.uniklmiit.eventra;

import java.util.Locale;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(JdbcTemplate db) {
        return input -> {
            String email = input.trim().toLowerCase(Locale.ROOT);
            if (!email.matches("[a-z0-9._+-]+@(s\\.)?unikl\\.edu\\.my")) {
                throw new UsernameNotFoundException("Invalid account");
            }
            return db.query("select id,password_hash from accounts where email=? and active",
                (row, index) -> User.withUsername(row.getString("id"))
                    .password(row.getString("password_hash")).roles("USER").build(), email)
                .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Invalid account"));
        };
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/visitor/lookup", "/api/visitor/confirm").permitAll()
                .requestMatchers("/api/csrf").permitAll().anyRequest().authenticated())
            .requestCache(cache -> cache.disable())
            .exceptionHandling(errors -> errors.authenticationEntryPoint((req, res, ex) -> res.setStatus(401)))
            .formLogin(form -> form.loginProcessingUrl("/api/login").usernameParameter("email")
                .failureHandler((req, res, ex) -> res.setStatus(401))
                .successHandler((req, res, auth) -> res.setStatus(204)).permitAll())
            .logout(logout -> logout.logoutUrl("/api/logout")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .build();
    }
}
