package com.spaisingtech.authservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidRefreshTokenException extends BaseBusinessException {

    public InvalidRefreshTokenException() {
        super("Invalid or expired refresh token", HttpStatus.UNAUTHORIZED, ErrorCodes.AUTH_INVALID_REFRESH_TOKEN);
    }
}
