package com.finder.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finder.common.api.ApiResponse;
import com.finder.gateway.jwt.AccessTokenParser;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Публичные POST auth без JWT; остальные (и /ws с токеном в query) — валидный access JWT.
 * Пробрасывает {@code X-User-Id} и {@code X-User-Role}.
 */
@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final int ORDER = -100;

    private static final Set<String> AUTH_PUBLIC_EXACT = Set.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/auth/verify-email",
            "/api/auth/logout"
    );

    private final AccessTokenParser accessTokenParser;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtAuthenticationGlobalFilter(AccessTokenParser accessTokenParser) {
        this.accessTokenParser = accessTokenParser;
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull GatewayFilterChain chain) {
        var req = exchange.getRequest();
        var path = req.getPath().value();
        var method = req.getMethod();

        if (method == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }
        if (path.startsWith("/actuator/health")
                || path.startsWith("/actuator/health/")) {
            return chain.filter(exchange);
        }
        if (path.startsWith("/gateway/docs/")
                || path.equals("/gateway-api-docs.html")
                || path.equals("/favicon.ico")) {
            return chain.filter(exchange);
        }

        if (isAuthPublic(path, method)) {
            return chain.filter(exchange);
        }

        if (path.startsWith("/ws/")) {
            return handleWsOrFail(exchange, chain);
        }

        return handleBearerOrFail(
                exchange, chain, extractBearerToken(req.getHeaders().getFirst("Authorization"))
        );
    }

    private static boolean isAuthPublic(String path, HttpMethod method) {
        if (method == null) {
            return false;
        }
        return method == HttpMethod.POST && AUTH_PUBLIC_EXACT.contains(path);
    }

    private Mono<Void> handleWsOrFail(ServerWebExchange exchange, GatewayFilterChain chain) {
        var q = exchange.getRequest().getQueryParams();
        var token = firstNonBlank(q.getFirst("access_token"), q.getFirst("token"));
        if (token == null) {
            return authRequired(exchange, "Нужен access_token (JWT) в query для WebSocket");
        }
        return handleBearerOrFail(exchange, chain, token);
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return null;
    }

    private String extractBearerToken(String authorization) {
        if (authorization == null) {
            return null;
        }
        var t = authorization.trim();
        if (t.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return t.substring(7).trim();
        }
        return null;
    }

    private Mono<Void> handleBearerOrFail(
            ServerWebExchange exchange, GatewayFilterChain chain, String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return authRequired(exchange, "Нужен заголовок Authorization: Bearer <access_token>");
        }
        return Mono.fromCallable(() -> accessTokenParser.parse(accessToken))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(claims -> chain.filter(enrichWithClaims(exchange, claims.sub(), claims.role())))
                .onErrorResume(ExpiredJwtException.class, e -> authRequired(exchange, "Токен просрочен"))
                .onErrorResume(JwtException.class, e -> authRequired(exchange, "Недействительный токен"))
                .onErrorResume(IllegalStateException.class, e -> authRequired(exchange, e.getMessage()));
    }

    private ServerWebExchange enrichWithClaims(ServerWebExchange exchange, String sub, String role) {
        return exchange.mutate()
                .request(
                        r -> r.headers(
                                h -> {
                                    h.set("X-User-Id", sub);
                                    h.set("X-User-Role", role);
                                }
                        )
                )
                .build();
    }

    private Mono<Void> authRequired(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        var body = ApiResponse.fail("UNAUTHORIZED", message);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"success\":false,\"error\":{\"code\":\"UNAUTHORIZED\",\"message\":\"" + message + "\"}}")
                    .getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buf = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buf));
    }
}
