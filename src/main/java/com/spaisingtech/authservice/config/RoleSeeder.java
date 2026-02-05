package com.spaisingtech.authservice.config;

import com.spaisingtech.authservice.entity.Role;
import com.spaisingtech.authservice.repository.RoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

/**
 * Seeds mandatory system roles at application startup.
 *
 * Ensures required roles exist in the database in an idempotent manner.
 */

@Configuration
public class RoleSeeder {

    @Bean
    ApplicationRunner seedRoles(RoleRepository roleRepository) {
        return args -> {
            for (String name : Set.of("USER", "ADMIN")) {
                roleRepository.findByName(name)
                        .orElseGet(() -> {
                            Role r = new Role();
                            r.setName(name);
                            return roleRepository.save(r);
                        });
            }
        };
    }
}
