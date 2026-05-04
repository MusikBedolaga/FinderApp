package com.finder.match.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finder.match.domain.SwipeEntity;

/**
 * Событие в Kafka: список топиков см. {@link com.finder.match.kafka.Topics#SWIPE_CREATED}.
 */
public class SwipeEventPayload {

    @JsonProperty("swipeId")
    private UUID swipeId;
    @JsonProperty("fromUserId")
    private UUID fromUserId;
    @JsonProperty("toUserId")
    private UUID toUserId;
    @JsonProperty("type")
    private String type;
    @JsonProperty("createdAt")
    private String createdAt;

    public static SwipeEventPayload of(SwipeEntity s) {
        var p = new SwipeEventPayload();
        p.swipeId = s.getId();
        p.fromUserId = s.getFromUserId();
        p.toUserId = s.getToUserId();
        p.type = s.getType().name();
        p.createdAt = s.getCreatedAt().toString();
        return p;
    }

    public UUID getSwipeId() {
        return swipeId;
    }

    public UUID getFromUserId() {
        return fromUserId;
    }

    public UUID getToUserId() {
        return toUserId;
    }

    public String getType() {
        return type;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
