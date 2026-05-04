package com.finder.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ошибки API: {@link com.finder.common.exception.RestExceptionSupport} (модуль finder-common).
 */
@SpringBootApplication(scanBasePackages = "com.finder")
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
