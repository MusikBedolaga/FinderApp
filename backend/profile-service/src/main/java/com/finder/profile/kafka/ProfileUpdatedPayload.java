package com.finder.profile.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.profile.domain.ProfileDocument;

import java.time.Instant;

/**
 * Событие {@code profile.updated} — другим сервисам (мэтч, уведомления).
 */
public class ProfileUpdatedPayload {

    @JsonProperty("userId")
    private String userId;
    @JsonProperty("profileId")
    private String profileId;
    @JsonProperty("updatedAt")
    private String updatedAt;

    public static ProfileUpdatedPayload of(ProfileDocument doc) {
        var p = new ProfileUpdatedPayload();
        p.userId = doc.getUserId();
        p.profileId = doc.getId();
        p.updatedAt = (doc.getUpdatedAt() != null ? doc.getUpdatedAt() : Instant.now()).toString();
        return p;
    }

    public String toJson(ObjectMapper objectMapper) throws JsonProcessingException {
        return objectMapper.writeValueAsString(this);
    }

    public String getUserId() {
        return userId;
    }
}
