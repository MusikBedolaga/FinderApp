package com.finder.chat.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("messages")
@CompoundIndex(name = "chat_time", def = "{'chatId': 1, 'createdAt': -1}")
public class MessageDocument {

    @Id
    private String id;

    @Indexed
    private String chatId;

    private String senderId;
    private String text;

    private MessageStatus status = MessageStatus.SENT;

    private Double toxicityScore;

    private Instant createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public Double getToxicityScore() {
        return toxicityScore;
    }

    public void setToxicityScore(Double toxicityScore) {
        this.toxicityScore = toxicityScore;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public static MessageDocument createSent(
            String chatId, UUID sender, String text, double toxicityScore) {
        var m = new MessageDocument();
        m.setId(UUID.randomUUID().toString());
        m.setChatId(chatId);
        m.setSenderId(sender.toString());
        m.setText(text);
        m.setStatus(MessageStatus.SENT);
        m.setToxicityScore(toxicityScore);
        m.setCreatedAt(Instant.now());
        return m;
    }
}
