package com.spaisingtech.authservice.controller;

import com.spaisingtech.authservice.dto.*;
import com.spaisingtech.authservice.exception.MissingRefreshTokenException;
import com.spaisingtech.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request) {

        log.info(
                "AuthController | register request received | email={} orgId={}",
                request.getEmail(),
                request.getOrganizationId()
        );

        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody @Valid LoginRequest request) {

        log.info(
                "AuthController | login request received | email={}",
                request.getEmail()
        );

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @RequestBody(required = false) RefreshTokenRequest request,
            @RequestHeader(value = "X-Refresh-Token", required = false) String headerToken) {

        log.info("AuthController | refresh token request received");

        String refreshToken = null;

        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            refreshToken = request.getRefreshToken();
        } else if (headerToken != null && !headerToken.isBlank()) {
            refreshToken = headerToken;
        }

        if (refreshToken == null) {
            log.warn("AuthController | refresh token missing");
            throw new MissingRefreshTokenException();
        }

        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody @Valid LogoutRequest request) {

        log.info("AuthController | logout request received");

        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }
}
