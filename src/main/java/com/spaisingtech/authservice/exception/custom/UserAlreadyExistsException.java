package com.spaisingtech.authservice.exception.custom;

import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends BaseBusinessException {

    public UserAlreadyExistsException() {
        super("Email already exists", HttpStatus.CONFLICT, ErrorCodes.USER_ALREADY_EXISTS);
    }

    public UserAlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT, ErrorCodes.USER_ALREADY_EXISTS);
    }
}
