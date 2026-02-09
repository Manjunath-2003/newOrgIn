package com.spaisingtech.authservice.exception.custom;

import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BaseBusinessException {

    public InvalidCredentialsException() {
        super("Invalid username or password", HttpStatus.UNAUTHORIZED, ErrorCodes.AUTH_INVALID_CREDENTIALS);
    }
}
