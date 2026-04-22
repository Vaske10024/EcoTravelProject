package org.example.gatewayservice.filter;

import lombok.RequiredArgsConstructor;
import org.example.gatewayservice.config.GatewaySecurityProperties;
import org.example.gatewayservice.dto.AuthValidationResponse;
import org.example.gatewayservice.exception.GatewayHttpException;
import org.example.gatewayservice.service.AuthServiceClient;
import org.example.gatewayservice.util.GatewayErrorResponseWriter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private final GatewaySecurityProperties securityProperties;
    private final AuthServiceClient authServiceClient;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        HttpMethod method = exchange.getRequest().getMethod();

        Optional<GatewaySecurityProperties.RouteRule> match = securityProperties.findMatchingRule(path, method);
        if (match.isEmpty()) {
            return chain.filter(exchange);
        }

        GatewaySecurityProperties.RouteRule rule = match.get();
        if (rule.isPublicRoute()) {
            return chain.filter(exchange);
        }

        String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-KEY");
        if (!StringUtils.hasText(apiKey)) {
            return GatewayErrorResponseWriter.write(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "X-API-KEY zaglavlje je obavezno."
            );
        }

        String traceId = TraceAndResponseHeadersFilter.getTraceId(exchange);



        /// ovde ga zove za proveru
        return authServiceClient.validate(apiKey.trim(), traceId)
                .flatMap(auth -> authorizeAndForward(exchange, chain, traceId, apiKey.trim(), auth, rule))
                .onErrorResume(
                        GatewayHttpException.class,
                        ex -> GatewayErrorResponseWriter.write(exchange, ex.getStatus(), ex.getMessage())
                );
    }

    @Override
    public int getOrder() {
        return -50;
    }

    private Mono<Void> authorizeAndForward(ServerWebExchange exchange,
                                           GatewayFilterChain chain,
                                           String traceId,
                                           String apiKey,
                                           AuthValidationResponse auth,
                                           GatewaySecurityProperties.RouteRule rule) {

        if (!auth.isAuthenticated()) {
            return GatewayErrorResponseWriter.write(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "Autentikacija nije uspela."
            );
        }

        if (!hasRequiredRole(auth.getRoles(), rule.getRequiredRoles())) {
            return GatewayErrorResponseWriter.write(
                    exchange,
                    HttpStatus.FORBIDDEN,
                    "Korisnik nema odgovarajuca prava pristupa."
            );
        }

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.set("X-Trace-Id", traceId);
                    headers.set("X-API-KEY", apiKey);
                    headers.set("X-Authenticated-User", auth.getUsername());
                    headers.set("X-User-Roles", String.join(",", auth.getRoles()));
                    if (auth.getRoles() != null && !auth.getRoles().isEmpty()) {
                        headers.set("X-User-Role", auth.getRoles().get(0));
                    }
                })
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private boolean hasRequiredRole(List<String> actualRoles, List<String> requiredRoles) {
        if (requiredRoles == null || requiredRoles.isEmpty()) {
            return true;
        }

        if (actualRoles == null || actualRoles.isEmpty()) {
            return false;
        }

        Set<String> normalizedActualRoles = new HashSet<>();
        for (String role : actualRoles) {
            normalizedActualRoles.add(role.toUpperCase(Locale.ROOT));
        }

        return requiredRoles.stream()
                .map(role -> role.toUpperCase(Locale.ROOT))
                .anyMatch(normalizedActualRoles::contains);
    }
}