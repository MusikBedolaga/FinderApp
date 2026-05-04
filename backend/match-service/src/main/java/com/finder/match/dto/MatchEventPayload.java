package com.finder.match.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Событие в Kafka: по умолчанию топик {@link com.finder.match.kafka.Topics#MATCH_CREATED} (совпадает с chat-service).
 */
public class MatchEventPayload {

    @JsonProperty("matchId")
    private UUID matchId;
    @JsonProperty("userA")
    private UUID userA;
    @JsonProperty("userB")
    private UUID userB;
    @JsonProperty("createdAt")
    private String createdAt;

    public MatchEventPayload() {
    }

    public MatchEventPayload(UUID matchId, UUID userA, UUID userB, Instant createdAt) {
        this.matchId = matchId;
        this.userA = userA;
        this.userB = userB;
        this.createdAt = createdAt != null ? createdAt.toString() : null;
    }

    public UUID getMatchId() {
        return matchId;
    }

    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
    }

    public UUID getUserA() {
        return userA;
    }

    public void setUserA(UUID userA) {
        this.userA = userA;
    }

    public UUID getUserB() {
        return userB;
    }

    public void setUserB(UUID userB) {
        this.userB = userB;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
