package org.example.gatewayservice.exception;

import org.springframework.http.HttpStatus;

public class DownstreamServiceUnavailableException extends GatewayHttpException {
    public DownstreamServiceUnavailableException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}