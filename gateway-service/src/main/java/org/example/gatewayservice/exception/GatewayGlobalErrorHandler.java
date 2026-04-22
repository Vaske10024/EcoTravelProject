package org.example.gatewayservice.exception;

import org.example.gatewayservice.util.GatewayErrorResponseWriter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import reactor.core.publisher.Mono;

@Component
public class GatewayGlobalErrorHandler implements ErrorWebExceptionHandler, Ordered {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        HttpStatus status = resolveStatus(ex);
        String message = ex.getMessage() == null || ex.getMessage().isBlank()
                ? "Neocekivana greska na Gateway-u."
                : ex.getMessage();

        return GatewayErrorResponseWriter.write(exchange, status, message);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }

    private HttpStatus resolveStatus(Throwable ex) {
        if (ex instanceof GatewayHttpException gatewayHttpException) {
            return gatewayHttpException.getStatus();
        }

        if (ex instanceof ResponseStatusException responseStatusException) {
            HttpStatusCode statusCode = responseStatusException.getStatusCode();
            HttpStatus status = HttpStatus.resolve(statusCode.value());
            return status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}