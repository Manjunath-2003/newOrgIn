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
 * Writes a standardized global error response for failures that occur
 * before reaching the controller layer (filters, security, or gateway).
 * Used when @RestControllerAdvice is not invoked, ensuring consistent
 * error payloads with traceId and errorCode across the application.
 */
@Component
@Slf4j
public class ApiErrorResponseWriter {

    private final ObjectMapper objectMapper;
    private final String serviceName;

    public ApiErrorResponseWriter(ObjectMapper objectMapper,
                                  @Value("${spring.application.name:auth-service}") String serviceName) {
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    public void write(HttpServletRequest request,
                      HttpServletResponse response,
                      HttpStatus status,
                      String message,
                      String errorCode) throws IOException {
        String traceId = resolveTraceId(request);
        String path = request.getRequestURI();

        ApiErrorResponse payload = ApiErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(status.value())
                .success(false)
                .error(status.name())
                .message(message)
                .errorCode(errorCode)
                .service(serviceName)
                .path(path)
                .traceId(traceId)
                .build();

        log.warn("Error handled status={} path={} errorCode={} traceId={} message={}",
                status.value(), path, errorCode, traceId, message);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(payload));
    }

    private String resolveTraceId(HttpServletRequest request) {
        Object traceIdAttr = request.getAttribute(TraceIdFilter.MDC_TRACE_ID_KEY);
        if (traceIdAttr != null) {
            return traceIdAttr.toString();
        }
        String traceId = MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }
        String traceparent = request.getHeader(TraceIdFilter.TRACEPARENT_HEADER);
        String parsed = TraceIdFilter.extractTraceIdFromTraceparent(traceparent);
        return parsed != null ? parsed : "";
    }
}
