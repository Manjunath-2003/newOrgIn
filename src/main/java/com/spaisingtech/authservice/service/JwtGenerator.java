package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.entities.Role;
import com.spaisingtech.authservice.entities.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

    @Component
    public class JwtGenerator {

        private final Key signingKey;

        public JwtGenerator(@Value("${jwt.secret}") String secret) {

            if (secret == null || secret.length() < 32) {
                throw new IllegalStateException(
                        "JWT_SECRET must be at least 256 bits (32 characters)"
                );
            }

            this.signingKey = Keys.hmacShaKeyFor(
                    secret.getBytes(StandardCharsets.UTF_8)
            );
        }

        public String generateAccessToken(User user) {

            List<String> roles = user.getRoles()
                    .stream()
                    .map(Role::getName)
                    .toList();

            return Jwts.builder()
                    .setSubject(user.getId().toString())
                    .claim("roles", roles)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
                    .signWith(signingKey)
                    .compact();
        }
    }


