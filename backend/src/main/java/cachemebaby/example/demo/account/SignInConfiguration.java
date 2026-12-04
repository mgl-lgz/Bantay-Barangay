package cachemebaby.example.demo.account;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SignInConfiguration {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService accountSignIn(AccountRepository accounts) {
        return username -> {
            long id;
            try {
                id = Long.parseLong(username);
            } catch (NumberFormatException e) {
                throw new UsernameNotFoundException("Unknown account");
            }
            Account account = accounts.findById(id).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
            String hash = accounts.passwordHash(id).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
            return User.withUsername(Long.toString(id)).password(hash).roles(account.role().name()).build();
        };
    }

    @Bean
    SecurityFilterChain accountRoutes(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(access -> access
                        .requestMatchers("/api/status", "/error").permitAll()
                        .requestMatchers("/", "/api/dashboard", "/api/dashboard/**").authenticated()
                        .anyRequest().denyAll())
                .formLogin(login -> login.defaultSuccessUrl("/api/dashboard", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login").permitAll())
                .build();
    }
}
