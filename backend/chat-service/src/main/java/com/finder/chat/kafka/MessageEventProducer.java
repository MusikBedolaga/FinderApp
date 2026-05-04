package com.finder.chat.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class MessageEventProducer {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public MessageEventProducer(KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
        this.kafka = kafka;
        this.objectMapper = objectMapper;
    }

    /**
     * Уведомления (существующий consumer notification-service).
     */
    public void newMessageForNotification(
            String chatId, UUID sender, UUID recipient, String preview) {
        try {
            var json = objectMapper.writeValueAsString(
                    Map.of(
                            "chatId", chatId,
                            "senderId", sender.toString(),
                            "recipientId", recipient.toString(),
                            "preview", preview
                    )
            );
            kafka.send(Topics.MESSAGE_NEW_FOR_NOTIFICATION, chatId, json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("message event json", e);
        }
    }

    public void messageCreated(
            String messageId,
            String chatId,
            UUID senderId,
            UUID recipientId,
            String text,
            double toxicityScore,
            String createdAtIso) {
        var m = new LinkedHashMap<String, Object>();
        m.put("messageId", messageId);
        m.put("chatId", chatId);
        m.put("senderId", senderId.toString());
        m.put("recipientId", recipientId.toString());
        m.put("text", text);
        m.put("toxicityScore", toxicityScore);
        m.put("createdAt", createdAtIso);
        sendJson(Topics.MESSAGE_CREATED, chatId, m);
    }

    public void messageBlocked(
            String chatId, UUID senderId, String textSample, double score) {
        var m = new LinkedHashMap<String, Object>();
        m.put("chatId", chatId);
        m.put("senderId", senderId.toString());
        m.put("score", score);
        m.put("preview", textSample == null ? "" : textSample);
        sendJson(Topics.MESSAGE_BLOCKED, chatId, m);
    }

    private void sendJson(String topic, String key, Object payload) {
        try {
            var json = objectMapper.writeValueAsString(payload);
            kafka.send(topic, key, json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Kafka json", e);
        }
    }
}
