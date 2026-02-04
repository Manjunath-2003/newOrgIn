package com.spaisingtech.authservice.exception.handler;

import com.spaisingtech.authservice.api.ApiErrorResponse;
import com.spaisingtech.authservice.api.TraceIdFilter;
import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice(basePackages = "com.spaisingtech.authservice")
@Slf4j
public class GlobalExceptionHandler {

    private final String serviceName;

    public GlobalExceptionHandler(@Value("${spring.application.name:auth-service}") String serviceName) {
        this.serviceName = serviceName;
    }

    @ExceptionHandler(BaseBusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BaseBusinessException ex,
                                                           HttpServletRequest request) {
        return buildErrorResponse(ex.getStatus(), ex.getMessage(), ex.getErrorCode(), request, ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                             HttpServletRequest request) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String message = details.isBlank() ? "Validation failed" : "Validation failed: " + details;
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, ErrorCodes.VALIDATION_ERROR, request, ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex,
                                                                      HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", ErrorCodes.VALIDATION_ERROR, request, ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex,
                                                                 HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid or missing JSON request body",
                ErrorCodes.MALFORMED_REQUEST, request, ex);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                     HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                ErrorCodes.METHOD_NOT_ALLOWED, request, ex);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException ex,
                                                                  HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        HttpStatus resolved = status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR;
        String message = ex.getReason() != null ? ex.getReason() : resolved.getReasonPhrase();
        String errorCode = resolveErrorCode(resolved);
        return buildErrorResponse(resolved, message, errorCode, request, ex);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationException ex,
                                                                 HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ErrorCodes.AUTH_UNAUTHORIZED, request, ex);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex,
                                                               HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Access denied", ErrorCodes.AUTH_FORBIDDEN, request, ex);
    }

    @ExceptionHandler({EntityNotFoundException.class, NoSuchElementException.class})
    public ResponseEntity<ApiErrorResponse> handleNotFound(RuntimeException ex,
                                                           HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found",
                ErrorCodes.RESOURCE_NOT_FOUND, request, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex,
                                                          HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected system error",
                ErrorCodes.INTERNAL_ERROR, request, ex);
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus status,
                                                                String message,
                                                                String errorCode,
                                                                HttpServletRequest request,
                                                                Exception ex) {
        String traceId = MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
        String path = request.getRequestURI();
        ApiErrorResponse response = ApiErrorResponse.builder()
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

        logException(status, errorCode, path, traceId, ex);
        return ResponseEntity.status(status).body(response);
    }

    private void logException(HttpStatus status,
                              String errorCode,
                              String path,
                              String traceId,
                              Exception ex) {
        if (status.is5xxServerError()) {
            log.error("Error handled status={} path={} errorCode={} traceId={} message={}",
                    status.value(), path, errorCode, traceId, ex.getMessage(), ex);
        } else {
            log.warn("Error handled status={} path={} errorCode={} traceId={} message={}",
                    status.value(), path, errorCode, traceId, ex.getMessage());
        }
    }

    private String resolveErrorCode(HttpStatus status) {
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
