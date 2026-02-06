package com.spaisingtech.authservice.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/**
 * Writes standardized error responses for failures occurring
 * before controller execution (filters, security, etc).
 *
 * Trace handling strategy:
 * - Uses MDC if present
 */

@Component
@Slf4j
public class ApiErrorResponseWriter {

    private static final String TRACE_ID_KEY = "traceId";

    private final ObjectMapper objectMapper;
    private final String serviceName;

    public ApiErrorResponseWriter(
            ObjectMapper objectMapper,
            @Value("${spring.application.name:auth-service}") String serviceName) {
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    public void write(HttpServletRequest request,
                      HttpServletResponse response,
                      HttpStatus status,
                      String message,
                      String errorCode) throws IOException {

        if (response.isCommitted()) {
            log.warn("Response already committed, skipping error write path={}", request.getRequestURI());
            return;
        }

        String traceId = resolveTraceId(request);
        String path = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = request.getRemoteAddr();

        ApiErrorResponse payload = ApiErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(status.value())
                .success(false)
                .error(status.getReasonPhrase())
                .message(message)
                .errorCode(errorCode)
                .service(serviceName)
                .path(path)
                .traceId(traceId)
                .build();

        logByStatus(status.value(), method, path, clientIp, errorCode, traceId, message);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(payload));
        response.getWriter().flush();
    }

    private void logByStatus(int status,
                             String method,
                             String path,
                             String clientIp,
                             String errorCode,
                             String traceId,
                             String message) {

        if (status >= 500) {
            log.error(
                    "Auth pre-controller error method={} path={} status={} errorCode={} traceId={} clientIp={} message={}",
                    method, path, status, errorCode, traceId, clientIp, message
            );
        } else {
            log.warn(
                    "Auth client error method={} path={} status={} errorCode={} traceId={} clientIp={} message={}",
                    method, path, status, errorCode, traceId, clientIp, message
            );
        }
    }

    /**
     * Resolve traceId.
     */
    private String resolveTraceId(HttpServletRequest request) {

        // 1. From MDC (future Micrometer / manual filters)
        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        // 2. From common headers (API Gateway / future tracing)
        traceId = request.getHeader("X-Trace-Id");
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        traceId = request.getHeader("traceparent");
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        // 3. No tracing configured (allowed)
        return null;
    }
}
