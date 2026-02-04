package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class UserDisabledException extends BaseBusinessException {

    public UserDisabledException() {
        super("User account is disabled", HttpStatus.FORBIDDEN, ErrorCodes.AUTH_USER_DISABLED);
    }
}
