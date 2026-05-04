package com.finder.match.client;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.match.config.ProfileClientProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProfileClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ProfileClient(ProfileClientProperties props, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    /**
     * Мой профиль (фильтры, координаты) — для match-service.
     */
    public ProfileMeClientDto getMyProfile(String authorizationBearer) {
        try {
            var body = get("/api/profiles/me", authorizationBearer);
            if (body == null || !body.path("success").asBoolean(false) || body.path("data").isMissingNode()) {
                return null;
            }
            return objectMapper.treeToValue(body.path("data"), ProfileMeClientDto.class);
        } catch (Exception e) {
            return null;
        }
    }

    public List<ProfileCard> discover(String authorizationBearer, String excludesCsv, int limit) {
        try {
            var body = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/profiles/discover")
                            .queryParam("excludes", excludesCsv == null ? "" : excludesCsv)
                            .queryParam("limit", limit)
                            .build()
                    )
                    .header("Authorization", authorizationBearer)
                    .retrieve()
                    .body(String.class);
            var root = body == null ? null : objectMapper.readTree(body);
            if (root == null || !root.path("success").asBoolean(false) || !root.has("data")) {
                return List.of();
            }
            return objectMapper.convertValue(root.path("data"), new TypeReference<List<ProfileCard>>() { });
        } catch (Exception e) {
            return List.of();
        }
    }

    private com.fasterxml.jackson.databind.JsonNode get(String path, String authorizationBearer) {
        try {
            var body = restClient.get()
                    .uri(path)
                    .header("Authorization", authorizationBearer)
                    .retrieve()
                    .body(String.class);
            if (body == null) {
                return null;
            }
            return objectMapper.readTree(body);
        } catch (Exception e) {
            return null;
        }
    }
}
