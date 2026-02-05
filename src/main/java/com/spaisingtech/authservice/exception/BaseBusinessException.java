package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all business-level errors in the Auth Service.
 *
 * Encapsulates an HTTP status and a stable application error code,
 * allowing consistent error handling and API responses across services.
 */


public class BaseBusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public BaseBusinessException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public BaseBusinessException(String message, Throwable cause, HttpStatus status, String errorCode) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
