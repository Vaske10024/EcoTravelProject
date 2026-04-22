package org.example.gatewayservice.filter;

import lombok.RequiredArgsConstructor;
import org.example.gatewayservice.service.InMemoryRequestRateLimiter;
import org.example.gatewayservice.service.InMemoryRequestRateLimiter.RateLimitDecision;
import org.example.gatewayservice.util.GatewayErrorResponseWriter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class RateLimitGlobalFilter implements GlobalFilter, Ordered {

    private final InMemoryRequestRateLimiter rateLimiter;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        HttpMethod method = exchange.getRequest().getMethod();
        String clientIdentifier = resolveClientIdentifier(exchange);

        RateLimitDecision decision = rateLimiter.evaluate(clientIdentifier, path, method);
        if (decision.isAllowed()) {
            return chain.filter(exchange);
        }

        exchange.getResponse().getHeaders().set("Retry-After", String.valueOf(decision.getRetryAfterSeconds()));
        return GatewayErrorResponseWriter.write(
                exchange,
                HttpStatus.TOO_MANY_REQUESTS,
                "Prekoracen je dozvoljeni broj zahteva u kratkom vremenskom periodu."
        );
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private String resolveClientIdentifier(ServerWebExchange exchange) {
        String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-KEY");
        if (StringUtils.hasText(apiKey)) {
            return "APIKEY:" + apiKey.trim();
        }

        String forwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return "IP:" + forwardedFor.split(",")[0].trim();
        }

        if (exchange.getRequest().getRemoteAddress() != null) {
            return "IP:" + exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }

        return "IP:unknown";
    }
}