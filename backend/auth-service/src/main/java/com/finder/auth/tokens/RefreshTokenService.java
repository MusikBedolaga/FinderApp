package com.finder.auth.tokens;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.finder.auth.config.JwtProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

@Service
public class RefreshTokenService {

    private static final String PREFIX = "rt:";

    private final StringRedisTemplate redis;
    private final JwtProperties jwtProperties;

    public RefreshTokenService(StringRedisTemplate redis, JwtProperties jwtProperties) {
        this.redis = redis;
        this.jwtProperties = jwtProperties;
    }

    public String issue(UUID userId) {
        var raw = new byte[48];
        ThreadLocalRandom.current().nextBytes(raw);
        var token = Base64Utils.encodeToUrlSafeString(raw);
        var key = PREFIX + token;
        Duration ttl = Duration.ofDays(jwtProperties.getRefreshTokenDays());
        redis.opsForValue().set(key, userId.toString(), ttl);
        return token;
    }

    public Optional<UUID> validateAndDelete(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        var key = PREFIX + token;
        var v = redis.opsForValue().getAndDelete(key);
        if (v == null) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(v));
    }

    /** Инвалидация refresh (logout) без «поглощения» токена при следующем login. */
    public void revoke(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        redis.delete(PREFIX + token);
    }
}
