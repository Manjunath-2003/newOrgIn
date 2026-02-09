package com.spaisingtech.authservice.service.impl;

import com.spaisingtech.authservice.exception.custom.InvalidRefreshTokenException;
import com.spaisingtech.authservice.service.RefreshTokenService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

    private final RedisTemplate<String, String> redisTemplate;

    public RefreshTokenServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String createRefreshToken(String userId) {

        String token = UUID.randomUUID().toString();
        String key = buildKey(token);

        redisTemplate.opsForValue()
                .set(key, userId, REFRESH_TOKEN_TTL);

        return token;
    }

    @Override
    public String validateAndGetUserId(String refreshToken) {
        String key = buildKey(refreshToken);
        String userId = redisTemplate.opsForValue().get(key);

        if (userId == null) {
            throw new InvalidRefreshTokenException();
        }

        return userId;
    }

    @Override
    public void revokeRefreshToken(String refreshToken) {
        redisTemplate.delete(buildKey(refreshToken));
    }

    private String buildKey(String token) {
        return "refresh_token:" + token;
    }
}
