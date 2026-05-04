package com.finder.auth.jwt;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import com.finder.auth.config.JwtProperties;
import com.finder.auth.domain.UserRole;
import com.finder.auth.domain.UserStatus;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
    }

    public String createAccessToken(UUID userId, UserRole role, UserStatus status) {
        var key = Keys.hmacShaKeyFor(utf8OrThrow());
        var now = Instant.now();
        var exp = now.plusSeconds(properties.getAccessTokenMinutes() * 60);
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userId.toString())
                .claim("role", role.name())
                .claim("status", status.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public UUID parseUserId(String token) {
        var key = Keys.hmacShaKeyFor(utf8OrThrow());
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return UUID.fromString(claims.getSubject());
    }

    private byte[] utf8OrThrow() {
        var b = properties.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (b.length < 32) {
            throw new IllegalStateException("finder.jwt.secret must be at least 32 bytes");
        }
        return b;
    }
}
