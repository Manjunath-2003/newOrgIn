package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.exception.InvalidRefreshTokenException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

    private final RedisTemplate<String, String> redisTemplate;

    public RefreshTokenService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String createRefreshToken(Long userId) {

        String token = UUID.randomUUID().toString();
        String key = buildKey(token);

        redisTemplate.opsForValue()
                .set(key, userId.toString(), REFRESH_TOKEN_TTL);

        return token;
    }

    public Long validateAndGetUserId(String refreshToken) {

        String key = buildKey(refreshToken);
        String userId = redisTemplate.opsForValue().get(key);

        if (userId == null) {
            throw new InvalidRefreshTokenException();
        }

        return Long.valueOf(userId);
    }

    public void revokeRefreshToken(String refreshToken) {
        redisTemplate.delete(buildKey(refreshToken));
    }

    private String buildKey(String token) {
        return "refresh_token:" + token;
    }
}
