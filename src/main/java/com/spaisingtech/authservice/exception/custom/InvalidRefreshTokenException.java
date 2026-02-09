package com.spaisingtech.authservice.exception.custom;

import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import org.springframework.http.HttpStatus;

public class InvalidRefreshTokenException extends BaseBusinessException {

    public InvalidRefreshTokenException() {
        super("Invalid or expired refresh token", HttpStatus.UNAUTHORIZED, ErrorCodes.AUTH_INVALID_REFRESH_TOKEN);
    }
}
