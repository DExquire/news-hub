package com.portfolio.news.config;

import com.portfolio.news.model.AppUser;
import com.portfolio.news.model.Role;
import com.portfolio.news.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/** Provisions the default demo accounts in both profiles.
 *  Passwords are BCrypt-encoded at runtime (SQL cannot portably produce BCrypt hashes),
 *  so this reconciles the known demo credentials regardless of how the rows were seeded:
 *    admin / admin123 (ADMIN),  editor / editor123 (EDITOR),  reader / reader123 (READER).
 *  It is idempotent: a password is only re-encoded when it does not already match. */
@Configuration
public class UserSeeder {

    private record Seed(String username, String rawPassword, Role role) {}

    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            List<Seed> seeds = List.of(
                    new Seed("admin", "admin123", Role.ADMIN),
                    new Seed("editor", "editor123", Role.EDITOR),
                    new Seed("reader", "reader123", Role.READER)
            );
            for (Seed s : seeds) {
                AppUser user = users.findByUsername(s.username())
                        .orElseGet(() -> new AppUser(s.username(), null, s.role()));
                user.setRole(s.role());
                if (user.getPassword() == null || !encoder.matches(s.rawPassword(), user.getPassword())) {
                    user.setPassword(encoder.encode(s.rawPassword()));
                }
                users.save(user);
            }
        };
    }
}
