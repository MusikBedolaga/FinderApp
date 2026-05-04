package com.finder.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finder.jwt")
public class GatewayJwtProperties {

    /** HMAC 256, совпадает с auth-service */
    private String secret = "dev-local-must-be-at-least-32-chars-for-hs256-abc";

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }
}
