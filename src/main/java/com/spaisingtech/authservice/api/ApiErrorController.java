package com.spaisingtech.authservice.api;

import com.spaisingtech.authservice.exception.ErrorCodes;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.Map;

@RestController
@Slf4j
public class ApiErrorController implements ErrorController {

    private static final String TRACE_ID_KEY = "traceId";

    private final ErrorAttributes errorAttributes;
    private final String serviceName;

    public ApiErrorController(ErrorAttributes errorAttributes,
                              @Value("${spring.application.name:auth-service}") String serviceName) {
        this.errorAttributes = errorAttributes;
        this.serviceName = serviceName;
    }

    @RequestMapping("/error")
    public ResponseEntity<ApiErrorResponse> handleError(HttpServletRequest request) {

        WebRequest webRequest = new ServletWebRequest(request);
        Map<String, Object> attributes = errorAttributes.getErrorAttributes(
                webRequest,
                ErrorAttributeOptions.of(ErrorAttributeOptions.Include.MESSAGE)
        );

        int statusValue = (int) attributes.getOrDefault("status", 500);
        String error = (String) attributes.getOrDefault("error", "Internal Server Error");
        String message = (String) attributes.getOrDefault("message", error);
        String path = (String) attributes.getOrDefault("path", request.getRequestURI());

        HttpStatus status = HttpStatus.resolve(statusValue);
        String errorCode = resolveErrorCode(status);
        String traceId = resolveTraceId(request);

        String method = request.getMethod();
        String clientIp = request.getRemoteAddr();

        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(statusValue)
                .success(false)
                .error(error)
                .message(message)
                .errorCode(errorCode)
                .service(serviceName)
                .path(path)
                .traceId(traceId)
                .build();

        logError(statusValue, method, path, clientIp, errorCode, traceId, message);

        return ResponseEntity.status(statusValue).body(response);
    }

    private void logError(int status,
                          String method,
                          String path,
                          String clientIp,
                          String errorCode,
                          String traceId,
                          String message) {

        if (status >= 500) {
            log.error(
                    "Auth service error method={} path={} status={} errorCode={} traceId={} clientIp={} message={}",
                    method, path, status, errorCode, traceId, clientIp, message
            );
        } else {
            log.warn(
                    "Client error method={} path={} status={} errorCode={} traceId={} clientIp={} message={}",
                    method, path, status, errorCode, traceId, clientIp, message
            );
        }
    }

    /**
     * Resolve traceId.
     */
    private String resolveTraceId(HttpServletRequest request) {

        // 1. MDC (Micrometer / future tracing)
        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        // 2. API Gateway or upstream header
        traceId = request.getHeader("X-Trace-Id");
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        traceId = request.getHeader("traceparent");
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }

        // 3. Tracing not configured (valid state)
        return null;
    }

    private String resolveErrorCode(HttpStatus status) {

        if (status == null) {
            return ErrorCodes.INTERNAL_ERROR;
        }

        return switch (status) {
            case UNAUTHORIZED -> ErrorCodes.AUTH_UNAUTHORIZED;
            case FORBIDDEN -> ErrorCodes.AUTH_FORBIDDEN;
            case NOT_FOUND -> ErrorCodes.RESOURCE_NOT_FOUND;
            case METHOD_NOT_ALLOWED -> ErrorCodes.METHOD_NOT_ALLOWED;
            case BAD_REQUEST -> ErrorCodes.MALFORMED_REQUEST;
            default -> ErrorCodes.INTERNAL_ERROR;
        };
    }
}
