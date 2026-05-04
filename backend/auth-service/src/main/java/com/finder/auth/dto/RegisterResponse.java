package com.finder.auth.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Токены + опциональный токен подтверждения email (MVP, см. finder.auth).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegisterResponse {

    private String accessToken;
    private String refreshToken;
    private long expiresInSeconds;
    private UUID userId;
    /** Возвращается только при {@code finder.auth.expose-email-verification-token-in-response=true}. */
    private String emailVerificationToken;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public void setExpiresInSeconds(long expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmailVerificationToken() {
        return emailVerificationToken;
    }

    public void setEmailVerificationToken(String emailVerificationToken) {
        this.emailVerificationToken = emailVerificationToken;
    }
}
