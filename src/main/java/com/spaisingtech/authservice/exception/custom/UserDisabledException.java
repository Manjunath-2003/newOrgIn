package com.spaisingtech.authservice.exception.custom;

import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import org.springframework.http.HttpStatus;

public class UserDisabledException extends BaseBusinessException {

    public UserDisabledException() {
        super("User account is disabled", HttpStatus.FORBIDDEN, ErrorCodes.AUTH_USER_DISABLED);
    }
}
