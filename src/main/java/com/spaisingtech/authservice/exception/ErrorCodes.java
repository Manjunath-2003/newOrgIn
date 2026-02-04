package com.spaisingtech.authservice.exception;

public final class ErrorCodes {

    private ErrorCodes() {
    }

    public static final String AUTH_INVALID_CREDENTIALS = "AUTH_INVALID_CREDENTIALS";
    public static final String AUTH_USER_DISABLED = "AUTH_USER_DISABLED";
    public static final String AUTH_INVALID_REFRESH_TOKEN = "AUTH_INVALID_REFRESH_TOKEN";
    public static final String AUTH_MISSING_REFRESH_TOKEN = "AUTH_MISSING_REFRESH_TOKEN";
    public static final String USER_ALREADY_EXISTS = "USER_ALREADY_EXISTS";
    public static final String PROFILE_CREATION_FAILED = "PROFILE_CREATION_FAILED";

    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
    public static final String AUTH_UNAUTHORIZED = "AUTH_401";
    public static final String AUTH_FORBIDDEN = "AUTH_403";
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
}
