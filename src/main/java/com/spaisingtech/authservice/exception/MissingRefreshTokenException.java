package com.spaisingtech.authservice.exception;

public class MissingRefreshTokenException extends RuntimeException {

    public MissingRefreshTokenException() {
        super("Refresh token is required");
    }
}
