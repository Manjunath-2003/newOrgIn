package com.spaisingtech.authservice.service.impl;

import com.spaisingtech.authservice.entity.User;
import com.spaisingtech.authservice.service.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class JwtGeneratorImpl implements JwtService {

    private static final String MDC_TRACE_ID_KEY = "traceId";
    private static final long ACCESS_TOKEN_TTL_MS = 15 * 60 * 1000; // 15 minutes

    private final Key signingKey;

    public JwtGeneratorImpl(@Value("${jwt.secret}") String secret) {

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least 32 characters"
            );
        }

        this.signingKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        // Startup log only (safe, no secret leaked)
        log.info(
                "JWT signing key initialized | algorithm=HMAC-SHA | tokenTTL={}min",
                ACCESS_TOKEN_TTL_MS / 60000
        );
    }

    @Override
    public String generateAccessToken(User user, List<String> roles) {

        // DEBUG only — safe for lower environments
        if (log.isDebugEnabled()) {
            log.debug(
                    "Generating access token userId={} rolesCount={} traceId={}",
                    user.getId(),
                    roles != null ? roles.size() : 0,
                    currentTraceId()
            );
        }

        return Jwts.builder()
                .setSubject(user.getId())
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_TTL_MS))
                .signWith(signingKey)
                .compact();
    }

    private String currentTraceId() {
        String traceId = MDC.get(MDC_TRACE_ID_KEY);
        return (traceId != null && !traceId.isBlank()) ? traceId : "N/A";
    }
}
