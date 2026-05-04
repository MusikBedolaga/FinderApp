package com.finder.admin.dto;

import java.time.Instant;
import java.util.UUID;

public class BlockedMessageView {

    private UUID id;
    private String chatId;
    private UUID senderId;
    private double score;
    private String preview;
    private Instant createdAt;

    public BlockedMessageView() {
    }

    public BlockedMessageView(
            UUID id, String chatId, UUID senderId, double score, String preview, Instant createdAt) {
        this.id = id;
        this.chatId = chatId;
        this.senderId = senderId;
        this.score = score;
        this.preview = preview;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
