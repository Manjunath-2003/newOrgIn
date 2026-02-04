package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class ProfileCreationException extends BaseBusinessException {

    public ProfileCreationException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, ErrorCodes.PROFILE_CREATION_FAILED);
    }

    public ProfileCreationException(String message, Throwable cause) {
        super(message, cause, HttpStatus.SERVICE_UNAVAILABLE, ErrorCodes.PROFILE_CREATION_FAILED);
    }
}
