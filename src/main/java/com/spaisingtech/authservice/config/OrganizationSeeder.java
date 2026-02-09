package com.spaisingtech.authservice.config;

import com.spaisingtech.authservice.entity.Organization;
import com.spaisingtech.authservice.repository.OrganizationRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;

@Configuration
public class OrganizationSeeder {

    @Bean
    ApplicationRunner seedOrganizations(OrganizationRepository organizationRepository) {
        return args -> {

            if (organizationRepository.existsById("org-001")) {
                return;
            }

            Instant now = Instant.now();

            Organization org = new Organization();
            org.setId("org-001");
            org.setName("Default Org");
            org.setDomain("default.local");
            org.setIsActive(true);
            org.setCreatedAt(now);
            org.setUpdatedAt(now);

            organizationRepository.save(org);
        };
    }
}
