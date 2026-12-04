package cachemebaby.example.demo.account;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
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
    UserDetailsService accountSignIn(AccountRepository accounts, Environment environment) {
        return username -> {
            long id;
            String hash;
            try {
                id = Long.parseLong(username);
                hash = accounts.passwordHash(id).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
            } catch (NumberFormatException e) {
                if (!environment.acceptsProfiles(Profiles.of("local"))) throw new UsernameNotFoundException("Unknown account");
                var login = accounts.demoLogin(username.strip()).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
                id = login.accountId();
                hash = login.hash();
            }
            Account account = accounts.findById(id).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
            return User.withUsername(Long.toString(id)).password(hash).roles(account.role().name()).build();
        };
    }

    @Bean
    SecurityFilterChain accountRoutes(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(access -> access
                        .requestMatchers("/api/status", "/error", "/about", "/assets/**").permitAll()
                        .requestMatchers("/resident/**").hasRole("RESIDENT")
                        .requestMatchers("/staff/admin/**").hasRole("OFFICIAL_ADMIN")
                        .requestMatchers("/staff/sk/**").hasRole("SK")
                        .requestMatchers("/staff/besu/**").hasRole("BESU")
                        .requestMatchers("/staff/**").hasAnyRole("OFFICIAL_ADMIN", "SK", "BESU")
                        .requestMatchers("/media/**").hasAnyRole("OFFICIAL_ADMIN", "RESIDENT")
                        .requestMatchers("/", "/api/dashboard", "/api/dashboard/**").authenticated()
                        .anyRequest().denyAll())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login").permitAll())
                .build();
    }
}
