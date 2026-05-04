package com.finder.match.kafka;

import com.finder.match.domain.MatchEntity;
import com.finder.match.domain.SwipeEntity;
import com.finder.match.dto.MatchEventPayload;
import com.finder.match.dto.SwipeEventPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MatchEventProducer {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public MatchEventProducer(KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
        this.kafka = kafka;
        this.objectMapper = objectMapper;
    }

    public void matchCreated(MatchEntity m) {
        try {
            var payload = new MatchEventPayload(m.getId(), m.getUserA(), m.getUserB(), m.getCreatedAt());
            var json = objectMapper.writeValueAsString(payload);
            kafka.send(Topics.MATCH_CREATED, m.getId().toString(), json);
        } catch (Exception e) {
            throw new IllegalStateException("Сериализация match.created", e);
        }
    }

    public void swipeCreated(SwipeEntity s) {
        try {
            var p = SwipeEventPayload.of(s);
            var json = objectMapper.writeValueAsString(p);
            kafka.send(Topics.SWIPE_CREATED, s.getId().toString(), json);
        } catch (Exception e) {
            throw new IllegalStateException("Сериализация swipe.created", e);
        }
    }
}
