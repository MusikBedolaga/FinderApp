package com.finder.chat.kafka;

import com.finder.chat.domain.ChatDocument;
import com.finder.chat.repo.ChatRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class MatchCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(MatchCreatedListener.class);
    private final ChatRepository chatRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MatchCreatedListener(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @KafkaListener(
            topics = Topics.MATCH_CREATED,
            groupId = "chat-service-matches",
            containerFactory = "kafkaListener"
    )
    public void onMatch(ConsumerRecord<String, String> rec) {
        try {
            var p = objectMapper.readValue(rec.value(), MatchEventPayloadDto.class);
            if (p.getMatchId() == null) {
                return;
            }
            if (chatRepository.findByMatchId(p.getMatchId().toString()).isPresent()) {
                return;
            }
            var c = new ChatDocument();
            c.setId(UUID.randomUUID().toString());
            c.setMatchId(p.getMatchId().toString());
            c.setParticipantIds(
                    List.of(p.getUserA().toString(), p.getUserB().toString())
            );
            var now = Instant.now();
            c.setCreatedAt(now);
            c.setUpdatedAt(now);
            c.setLastMessageAt(now);
            c.setLastMessagePreview("");
            chatRepository.save(c);
        } catch (Exception e) {
            log.error("match listener failed", e);
        }
    }
}
