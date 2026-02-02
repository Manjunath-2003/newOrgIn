package com.spaisingtech.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank
    @Schema(description = "Username used during registration", example = "jony")
    private String username;

    @NotBlank
    @Schema(description = "User password", example = "Jony@123")
    private String password;
}
