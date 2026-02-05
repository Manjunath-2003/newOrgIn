package com.spaisingtech.authservice.service;

public interface RefreshTokenService {

    String createRefreshToken(String userId);

    String validateAndGetUserId(String refreshToken);

    void revokeRefreshToken(String refreshToken);
}
