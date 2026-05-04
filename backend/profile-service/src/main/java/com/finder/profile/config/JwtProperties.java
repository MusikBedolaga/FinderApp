package com.finder.profile.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "finder.jwt")
public class JwtProperties {

    private String secret = "dev-local-must-be-at-least-32-chars-for-hs256-abc";

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }
}
