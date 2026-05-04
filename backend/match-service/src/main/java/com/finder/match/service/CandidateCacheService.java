package com.finder.match.service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.match.client.ProfileCard;
import com.finder.match.config.MatchAppProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class CandidateCacheService {

    private static final String KEY_PREFIX = "match:candidates:v1:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final MatchAppProperties appProperties;

    public CandidateCacheService(
            StringRedisTemplate redis, ObjectMapper objectMapper, MatchAppProperties appProperties) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.appProperties = appProperties;
    }

    public Optional<List<ProfileCard>> get(UUID userId) {
        var raw = redis.opsForValue().get(KEY_PREFIX + userId);
        if (raw == null || raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(
                    objectMapper.readValue(raw, new TypeReference<List<ProfileCard>>() { }));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void put(UUID userId, List<ProfileCard> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        try {
            var json = objectMapper.writeValueAsString(candidates);
            var ttl = Math.max(30, appProperties.getCandidateCacheTtlSeconds());
            redis.opsForValue().set(KEY_PREFIX + userId, json, Duration.ofSeconds(ttl));
        } catch (Exception ignored) {
            // пропускаем кэш
        }
    }

    public void evict(UUID userId) {
        redis.delete(KEY_PREFIX + userId);
    }
}
