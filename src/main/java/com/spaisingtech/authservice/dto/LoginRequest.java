package com.spaisingtech.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank
    @Schema(description = "Email used during registration", example = "jony@example.com")
    private String email;

    @NotBlank
    @Schema(description = "User password", example = "Jony@123")
    private String password;
}
