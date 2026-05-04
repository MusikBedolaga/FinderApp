package com.finder.chat.kafka;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchEventPayloadDto {

    @JsonProperty("matchId")
    private UUID matchId;
    @JsonProperty("userA")
    private UUID userA;
    @JsonProperty("userB")
    private UUID userB;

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
}
