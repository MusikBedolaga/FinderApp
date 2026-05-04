package com.finder.profile.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.profile.config.ProfileAppProperties;
import com.finder.profile.domain.ProfileDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProfileUpdatedProducer {

    private static final Logger log = LoggerFactory.getLogger(ProfileUpdatedProducer.class);

    private final KafkaTemplate<String, String> kafka;
    private final ProfileAppProperties properties;
    private final ObjectMapper objectMapper;

    public ProfileUpdatedProducer(
            KafkaTemplate<String, String> kafka,
            ProfileAppProperties properties,
            ObjectMapper objectMapper) {
        this.kafka = kafka;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public void send(ProfileDocument doc) {
        if (doc.getId() == null) {
            return;
        }
        try {
            var json = ProfileUpdatedPayload.of(doc).toJson(objectMapper);
            var topic = properties.getProfileUpdatedTopic();
            kafka.send(topic, doc.getUserId(), json);
        } catch (Exception e) {
            log.error("Kafka profile.updated failed for user {}", doc.getUserId(), e);
        }
    }
}
