package com.spaisingtech.authservice.config;

import com.spaisingtech.authservice.entity.Role;
import com.spaisingtech.authservice.repository.RoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.Set;

@Configuration
public class RoleSeeder {

    @Bean
    ApplicationRunner seedRoles(RoleRepository roleRepository) {
        return args -> {
            for (String name : Set.of("USER", "ADMIN")) {
                roleRepository.findByName(name)
                        .orElseGet(() -> {
                            Instant now = Instant.now();

                            Role r = new Role();
                            r.setName(name);
                            r.setCreatedAt(now);
                            r.setUpdatedAt(now); // ✅ THIS FIXES THE ERROR

                            return roleRepository.save(r);
                        });
            }
        };
    }
}
