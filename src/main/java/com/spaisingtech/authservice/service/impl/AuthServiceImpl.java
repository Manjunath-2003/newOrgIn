package com.spaisingtech.authservice.service.impl;

import com.spaisingtech.authservice.api.TraceIdFilter;
import com.spaisingtech.authservice.dto.LoginRequest;
import com.spaisingtech.authservice.dto.LoginResponse;
import com.spaisingtech.authservice.dto.RegisterRequest;
import com.spaisingtech.authservice.dto.RegisterResponse;
import com.spaisingtech.authservice.entity.Role;
import com.spaisingtech.authservice.entity.User;
import com.spaisingtech.authservice.entity.UserRole;
import com.spaisingtech.authservice.exception.UserAlreadyExistsException;
import com.spaisingtech.authservice.exception.custom.UserDisabledException;
import com.spaisingtech.authservice.exception.custom.*;
import com.spaisingtech.authservice.repository.RoleRepository;
import com.spaisingtech.authservice.repository.UserRepository;
import com.spaisingtech.authservice.repository.UserRoleRepository;
import com.spaisingtech.authservice.service.AuthService;
import com.spaisingtech.authservice.service.JwtService;
import com.spaisingtech.authservice.service.RefreshTokenService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.spaisingtech.authservice.enums.UserStatus;


import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE = "USER";
    private static final String STATUS_ACTIVE = "ACTIVE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Override
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException();
        }

        Role userRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Role USER not found. Ensure roles are seeded."));

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setOrganizationId(request.getOrganizationId());
        user.setUserType(request.getUserType());
        user.setSupplierId(request.getSupplierId());
        setUserNames(user, request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);

        UserRole userRoleLink = new UserRole();
        userRoleLink.setUserId(user.getId());
        userRoleLink.setRoleId(userRole.getId());
        userRoleLink.setOrganizationId(user.getOrganizationId());
        userRoleRepository.save(userRoleLink);

        log.info("User registered userId={} traceId={}", user.getId(), currentTraceId());
        return new RegisterResponse(user.getId(), user.getEmail(), "Registered successfully");
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UserDisabledException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        List<String> roles = resolveRoleNames(user);
        String accessToken = jwtService.generateAccessToken(user, roles);
        String refreshToken = refreshTokenService.createRefreshToken(user.getId());
        log.info("User authenticated userId={} traceId={}", user.getId(), currentTraceId());

        return new LoginResponse(accessToken, refreshToken);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        String userId = refreshTokenService.validateAndGetUserId(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UserDisabledException();
        }


        List<String> roles = resolveRoleNames(user);
        String newAccessToken = jwtService.generateAccessToken(user, roles);

        // refresh token remains the same (rotation comes later)
        log.info("Access token refreshed userId={} traceId={}", userId, currentTraceId());
        return new LoginResponse(newAccessToken, refreshToken);
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
        log.info("Refresh token revoked traceId={}", currentTraceId());
    }

    private String currentTraceId() {
        return MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
    }

    private void setUserNames(User user, String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return;
        }
        String trimmed = fullName.trim();
        int spaceIndex = trimmed.indexOf(' ');
        if (spaceIndex > 0) {
            user.setFirstName(trimmed.substring(0, spaceIndex));
            String lastName = trimmed.substring(spaceIndex + 1).trim();
            user.setLastName(lastName.isEmpty() ? null : lastName);
        } else {
            user.setFirstName(trimmed);
        }
    }

    private List<String> resolveRoleNames(User user) {
        List<UserRole> userRoles = userRoleRepository
                .findByUserIdAndOrganizationId(user.getId(), user.getOrganizationId());
        if (userRoles.isEmpty()) {
            return roleRepository.findByName(DEFAULT_ROLE)
                    .map(role -> List.of(role.getName()))
                    .orElse(List.of());
        }
        List<Integer> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .distinct()
                .toList();
        return roleRepository.findAllById(roleIds)
                .stream()
                .map(Role::getName)
                .toList();
    }
}
