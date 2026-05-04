package com.finder.profile.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.profile.service.ProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserRegisteredListener {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredListener.class);

    private final ObjectMapper objectMapper;
    private final ProfileService profileService;

    public UserRegisteredListener(ObjectMapper objectMapper, ProfileService profileService) {
        this.objectMapper = objectMapper;
        this.profileService = profileService;
    }

    @KafkaListener(
            topics = "${finder.profile.user-registered-topic:user.registered}",
            groupId = "finder-profile-user-registered"
    )
    public void onMessage(String json) {
        try {
            var payload = objectMapper.readValue(json, UserRegisteredEventPayload.class);
            profileService.applyUserRegisteredEvent(payload);
        } catch (Exception e) {
            log.error("Failed to process user.registered: {}", e.getMessage(), e);
        }
    }
}
