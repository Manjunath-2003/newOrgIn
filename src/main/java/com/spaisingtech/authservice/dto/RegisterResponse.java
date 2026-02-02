package com.spaisingtech.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterResponse {
    @Schema(description = "Newly created user id", example = "101")
    private Long userId;
    @Schema(description = "Registered username", example = "jony")
    private String username;
    @Schema(description = "Status message", example = "Registered successfully")
    private String message;
}
