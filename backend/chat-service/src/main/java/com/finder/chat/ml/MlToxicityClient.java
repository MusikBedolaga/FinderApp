package com.finder.chat.ml;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.finder.chat.config.MlClientProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class MlToxicityClient {

    private final URI predictUri;
    private final ObjectMapper objectMapper;

    public MlToxicityClient(MlClientProperties properties, ObjectMapper objectMapper) {
        this.predictUri = URI.create(properties.getBaseUrl() + "/predict");
        this.objectMapper = objectMapper;
    }

    public MlToxicityResult predict(String text) {
        var payload = json(Map.of("text", text));
        try {
            var body = payload.getBytes(StandardCharsets.UTF_8);
            var connection = (HttpURLConnection) predictUri.toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            try (var out = connection.getOutputStream()) {
                out.write(body);
            }
            var status = connection.getResponseCode();
            var responseBody = readResponse(connection, status);
            if (status >= 400) {
                throw new IllegalStateException("ML /predict failed: " + status + " " + responseBody);
            }
            return objectMapper.readValue(responseBody, MlToxicityResult.class);
        } catch (IOException e) {
            throw new IllegalStateException("ML request failed", e);
        }
    }

    private String readResponse(HttpURLConnection connection, int status) throws IOException {
        var stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        if (stream == null) {
            return "";
        }
        try (stream) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("ML request json", e);
        }
    }

    public static class MlToxicityResult {
        private double score;
        @JsonProperty("ban")
        private boolean ban;

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }

        public boolean isBan() {
            return ban;
        }

        public void setBan(boolean ban) {
            this.ban = ban;
        }
    }
}
