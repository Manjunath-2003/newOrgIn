package com.spaisingtech.authservice.api;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ApiErrorResponse")
public class ApiErrorResponse {
    private String timestamp;
    private int status;
    private boolean success;
    private String error;
    private String message;
    private String errorCode;
    private String service;
    private String path;
    private String traceId;
}
