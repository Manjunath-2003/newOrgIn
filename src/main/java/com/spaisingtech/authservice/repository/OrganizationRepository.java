package com.spaisingtech.authservice.repository;

import com.spaisingtech.authservice.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, String> {
}
