package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.exception.InvalidRefreshTokenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@Slf4j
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
        log.debug("Validating refresh token, present={}", refreshToken != null);

        String key = buildKey(refreshToken);
        String userId = redisTemplate.opsForValue().get(key);

        if (userId == null) {
            log.error("Invalid refresh token: not found in Redis");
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
