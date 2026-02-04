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
/**
 * Uses ResponseBodyAdvice to centrally wrap all successful API responses
 * into a standardized global success response format, keeping controllers
 * clean and enforcing a consistent application-wide API contract.
 */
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

        // Prevent double wrapping
        if (body instanceof ApiResponse || body instanceof ApiErrorResponse) {
            return body;
        }

        // Safely get HTTP status (works in all Spring versions)
        int statusCode = HttpStatus.OK.value();
        if (response instanceof ServletServerHttpResponse servletResponse) {
            statusCode = servletResponse.getServletResponse().getStatus();
        }

        HttpStatus status = HttpStatus.resolve(statusCode);
        String message = status != null ? status.getReasonPhrase() : "Success";

        String traceId = MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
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
}
