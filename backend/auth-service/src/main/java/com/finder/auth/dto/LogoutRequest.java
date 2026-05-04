package com.finder.auth.dto;

import jakarta.validation.constraints.Size;

/**
 * Без access JWT: отзыв refresh. Поле optional — если пусто, сервер ничего не отзывает (клиент очищает локальное).
 */
public class LogoutRequest {

    @Size(max = 2000)
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
