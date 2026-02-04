package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.api.TraceIdFilter;
import com.spaisingtech.authservice.dto.CreateUserProfileRequest;
import com.spaisingtech.authservice.dto.LoginRequest;
import com.spaisingtech.authservice.dto.LoginResponse;
import com.spaisingtech.authservice.dto.RegisterRequest;
import com.spaisingtech.authservice.dto.RegisterResponse;
import com.spaisingtech.authservice.entities.Role;
import com.spaisingtech.authservice.entities.User;
import com.spaisingtech.authservice.exception.InvalidCredentialsException;
import com.spaisingtech.authservice.exception.UserAlreadyExistsException;
import com.spaisingtech.authservice.exception.UserDisabledException;
import com.spaisingtech.authservice.repository.RoleRepository;
import com.spaisingtech.authservice.repository.UserRepository;
import com.spaisingtech.authservice.service.external.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@AllArgsConstructor
@Slf4j
public class AuthService {

    private static final String DEFAULT_ROLE = "USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtGenerator jwtGenerator;
    private final RefreshTokenService refreshTokenService;
    private final UserService userServiceClient;



    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException();
        }

        Role userRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Role USER not found. Ensure roles are seeded."));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));
        user = userRepository.save(user);

        CreateUserProfileRequest profileReq = CreateUserProfileRequest.builder()
                .userId(user.getId())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .businessUnit(request.getBusinessUnit())
                .tenantId(request.getTenantId())
                .build();

        userServiceClient.createProfile(profileReq);
        log.info("User registered userId={} traceId={}", user.getId(), currentTraceId());
        return new RegisterResponse(user.getId(), user.getUsername(), "Registered successfully");
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isEnabled()) {
            throw new UserDisabledException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtGenerator.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getId());
        log.info("User authenticated userId={} traceId={}", user.getId(), currentTraceId());

        return new LoginResponse(accessToken, refreshToken);
    }

    public LoginResponse refreshToken(String refreshToken) {
        Long userId = refreshTokenService.validateAndGetUserId(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isEnabled()) {
            throw new UserDisabledException();
        }

        String newAccessToken = jwtGenerator.generateAccessToken(user);

        // refresh token remains the same (rotation comes later)
        log.info("Access token refreshed userId={} traceId={}", userId, currentTraceId());
        return new LoginResponse(newAccessToken, refreshToken);
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
        log.info("Refresh token revoked traceId={}", currentTraceId());
    }

    private String currentTraceId() {
        return MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
    }
}
