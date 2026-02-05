package com.spaisingtech.authservice.repository;

import com.spaisingtech.authservice.entity.UserRole;
import com.spaisingtech.authservice.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    List<UserRole> findByUserIdAndOrganizationId(String userId, String organizationId);
}
