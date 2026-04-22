package org.example.gatewayservice.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.gatewayservice.exception.ApiErrorResponse;
import org.example.gatewayservice.filter.TraceAndResponseHeadersFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GatewayErrorResponseWriter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    public static Mono<Void> write(ServerWebExchange exchange, HttpStatus status, String message) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(new IllegalStateException("Response is already committed."));
        }

        String traceId = TraceAndResponseHeadersFilter.getTraceId(exchange);

        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .traceId(traceId)
                .validationErrors(null)
                .build();

        byte[] payload = toJsonBytes(response, status, message, traceId);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set(TraceAndResponseHeadersFilter.TRACE_ID_HEADER, traceId);

        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(payload))
        );
    }

    private static byte[] toJsonBytes(ApiErrorResponse response,
                                      HttpStatus status,
                                      String message,
                                      String traceId) {
        try {
            return OBJECT_MAPPER.writeValueAsBytes(response);
        } catch (JsonProcessingException ex) {
            String fallback = """
                    {
                      "status": %d,
                      "error": "%s",
                      "message": "%s",
                      "traceId": "%s"
                    }
                    """.formatted(
                    status.value(),
                    status.getReasonPhrase(),
                    escape(message),
                    traceId
            );
            return fallback.getBytes(StandardCharsets.UTF_8);
        }
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\"", "\\\"");
    }
}