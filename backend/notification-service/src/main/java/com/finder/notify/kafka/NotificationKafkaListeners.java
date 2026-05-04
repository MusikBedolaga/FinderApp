package com.finder.notify.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.notify.service.NotificationPersistenceService;
import com.finder.notify.service.NotificationType;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Kafka → PostgreSQL уведомления (без реальной доставки push/email).
 */
@Component
public class NotificationKafkaListeners {

    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaListeners.class);

    private final NotificationPersistenceService notifications;
    private final ObjectMapper objectMapper;

    public NotificationKafkaListeners(
            NotificationPersistenceService notifications, ObjectMapper objectMapper) {
        this.notifications = notifications;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = Topics.USER_REGISTERED,
            groupId = "notif-user-registered",
            containerFactory = "notifListener"
    )
    @Transactional
    public void onUserRegistered(ConsumerRecord<String, String> rec) {
        try {
            JsonNode n = objectMapper.readTree(rec.value());
            if (!n.hasNonNull("userId")) {
                return;
            }
            var userId = UUID.fromString(n.get("userId").asText());
            var name = n.path("firstName").asText("");
            notifications.create(
                    userId,
                    NotificationType.USER_REGISTERED,
                    "Добро пожаловать в Finder",
                    name.isBlank()
                            ? "Регистрация прошла успешно."
                            : "Привет, " + name + "! Регистрация прошла успешно."
            );
        } catch (Exception e) {
            log.error("user.registered consumer failed", e);
        }
    }

    @KafkaListener(
            topics = Topics.MATCH_CREATED,
            groupId = "notif-matches",
            containerFactory = "notifListener"
    )
    @Transactional
    public void onMatchCreated(ConsumerRecord<String, String> rec) {
        try {
            JsonNode n = objectMapper.readTree(rec.value());
            var a = UUID.fromString(n.get("userA").asText());
            var b = UUID.fromString(n.get("userB").asText());
            String matchInfo = n.hasNonNull("matchId") ? " id " + n.get("matchId").asText() : "";
            notifications.create(
                    a,
                    NotificationType.MATCH,
                    "Новый матч",
                    "У вас взаимный лайк — можно начать чат." + matchInfo
            );
            notifications.create(
                    b,
                    NotificationType.MATCH,
                    "Новый матч",
                    "У вас взаимный лайк — можно начать чат." + matchInfo
            );
        } catch (Exception e) {
            log.error("match.created consumer failed", e);
        }
    }

    @KafkaListener(
            topics = Topics.MESSAGE_CREATED,
            groupId = "notif-message-created",
            containerFactory = "notifListener"
    )
    @Transactional
    public void onMessageCreated(ConsumerRecord<String, String> rec) {
        try {
            JsonNode n = objectMapper.readTree(rec.value());
            if (!n.hasNonNull("recipientId")) {
                return;
            }
            var to = UUID.fromString(n.get("recipientId").asText());
            var text = n.path("text").asText("");
            var preview = text.length() > 200 ? text.substring(0, 200) + "…" : text;
            notifications.create(
                    to,
                    NotificationType.MESSAGE,
                    "Новое сообщение",
                    preview.isEmpty() ? "Вам написали." : preview
            );
        } catch (Exception e) {
            log.error("message.created consumer failed", e);
        }
    }

    @KafkaListener(
            topics = Topics.MESSAGE_BLOCKED,
            groupId = "notif-message-blocked",
            containerFactory = "notifListener"
    )
    @Transactional
    public void onMessageBlocked(ConsumerRecord<String, String> rec) {
        try {
            JsonNode n = objectMapper.readTree(rec.value());
            if (!n.hasNonNull("senderId")) {
                return;
            }
            var sender = UUID.fromString(n.get("senderId").asText());
            double score = n.has("score") ? n.get("score").asDouble(0) : 0;
            var preview = n.path("preview").asText("");
            notifications.create(
                    sender,
                    NotificationType.MESSAGE_BLOCKED,
                    "Сообщение не отправлено",
                    String.format(
                            "Текст отклонён модерацией (токсичность %.2f). Черновик: %s",
                            score,
                            preview.isEmpty() ? "—" : preview
                    )
            );
        } catch (Exception e) {
            log.error("message.blocked consumer failed", e);
        }
    }
}
