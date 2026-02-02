package com.spaisingtech.authservice.controller;

import com.spaisingtech.authservice.dto.LoginRequest;
import com.spaisingtech.authservice.dto.LoginResponse;
import com.spaisingtech.authservice.dto.LogoutRequest;
import com.spaisingtech.authservice.dto.RefreshTokenRequest;
import com.spaisingtech.authservice.dto.RegisterRequest;
import com.spaisingtech.authservice.dto.RegisterResponse;
import com.spaisingtech.authservice.exception.MissingRefreshTokenException;
import com.spaisingtech.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
            summary = "Register a new user",
            description = "Creates user credentials and profile via user-service.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "username": "jony",
                                      "password": "Jony@123",
                                      "fullName": "Jony Doe",
                                      "email": "jony@example.com",
                                      "phone": "9999999999",
                                      "department": "IT",
                                      "designation": "Developer",
                                      "businessUnit": "Engineering",
                                      "tenantId": "tenant-1"
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Registered successfully",
                            content = @Content(schema = @Schema(implementation = RegisterResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Username already exists"),
                    @ApiResponse(responseCode = "400", description = "Validation failed")
            }
    )
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login and get tokens",
            description = "Validates credentials and returns access + refresh tokens.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "username": "jony",
                                      "password": "Jony@123"
                                    }
                                    """)
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Login successful",
                            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials"),
                    @ApiResponse(responseCode = "400", description = "Validation failed")
            }
    )
    public ResponseEntity<LoginResponse> login(
            @RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh access token",
            description = "Validates refresh token and returns a new access token.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Token refreshed",
                            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Invalid refresh token"),
                    @ApiResponse(responseCode = "400", description = "Missing refresh token")
            }
    )
    public ResponseEntity<LoginResponse> refresh(
            @RequestBody(required = false) RefreshTokenRequest request,
            @RequestHeader(value = "X-Refresh-Token", required = false) String headerToken) {

        log.info("Refresh token request received");

        String refreshToken = null;

        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            refreshToken = request.getRefreshToken();
            log.debug("Refresh token received from body");
        } else if (headerToken != null && !headerToken.isBlank()) {
            refreshToken = headerToken;
            log.debug("Refresh token received from header");
        }

        if (refreshToken == null) {
            log.error("Refresh token missing in both body and header");
            throw new MissingRefreshTokenException();
        }

        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }


    @PostMapping("/logout")
    @Operation(
            summary = "Logout and revoke refresh token",
            description = "Revokes the refresh token in Redis.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Logged out"),
                    @ApiResponse(responseCode = "400", description = "Missing refresh token")
            }
    )
    public ResponseEntity<Void> logout(
            @RequestBody @Valid LogoutRequest request) {

        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }

}
