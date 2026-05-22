package com.finder.gateway.filter;

import java.util.List;

import org.springframework.cloud.gateway.filter.headers.HttpHeadersFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Component
public class CorsHttpHeadersFilter implements HttpHeadersFilter {

    @Override
    public HttpHeaders filter(HttpHeaders input, ServerWebExchange exchange) {
        var output = new HttpHeaders();
        output.putAll(input);
        dedupe(output, HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        dedupe(output, HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
        return output;
    }

    @Override
    public boolean supports(Type type) {
        return type == Type.RESPONSE;
    }

    private void dedupe(HttpHeaders headers, String name) {
        var values = headers.get(name);
        if (values != null && values.size() > 1) {
            headers.put(name, List.of(values.get(0)));
        }
    }
}
