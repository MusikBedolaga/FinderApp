package com.finder.auth.kafka;

import com.finder.auth.config.AuthAppProperties;
import com.finder.auth.domain.UserEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserRegisteredKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredKafkaProducer.class);

    private final KafkaTemplate<String, String> kafka;
    private final AuthAppProperties appProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserRegisteredKafkaProducer(KafkaTemplate<String, String> kafka, AuthAppProperties appProperties) {
        this.kafka = kafka;
        this.appProperties = appProperties;
    }

    public void send(UserEntity user) {
        var payload = UserRegisteredEventPayload.of(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getAge(),
                user.getGender(),
                user.getCreatedAt());
        try {
            var json = objectMapper.writeValueAsString(payload);
            var topic = appProperties.getUserRegisteredTopic();
            kafka.send(topic, user.getId().toString(), json);
        } catch (JsonProcessingException e) {
            log.error("Cannot serialize user.registered", e);
        } catch (Exception e) {
            log.error("Kafka user.registered failed", e);
        }
    }
}
