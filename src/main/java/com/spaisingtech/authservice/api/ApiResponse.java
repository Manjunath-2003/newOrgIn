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
@Schema(name = "ApiResponse")
public class ApiResponse<T> {
    private String timestamp;
    private int status;
    private boolean success;
    private String message;
    private T data;
    private String service;
    private String path;
    private String traceId;
}
