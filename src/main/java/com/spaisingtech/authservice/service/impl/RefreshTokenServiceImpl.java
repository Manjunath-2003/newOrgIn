package com.spaisingtech.authservice.service.impl;

import com.spaisingtech.authservice.exception.InvalidRefreshTokenException;
import com.spaisingtech.authservice.service.RefreshTokenService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@Slf4j
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);
    private static final String REDIS_KEY_PREFIX = "refresh_token:";
    private static final String MDC_TRACE_ID_KEY = "traceId";

    private final RedisTemplate<String, String> redisTemplate;

    public RefreshTokenServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;

        log.info(
                "RefreshTokenService initialized | ttlDays={} | store=Redis",
                REFRESH_TOKEN_TTL.toDays()
        );
    }

    @Override
    public String createRefreshToken(String userId) {

        String token = UUID.randomUUID().toString();
        String key = buildKey(token);

        redisTemplate.opsForValue()
                .set(key, userId, REFRESH_TOKEN_TTL);

        log.info(
                "Refresh token created userId={} traceId={}",
                userId,
                currentTraceId()
        );

        return token;
    }

    @Override
    public String validateAndGetUserId(String refreshToken) {

        String key = buildKey(refreshToken);
        String userId = redisTemplate.opsForValue().get(key);

        if (userId == null) {
            log.warn(
                    "Invalid or expired refresh token traceId={}",
                    currentTraceId()
            );
            throw new InvalidRefreshTokenException();
        }

        // DEBUG only — hot path
        if (log.isDebugEnabled()) {
            log.debug(
                    "Refresh token validated userId={} traceId={}",
                    userId,
                    currentTraceId()
            );
        }

        return userId;
    }

    @Override
    public void revokeRefreshToken(String refreshToken) {

        boolean deleted = Boolean.TRUE.equals(
                redisTemplate.delete(buildKey(refreshToken))
        );

        log.info(
                "Refresh token revoked success={} traceId={}",
                deleted,
                currentTraceId()
        );
    }

    private String buildKey(String token) {
        return REDIS_KEY_PREFIX + token;
    }

    private String currentTraceId() {
        String traceId = MDC.get(MDC_TRACE_ID_KEY);
        return (traceId != null && !traceId.isBlank()) ? traceId : "N/A";
    }
}
