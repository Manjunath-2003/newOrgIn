package com.spaisingtech.authservice.exception.custom;

import com.spaisingtech.authservice.exception.BaseBusinessException;
import com.spaisingtech.authservice.exception.ErrorCodes;
import org.springframework.http.HttpStatus;

public class MissingRefreshTokenException extends BaseBusinessException {

    public MissingRefreshTokenException() {
        super("Refresh token is required", HttpStatus.BAD_REQUEST, ErrorCodes.AUTH_MISSING_REFRESH_TOKEN);
    }
}
