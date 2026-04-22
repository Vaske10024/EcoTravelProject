package org.example.gatewayservice.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedAccessException extends GatewayHttpException {
    public UnauthorizedAccessException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}