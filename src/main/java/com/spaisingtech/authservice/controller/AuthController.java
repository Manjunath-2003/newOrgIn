package com.spaisingtech.authservice.controller;

import com.spaisingtech.authservice.dto.LoginRequest;
import com.spaisingtech.authservice.dto.LoginResponse;
import com.spaisingtech.authservice.dto.LogoutRequest;
import com.spaisingtech.authservice.dto.RefreshTokenRequest;
import com.spaisingtech.authservice.dto.RegisterRequest;
import com.spaisingtech.authservice.dto.RegisterResponse;
import com.spaisingtech.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @RequestBody @Valid RefreshTokenRequest request) {

        return ResponseEntity.ok(
                authService.refreshToken(request.getRefreshToken())
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody @Valid LogoutRequest request) {

        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }


}
