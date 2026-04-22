package org.example.gatewayservice.service;

import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import org.example.gatewayservice.config.AuthServiceProperties;
import org.example.gatewayservice.dto.AuthValidationResponse;
import org.example.gatewayservice.exception.DownstreamServiceUnavailableException;
import org.example.gatewayservice.exception.GatewayHttpException;
import org.example.gatewayservice.exception.UnauthorizedAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
public class AuthServiceClient {

    private final AuthServiceProperties properties;

    public Mono<AuthValidationResponse> validate(String apiKey, String traceId) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeoutMillis())
                .responseTimeout(Duration.ofMillis(properties.getReadTimeoutMillis()));

        WebClient webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();

        return webClient.get()
                .uri(properties.getValidatePath())
                .header("X-API-KEY", apiKey)
                .header("X-Trace-Id", traceId)
                .retrieve()
                .onStatus(
                        status -> status.value() == HttpStatus.UNAUTHORIZED.value(),
                        response -> Mono.error(new UnauthorizedAccessException(
                                "API kljuc nije validan ili je korisnik deaktiviran."
                        ))
                )
                .onStatus(
                        HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new GatewayHttpException(
                                resolveHttpStatus(response.statusCode()),
                                "Auth-Service je odbio zahtev."
                        ))
                )
                .onStatus(
                        HttpStatusCode::is5xxServerError,
                        response -> Mono.error(new DownstreamServiceUnavailableException(
                                "Auth-Service trenutno nije dostupan."
                        ))
                )
                .bodyToMono(AuthValidationResponse.class)
                .timeout(Duration.ofMillis(properties.getReadTimeoutMillis()))
                .onErrorMap(
                        WebClientRequestException.class,
                        ex -> new DownstreamServiceUnavailableException("Auth-Service trenutno nije dostupan.")
                )
                .onErrorMap(
                        TimeoutException.class,
                        ex -> new DownstreamServiceUnavailableException("Isteklo je vreme cekanja na Auth-Service.")
                );
    }

    private HttpStatus resolveHttpStatus(HttpStatusCode statusCode) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        return status != null ? status : HttpStatus.BAD_GATEWAY;
    }
}