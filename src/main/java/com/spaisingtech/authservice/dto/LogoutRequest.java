package com.spaisingtech.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutRequest {

    @NotBlank
    @Schema(description = "Refresh token to revoke", example = "70c41e97-12d9-4391-8b94-1d692dcde218")
    private String refreshToken;
}
