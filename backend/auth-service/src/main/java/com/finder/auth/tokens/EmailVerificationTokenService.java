package com.finder.auth.tokens;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

/**
 * Временные токены подтверждения email (redis: ev:{token} -> userId).
 */
@Service
public class EmailVerificationTokenService {

    private static final String PREFIX = "ev:";

    private final StringRedisTemplate redis;

    public EmailVerificationTokenService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public String issue(UUID userId) {
        var raw = new byte[32];
        ThreadLocalRandom.current().nextBytes(raw);
        var token = Base64Utils.encodeToUrlSafeString(raw);
        var key = PREFIX + token;
        redis.opsForValue().set(key, userId.toString(), Duration.ofHours(48));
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
}
