package com.finder.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "finder.auth")
public class AuthAppProperties {

    /**
     * MVP: отдавать токен подтверждения email в ответе регистрации (без письма).
     */
    private boolean exposeEmailVerificationTokenInResponse = false;

    private String userRegisteredTopic = "user.registered";

    public boolean isExposeEmailVerificationTokenInResponse() {
        return exposeEmailVerificationTokenInResponse;
    }

    public void setExposeEmailVerificationTokenInResponse(boolean exposeEmailVerificationTokenInResponse) {
        this.exposeEmailVerificationTokenInResponse = exposeEmailVerificationTokenInResponse;
    }

    public String getUserRegisteredTopic() {
        return userRegisteredTopic;
    }

    public void setUserRegisteredTopic(String userRegisteredTopic) {
        this.userRegisteredTopic = userRegisteredTopic;
    }
}
