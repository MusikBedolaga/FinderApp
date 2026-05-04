package com.finder.match.dto;

import java.time.Instant;
import java.util.UUID;

import com.finder.match.domain.MatchStatus;

public class MatchItemResponse {

    private UUID matchId;
    private UUID otherUserId;
    private MatchStatus status;
    private Instant createdAt;

    public MatchItemResponse() {}

    public MatchItemResponse(UUID matchId, UUID otherUserId, MatchStatus status, Instant createdAt) {
        this.matchId = matchId;
        this.otherUserId = otherUserId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getMatchId() {
        return matchId;
    }

    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
    }

    public UUID getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(UUID otherUserId) {
        this.otherUserId = otherUserId;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
