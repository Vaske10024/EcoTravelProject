package org.example.bookingservice.Client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.RequestInterceptor;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;
import org.example.bookingservice.exception.RemoteClientException;
import org.example.bookingservice.exception.RemoteServerException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class AccommodationClientFeignConfig {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Bean
    public RequestInterceptor propagatedHeadersInterceptor() {
        List<String> headersToPropagate = List.of(
                "X-Trace-Id",
                "X-API-KEY",
                "X-Authenticated-User",
                "X-User-Roles",
                "X-User-Role"
        );

        return template -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();

            for (String headerName : headersToPropagate) {
                String value = request.getHeader(headerName);
                if (value != null && !value.isBlank()) {
                    template.header(headerName, value);
                }
            }
        };
    }

    @Bean
    public ErrorDecoder accommodationClientErrorDecoder() {
        return (methodKey, response) -> {
            HttpStatus status = HttpStatus.resolve(response.status());
            String rawBody = extractBody(response);
            String resolvedMessage = extractMessage(rawBody, response.reason());

            if (status != null && status.is4xxClientError()) {
                return new RemoteClientException(status, resolvedMessage);
            }

            if (status != null && status.is5xxServerError()) {
                return new RemoteServerException(status, resolvedMessage);
            }

            return new RemoteServerException(HttpStatus.INTERNAL_SERVER_ERROR, resolvedMessage);
        };
    }

    private String extractBody(Response response) {
        if (response.body() == null) {
            return response.reason() != null
                    ? response.reason()
                    : "Nepoznata greska pri pozivu accommodation servisa.";
        }

        try (Reader reader = response.body().asReader(StandardCharsets.UTF_8)) {
            return Util.toString(reader);
        } catch (IOException ex) {
            return response.reason() != null
                    ? response.reason()
                    : "Nepoznata greska pri citanju odgovora accommodation servisa.";
        }
    }

    private String extractMessage(String rawBody, String fallback) {
        if (rawBody == null || rawBody.isBlank()) {
            return fallback != null ? fallback : "Greska pri pozivu accommodation servisa.";
        }

        try {
            JsonNode root = OBJECT_MAPPER.readTree(rawBody);
            JsonNode messageNode = root.get("message");

            if (messageNode != null && !messageNode.isNull() && !messageNode.asText().isBlank()) {
                return messageNode.asText();
            }
        } catch (IOException ignored) {
        }

        return rawBody;
    }
}