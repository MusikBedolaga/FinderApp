package com.finder.gateway.jwt;

import java.nio.charset.StandardCharsets;

import com.finder.gateway.config.GatewayJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

/**
 * HMAC-SHA256 HS256, как в auth {@code JwtService} (jjwt)
 */
@Component
public class AccessTokenParser {

    private final GatewayJwtProperties properties;

    public AccessTokenParser(GatewayJwtProperties properties) {
        this.properties = properties;
    }

    public AccessTokenClaims parse(String accessToken) {
        var key = Keys.hmacShaKeyFor(utf8OrThrow());
        Claims c = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(accessToken)
                .getPayload();
        String sub = c.getSubject();
        String role = c.get("role", String.class);
        if (sub == null) {
            sub = "";
        }
        if (role == null) {
            role = "";
        }
        return new AccessTokenClaims(sub, role);
    }

    private byte[] utf8OrThrow() {
        var b = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (b.length < 32) {
            throw new IllegalStateException("finder.jwt.secret must be at least 32 bytes");
        }
        return b;
    }
}
