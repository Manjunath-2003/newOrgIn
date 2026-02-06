package com.spaisingtech.authservice.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.time.Instant;

@RestControllerAdvice(basePackages = "com.spaisingtech.authservice")
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;
    private final String serviceName;

    public ApiResponseAdvice(
            ObjectMapper objectMapper,
            @Value("${spring.application.name:auth-service}") String serviceName) {
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {

        // Skip non-JSON responses
        if (selectedContentType == null ||
                !MediaType.APPLICATION_JSON.isCompatibleWith(selectedContentType)) {
            return body;
        }

        // Prevent double wrapping
        if (body instanceof ApiResponse || body instanceof ApiErrorResponse) {
            return body;
        }

        int statusCode = HttpStatus.OK.value();
        if (response instanceof ServletServerHttpResponse servletResponse) {
            statusCode = servletResponse.getServletResponse().getStatus();
        }

        // Do not wrap empty responses
        if (statusCode == HttpStatus.NO_CONTENT.value() || body == null) {
            return body;
        }

        HttpStatus status = HttpStatus.resolve(statusCode);
        String message = status != null ? status.getReasonPhrase() : "Success";

        String traceId = resolveTraceId(request);
        String path = request.getURI().getPath();

        ApiResponse<Object> apiResponse = ApiResponse.builder()
                .timestamp(Instant.now().toString())
                .status(statusCode)
                .success(true)
                .message(message)
                .data(body)
                .service(serviceName)
                .path(path)
                .traceId(traceId)
                .build();

        // Special handling for String responses
        if (body instanceof String) {
            try {
                return objectMapper.writeValueAsString(apiResponse);
            } catch (Exception ex) {
                return body;
            }
        }

        return apiResponse;
    }

    /**
     * Resolve traceId without hard dependency on filters or Micrometer.
     */
    private String resolveTraceId(ServerHttpRequest request) {

        // 1.MDC (future Micrometer / gateway propagation)
        String traceId = MDC.get("traceId");
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        // 2.W3C traceparent header
        String traceparent = request.getHeaders().getFirst("traceparent");
        if (traceparent != null && traceparent.contains("-")) {
            String[] parts = traceparent.split("-");
            if (parts.length >= 2) {
                return parts[1];
            }
        }

        // 3.No trace available
        return "";
    }
}
