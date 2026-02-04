package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BaseBusinessException {

    public InvalidCredentialsException() {
        super("Invalid username or password", HttpStatus.UNAUTHORIZED, ErrorCodes.AUTH_INVALID_CREDENTIALS);
    }
}
