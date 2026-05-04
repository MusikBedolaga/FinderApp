package com.finder.match.dto;

import java.util.UUID;

import com.finder.match.domain.SwipeType;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SwipeRequest")
public class SwipeRequest {

    @NotNull
    private UUID targetUserId;

    @NotNull
    private SwipeType type;

    public UUID getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(UUID targetUserId) {
        this.targetUserId = targetUserId;
    }

    public SwipeType getType() {
        return type;
    }

    public void setType(SwipeType type) {
        this.type = type;
    }
}
