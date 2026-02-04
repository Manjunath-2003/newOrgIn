package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends BaseBusinessException {

    public UserAlreadyExistsException() {
        super("Username already exists", HttpStatus.CONFLICT, ErrorCodes.USER_ALREADY_EXISTS);
    }

    public UserAlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT, ErrorCodes.USER_ALREADY_EXISTS);
    }
}
