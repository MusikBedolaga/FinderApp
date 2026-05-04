package com.finder.admin.dto;

import java.time.Instant;
import java.util.UUID;

public class ComplaintMvpView {

    private UUID id;
    private UUID reporterId;
    private UUID targetUserId;
    private String reason;
    private String details;
    private String status;
    private Instant createdAt;

    public ComplaintMvpView() {
    }

    public ComplaintMvpView(
            UUID id,
            UUID reporterId,
            UUID targetUserId,
            String reason,
            String details,
            String status,
            Instant createdAt) {
        this.id = id;
        this.reporterId = reporterId;
        this.targetUserId = targetUserId;
        this.reason = reason;
        this.details = details;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getReporterId() {
        return reporterId;
    }

    public void setReporterId(UUID reporterId) {
        this.reporterId = reporterId;
    }

    public UUID getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(UUID targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
