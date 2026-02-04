package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class MissingRefreshTokenException extends BaseBusinessException {

    public MissingRefreshTokenException() {
        super("Refresh token is required", HttpStatus.BAD_REQUEST, ErrorCodes.AUTH_MISSING_REFRESH_TOKEN);
    }
}
