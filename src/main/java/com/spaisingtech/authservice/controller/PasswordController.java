package com.spaisingtech.authservice.controller;

import com.spaisingtech.authservice.service.PasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.spaisingtech.authservice.api.ApiResponse;
import com.spaisingtech.authservice.dto.ForgotPasswordRequest;
import com.spaisingtech.authservice.dto.ResetPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/auth/password")
@RequiredArgsConstructor
public class PasswordController {

    //private final PasswordService passwordService;


    // Forgot password – send reset link / OTP

    @PostMapping("/forgot")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        //passwordService.initiatePasswordReset(request);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .timestamp(OffsetDateTime.now().toString())
                        .status(HttpStatus.OK.value())
                        .success(true)
                        .message("Password reset instructions sent")
                        .service("auth-service")
                        .path(httpRequest.getRequestURI())
                        .traceId((String) httpRequest.getAttribute("traceId"))
                        .build()
        );
    }


    // Reset password using token / OTP

    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        //passwordService.resetPassword(request);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .timestamp(OffsetDateTime.now().toString())
                        .status(HttpStatus.OK.value())
                        .success(true)
                        .message("Password reset successful")
                        .service("auth-service")
                        .path(httpRequest.getRequestURI())
                        .traceId((String) httpRequest.getAttribute("traceId"))
                        .build()
        );
    }


    // Validate reset token (frontend use)

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Void>> validateToken(
            @RequestParam String token,
            HttpServletRequest httpRequest
    ) {
        //passwordService.validateResetToken(token);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .timestamp(OffsetDateTime.now().toString())
                        .status(HttpStatus.OK.value())
                        .success(true)
                        .message("Reset token is valid")
                        .service("auth-service")
                        .path(httpRequest.getRequestURI())
                        .traceId((String) httpRequest.getAttribute("traceId"))
                        .build()
        );
    }
}

