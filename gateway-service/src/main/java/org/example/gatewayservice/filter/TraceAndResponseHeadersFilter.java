package org.example.gatewayservice.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class TraceAndResponseHeadersFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_ATTRIBUTE = "traceId";
    public static final String START_TIME_ATTRIBUTE = "requestStartTime";
    public static final String RESPONSE_TIME_HEADER = "X-Response-Time-Ms";
    public static final String ECO_STATUS_HEADER = "X-Eco-Status";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = resolveTraceId(exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER));
        long startTime = System.currentTimeMillis();

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .headers(headers -> headers.set(TRACE_ID_HEADER, traceId))
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        mutatedExchange.getAttributes().put(TRACE_ID_ATTRIBUTE, traceId);
        mutatedExchange.getAttributes().put(START_TIME_ATTRIBUTE, startTime);

        mutatedExchange.getResponse().beforeCommit(() -> {
            long duration = System.currentTimeMillis() - startTime;
            HttpHeaders headers = mutatedExchange.getResponse().getHeaders();
            headers.set(TRACE_ID_HEADER, traceId);
            headers.set(RESPONSE_TIME_HEADER, String.valueOf(duration));
            headers.set(ECO_STATUS_HEADER, "OPERATIONAL");
            return Mono.empty();
        });

        log.info("[traceId={}] Incoming {} {}", traceId,
                mutatedRequest.getMethod(), mutatedRequest.getURI().getPath());

        return chain.filter(mutatedExchange)
                .doOnSuccess(ignored ->
                        log.info("[traceId={}] Completed with status {}", traceId,
                                Optional.ofNullable(mutatedExchange.getResponse().getStatusCode())
                                        .map(HttpStatusCode::value)
                                        .orElse(200))
                )
                .doOnError(ex ->
                        log.error("[traceId={}] Request failed: {}", traceId, ex.getMessage(), ex)
                );
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    public static String getTraceId(ServerWebExchange exchange) {
        Object traceId = exchange.getAttribute(TRACE_ID_ATTRIBUTE);
        return traceId != null ? traceId.toString() : UUID.randomUUID().toString();
    }

    private String resolveTraceId(String incomingTraceId) {
        return StringUtils.hasText(incomingTraceId)
                ? incomingTraceId.trim()
                : UUID.randomUUID().toString();
    }
}