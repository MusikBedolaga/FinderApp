package com.finder.admin.kafka;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.admin.moderation.BlockedMessageEntity;
import com.finder.admin.moderation.BlockedMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сохраняет события токсичного сообщения (см. chat-service {@code MessageEventProducer#messageBlocked}).
 */
@Component
public class AdminMessageBlockedListener {

    private static final Logger log = LoggerFactory.getLogger(AdminMessageBlockedListener.class);

    private final ObjectMapper objectMapper;
    private final BlockedMessageRepository blockedMessageRepository;

    public AdminMessageBlockedListener(
            ObjectMapper objectMapper, BlockedMessageRepository blockedMessageRepository) {
        this.objectMapper = objectMapper;
        this.blockedMessageRepository = blockedMessageRepository;
    }

    @KafkaListener(
            topics = AdminTopics.MESSAGE_BLOCKED,
            groupId = "admin-message-blocked",
            containerFactory = "adminListener"
    )
    @Transactional
    public void onMessageBlocked(ConsumerRecord<String, String> rec) {
        try {
            JsonNode n = objectMapper.readTree(rec.value());
            if (!n.hasNonNull("senderId") || !n.hasNonNull("chatId")) {
                return;
            }
            var e = new BlockedMessageEntity();
            e.setId(UUID.randomUUID());
            e.setChatId(n.get("chatId").asText());
            e.setSenderId(UUID.fromString(n.get("senderId").asText()));
            e.setScore(n.has("score") ? n.get("score").asDouble(0) : 0);
            e.setPreview(n.path("preview").asText(""));
            e.setCreatedAt(Instant.now());
            blockedMessageRepository.save(e);
        } catch (Exception e) {
            log.error("admin message.blocked consumer failed", e);
        }
    }
}
