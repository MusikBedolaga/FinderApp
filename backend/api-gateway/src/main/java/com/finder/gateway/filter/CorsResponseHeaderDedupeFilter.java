package com.finder.gateway.filter;

import java.util.List;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class CorsResponseHeaderDedupeFilter implements GlobalFilter, Ordered {

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull GatewayFilterChain chain) {
        exchange.getResponse().beforeCommit(() -> {
            dedupe(exchange.getResponse().getHeaders(), HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
            dedupe(exchange.getResponse().getHeaders(), HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
            return Mono.empty();
        });
        return chain.filter(exchange);
    }

    private void dedupe(HttpHeaders headers, String name) {
        var values = headers.get(name);
        if (values != null && values.size() > 1) {
            headers.put(name, List.of(values.get(0)));
        }
    }
}
