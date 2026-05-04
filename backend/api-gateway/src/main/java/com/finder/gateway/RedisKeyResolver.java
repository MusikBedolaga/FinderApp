package com.finder.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class RedisKeyResolver {

    @Bean
    public KeyResolver userKeyResolver() {
        return (ServerWebExchange exchange) -> {
            var auth = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (auth != null && !auth.isBlank()) {
                return Mono.just("auth:" + Math.floorMod(auth.hashCode(), 10_000_000));
            }
            var ip = exchange.getRequest()
                    .getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "na";
            return Mono.just("ip:" + ip);
        };
    }
}
